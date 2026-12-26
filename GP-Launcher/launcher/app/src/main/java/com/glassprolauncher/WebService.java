package com.glassprolauncher;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import com.glassprolauncher.web.Gate;
import com.glassprolauncher.web.HttpServer;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.Locale;

/**
 * Runs the phone page's server (Advanced Settings) in its own process (:web), so nothing the
 * server or a video decoder does can take the home screen down. Started by the QR button; stops by
 * itself after IDLE_MS without the phone, when asked, or when someone keeps guessing the key.
 * It reports its address and key to the home screen with a broadcast only Glass can receive.
 */
public class WebService extends Service {

    static final String ACTION_START = "com.glassprolauncher.web.START";
    static final String ACTION_STOP = "com.glassprolauncher.web.STOP";
    static final String ACTION_RELEASE = "com.glassprolauncher.web.RELEASE";
    static final String ACTION_KEEP = "com.glassprolauncher.web.KEEP";
    /** To the home screen: extras running, url, phone, reason. */
    static final String ACTION_STATE = "com.glassprolauncher.web.STATE";
    /** To the home screen and the main process: something changed (extra "what"). */
    static final String ACTION_CHANGED = "com.glassprolauncher.CHANGED";
    /** To the home screen: the phone page asks it to do something on the TV (extra "do"; see HomeActivity.fromPhone). */
    static final String ACTION_DO = "com.glassprolauncher.DO";
    /** Signature-level: the home screen takes ACTION_STATE / ACTION_CHANGED only from Glass Pro Launcher itself. */
    static final String PERMISSION = "com.glassprolauncher.permission.INTERNAL";

    static final long IDLE_MS = 10 * 60_000L;
    /** The page's key, and until when it may be taken up again (keepPage). */
    private static final String KEPT = "web_kept";
    private static final long KEPT_MS = 60_000L;
    static final int[] PORTS = {8080, 8088, 8090, 8888, 0};

    private final Gate gate = new Gate();
    private HttpServer server;
    private WebApi api;
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile long lastActivity;
    private boolean lastPhone;

    /**
     * In the home screen's process, and nothing but a hold on it: bound for as long as the phone page is open. Without
     * it Android freezes that process on a TV short of memory soon after another screen is in front, and what the phone
     * asks isn't heard. Pairing needs just that: the TV shows its code in Android's own settings meanwhile.
     */
    public static final class Awake extends Service {
        private final IBinder link = new android.os.Binder();

        @Override
        public IBinder onBind(Intent intent) {
            return link;
        }
    }

    private final android.content.ServiceConnection awake = new android.content.ServiceConnection() {
        @Override public void onServiceConnected(android.content.ComponentName name, IBinder link) {}
        @Override public void onServiceDisconnected(android.content.ComponentName name) {}
    };
    private boolean awakeBound;

    @Override
    public void onCreate() {
        super.onCreate();
        cleanUp(); // a fresh :web process has nothing in flight: anything half-written is left from a killed one
        ApkPush.init(this);
        new Thread(() -> ApkPush.sweep(this), "glass-apk-sweep").start(); // installs a killed process left staged
    }

    /** Removes leftovers of uploads, imports and exports cut off by a killed process or a power cut. */
    private void cleanUp() {
        com.glassprolauncher.web.Backup.recover(getFilesDir());
        java.io.File[] files = getFilesDir().listFiles();
        if (files != null) {
            for (java.io.File f : files) {
                String n = f.getName();
                boolean upload = n.endsWith(".upload") || n.endsWith(".upload.tmp") || n.equals("import-staging");
                // other .tmp files may be the home screen's own save in progress: only stale ones go
                boolean stale = n.endsWith(".tmp") && System.currentTimeMillis() - f.lastModified() > 60_000;
                if (upload || stale) Store.delete(f);
            }
        }
        java.io.File[] cache = getCacheDir().listFiles();
        if (cache != null) {
            for (java.io.File f : cache) {
                String n = f.getName();
                if (n.startsWith("icon-upload") || n.startsWith("glass-backup")) Store.delete(f);
            }
        }
    }

    /** False when Android doesn't let it start just now (Glass isn't on the screen). */
    static boolean start(Context context) {
        try {
            context.startService(new Intent(context, WebService.class).setAction(ACTION_START));
            return true;
        } catch (RuntimeException e) {
            android.util.Log.w("WebService", "not started: " + e);
            return false;
        }
    }

    static void stop(Context context) {
        try {
            context.startService(new Intent(context, WebService.class).setAction(ACTION_STOP));
        } catch (RuntimeException ignored) { // not allowed from the background: it stops by itself when idle
        }
    }

    static void releasePhone(Context context) {
        try {
            context.startService(new Intent(context, WebService.class).setAction(ACTION_RELEASE));
        } catch (RuntimeException ignored) { // not allowed from the background: the phone stays until it is idle
        }
    }

    /** Android is about to end the app (AdbShell): the page, if open, comes back with the same key (resume). */
    static void keepPage(Context context) {
        try {
            context.startService(new Intent(context, WebService.class).setAction(ACTION_KEEP));
        } catch (RuntimeException ignored) { // not allowed from the background: the phone scans the code again
        }
    }

    /** The home screen starts: the page goes on if Android ended the app under it a moment ago. */
    static void resume(Context context) {
        java.io.File f = new java.io.File(context.getFilesDir(), KEPT);
        if (!f.exists()) return;
        if (keptKey(f) != null) start(context);
        else Store.delete(f);
    }

    private static String keptKey(java.io.File f) {
        byte[] b = Store.read(f, 200);
        String[] kept = b == null ? new String[0] : new String(b, java.nio.charset.StandardCharsets.UTF_8).split(" ");
        try {
            long left = kept.length == 2 ? Long.parseLong(kept[0]) - System.currentTimeMillis() : 0;
            return left > 0 && left <= KEPT_MS ? kept[1] : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        java.io.File keep = new java.io.File(getFilesDir(), KEPT);
        if (ACTION_KEEP.equals(action)) {
            if (server == null) {
                stopSelf(startId); // the page isn't open
            } else {
                try {
                    Store.writeText(keep, System.currentTimeMillis() + KEPT_MS + " " + gate.key());
                } catch (java.io.IOException ignored) {
                }
            }
            return START_NOT_STICKY;
        }
        if (ACTION_STOP.equals(action)) {
            shutDown("stopped");
            return START_NOT_STICKY;
        }
        if (ACTION_RELEASE.equals(action)) {
            gate.newKey(); // the phone that was connected has to scan again
            Store.delete(keep);
            report(null);
            return START_NOT_STICKY;
        }
        // START: a fresh key unless a phone is using the page right now (reopening the QR panel must not cut it off)
        if (!gate.phoneConnected(System.currentTimeMillis())) {
            String kept = server == null ? keptKey(keep) : null;
            if (kept != null) gate.takeUp(kept);
            else gate.newKey();
        }
        Store.delete(keep);
        lastActivity = System.currentTimeMillis();
        try {
            if (server == null || !server.isRunning()) {
                api = new WebApi(this, gate, new WebApi.Listener() {
                    @Override public void onActivity() { lastActivity = System.currentTimeMillis(); main.post(() -> checkPhone()); }
                    @Override public void onLockedOut() { main.post(() -> shutDown("guessing")); }
                });
                server = new HttpServer(api);
                server.start(PORTS);
                main.removeCallbacks(idleCheck);
                main.postDelayed(idleCheck, 30_000);
            }
            goForeground();
            if (!awakeBound) awakeBound = bindService(new Intent(this, Awake.class), awake, BIND_AUTO_CREATE);
            report(null);
        } catch (Exception e) {
            server = null;
            report("failed");
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private static final String CHANNEL = "web";
    private static final int NOTIFICATION_ID = 2; // 1 is the ADB helper's

    /**
     * A foreground service while the page is open: Fire OS's low-memory killer takes background
     * services first, and checking a 4K video or blurring a picture used to get :web killed
     * mid-upload, cutting the phone off. The notification is the quietest kind (TVs don't show it).
     */
    private void goForeground() {
        try {
            Notification.Builder nb;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationManager nm = getSystemService(NotificationManager.class);
                nm.createNotificationChannel(new NotificationChannel(CHANNEL, getString(R.string.qr_caption), NotificationManager.IMPORTANCE_MIN));
                nb = new Notification.Builder(this, CHANNEL);
            } else {
                nb = new Notification.Builder(this).setPriority(Notification.PRIORITY_MIN);
            }
            startForeground(NOTIFICATION_ID, nb.setContentTitle(getString(R.string.app_name))
                    .setContentText(getString(R.string.qr_caption))
                    .setSmallIcon(android.R.drawable.ic_menu_manage).build());
        } catch (RuntimeException ignored) { // the page still works, just less protected
        }
    }

    private final Runnable idleCheck = new Runnable() {
        @Override public void run() {
            if (System.currentTimeMillis() - lastActivity > IDLE_MS) {
                shutDown("idle");
                return;
            }
            checkPhone();
            main.postDelayed(this, 30_000);
        }
    };

    /** Tells the home screen when a phone connects or goes away, so the QR panel can say so. */
    private void checkPhone() {
        boolean phone = gate.phoneConnected(System.currentTimeMillis());
        if (phone != lastPhone) report(null);
    }

    private void shutDown(String reason) {
        main.removeCallbacks(idleCheck);
        if (server != null) server.stop();
        server = null;
        Store.delete(new java.io.File(getFilesDir(), KEPT));
        stopForeground(true);
        report(reason);
        stopSelf();
    }

    private void report(String reason) {
        boolean running = server != null && server.isRunning();
        String ip = running ? localAddress() : null;
        lastPhone = running && gate.phoneConnected(System.currentTimeMillis());
        Intent state = new Intent(ACTION_STATE).setPackage(getPackageName())
                .putExtra("running", running && ip != null)
                .putExtra("phone", lastPhone)
                .putExtra("reason", ip == null && running ? "offline" : reason);
        if (running && ip != null) {
            state.putExtra("url", String.format(Locale.ROOT, "http://%s:%d/#k=%s", ip, server.port(), gate.key()));
            state.putExtra("address", String.format(Locale.ROOT, "http://%s:%d", ip, server.port()));
        }
        sendBroadcast(state);
    }

    /** The TV's address on the home network: a private IPv4 address, Wi-Fi or Ethernet before anything else (VPNs last). */
    static String localAddress() {
        String best = null;
        int bestScore = -1;
        try {
            for (NetworkInterface nif : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!nif.isUp() || nif.isLoopback()) continue;
                String name = nif.getName().toLowerCase(Locale.ROOT);
                int score = name.startsWith("wlan") || name.startsWith("eth") ? 3
                        : name.startsWith("tun") || name.startsWith("ppp") || name.startsWith("rmnet") ? 0 : 1;
                for (InetAddress a : Collections.list(nif.getInetAddresses())) {
                    if (!(a instanceof Inet4Address) || !a.isSiteLocalAddress()) continue;
                    if (score > bestScore) {
                        best = a.getHostAddress();
                        bestScore = score;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return best;
    }

    @Override
    public void onDestroy() {
        main.removeCallbacks(idleCheck);
        if (awakeBound) unbindService(awake);
        awakeBound = false;
        if (server != null) server.stop();
        server = null;
        java.io.File[] cache = getCacheDir().listFiles();
        if (cache != null) {
            for (java.io.File f : cache) {
                if (f.getName().startsWith("glass-backup")) Store.delete(f); // exports, once sent, aren't kept
            }
        }
        ApkPush.cancelAll(this); // a Push APK still waiting is given up: nothing is left staged
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
