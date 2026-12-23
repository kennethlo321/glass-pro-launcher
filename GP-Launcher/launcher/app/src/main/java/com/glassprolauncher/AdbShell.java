package com.glassprolauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.VpnService;
import android.text.InputType;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.glassprolauncher.adb.AdbVpnService;

import java.util.Collections;
import java.util.List;

/**
 * Glass's own adb, without a computer (see adb/AdbVpnService). Used once by itself the first time
 * Glass opens, to give Glass its permissions, and from Settings › ADB Shell to do that again or to
 * run any command.
 */
final class AdbShell {

    interface Host {
        void notice(CharSequence text);
        void reloadApps();
        /** An update took the Home button service off, and only the owner can put it back. */
        void homeButtonOff();
    }

    static final int VPN_REQUEST = 43;
    private static final String PREFS = "adb", ASKED = "setupAsked";
    /** Printed by the setup script when every step worked. */
    private static final String SETUP_OK = "GLASS_SETUP_OK";
    private static final int OUTPUT_MAX_CHARS = 6000;

    private final Activity activity;
    private final Host host;
    /** What to do once the TV's VPN request is accepted. */
    private Runnable afterVpn;
    /** What to do if it's turned down instead (a phone waiting for its command's output). */
    private Runnable afterVpnDenied;

    AdbShell(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    /** The first time Glass opens after being installed: set it up by itself. Asked once; Settings › ADB Shell repeats it. */
    /**
     * What setUp gives Glass is all in place now, however it got there (this setup, or adb from a
     * computer): the Home button service on (on Fire OS 6, which never binds it, usage access for HomeKeeper
     * instead), Now Playing access, and the settings permission.
     */
    static boolean isSetUp(android.content.Context context) {
        String pkg = context.getPackageName();
        android.content.ContentResolver cr = context.getContentResolver();
        String services = android.provider.Settings.Secure.getString(cr, "enabled_accessibility_services");
        String listeners = android.provider.Settings.Secure.getString(cr, "enabled_notification_listeners");
        return context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                        == android.content.pm.PackageManager.PERMISSION_GRANTED
                && ((listed(services, new android.content.ComponentName(pkg, HomeButtonService.class.getName()))
                        && android.provider.Settings.Secure.getInt(cr, android.provider.Settings.Secure.ACCESSIBILITY_ENABLED, 0) == 1)
                    || HomeKeeper.wanted(context))
                && listed(listeners, new android.content.ComponentName(pkg, MediaListener.class.getName()));
    }

    /**
     * Android 7.1 – 8.0 (Fire OS 6): turns on Now Playing's notification access when setup missed it. Setups
     * before 4.1 used "cmd notification", which those versions don't have, and with the secure settings grant
     * Glass can add itself to the list without adb. Android picks up the change straight away.
     */
    static void allowListenerOnOldAndroid(android.content.Context context) {
        if (android.os.Build.VERSION.SDK_INT >= 27) return;
        if (context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        android.content.ContentResolver cr = context.getContentResolver();
        android.content.ComponentName me = new android.content.ComponentName(context, MediaListener.class);
        String list = android.provider.Settings.Secure.getString(cr, "enabled_notification_listeners");
        if (listed(list, me)) return;
        String value = list == null || list.isEmpty() || "null".equals(list)
                ? me.flattenToString() : list + ":" + me.flattenToString();
        try {
            android.provider.Settings.Secure.putString(cr, "enabled_notification_listeners", value);
        } catch (SecurityException ignored) {
        }
    }

    /** In a ":"-separated settings list, written in full ("pkg/pkg.Cls") or short ("pkg/.Cls"). */
    static boolean listed(String list, android.content.ComponentName c) {
        if (list == null) return false;
        for (String entry : list.split(":")) {
            if (entry.equals(c.flattenToString()) || entry.equals(c.flattenToShortString())) return true;
        }
        return false;
    }

    /** The owner sets up with a pairing code from the phone instead: no VPN request by itself. */
    static void skipFirstRun(android.content.Context c) {
        c.getSharedPreferences(PREFS, Activity.MODE_PRIVATE).edit().putBoolean(ASKED, true).commit();
    }

    void setupOnFirstRun() {
        if (activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE).getBoolean(ASKED, false)) return;
        activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE).edit().putBoolean(ASKED, true).apply();
        setUp();
    }

    /**
     * Gives Glass what a computer's adb used to: secure settings (to keep its Home button service on),
     * location (the Wi-Fi name), photos (Change Icon), the Home button service and Now Playing.
     */
    void setUp() {
        setUp((ok, message) -> { });
    }

    /** done hears once how it ended, for the phone page. */
    void setUp(SetupDone done) {
        if (AdbRepair.canSetUp(activity)) setUpOverWireless(done);
        else setUpOverPort(false, done);
    }

    private void setUpOverPort(boolean retried, SetupDone done) {
        String script = buildSetupScript();
        withVpn(() -> {
            boolean started = start(Collections.singletonList(script), activity.getString(R.string.notice_adb_setup_start),
                    (outputs, error) -> {
                        if (com.glassprolauncher.adb.AdbClient.NO_ANSWER.equals(error)) {
                            promptClosed(retried, done);
                            return;
                        }
                        boolean ok = error == null && !outputs.isEmpty() && outputs.get(0).contains(SETUP_OK);
                        setupEnded(done, ok, activity.getString(ok ? R.string.notice_adb_setup_done
                                : AdbVpnService.portClosed(error) ? R.string.notice_adb_port_closed : R.string.notice_adb_setup_failed));
                        if (ok) setUpWorked();
                    });
            if (!started) done.done(false, activity.getString(R.string.notice_adb_busy));
        }, () -> done.done(false, activity.getString(R.string.notice_adb_vpn_denied)));
    }

    private String buildSetupScript() {
        String pkg = activity.getPackageName();
        String service = pkg + "/" + HomeButtonService.class.getName();
        String listener = pkg + "/" + MediaListener.class.getName();
        // Settings › Update installs straight away instead of first sending you to "unknown apps". Android 11 ends the
        // app at that: last of all there, once how setup ended has got to the phone page, and only if it isn't allowed
        // yet (asked in the shell: on Fire OS the app itself is told yes whatever it is). No hang-up for that step: the
        // connection closes right after it starts
        String allowInstalls = "appops set " + pkg + " REQUEST_INSTALL_PACKAGES allow";
        // The accessibility list keeps whatever else is in it (Glass is added, not swapped in)
        String script = "pm grant " + pkg + " android.permission.WRITE_SECURE_SETTINGS"
                + " && pm grant " + pkg + " android.permission.ACCESS_FINE_LOCATION"
                + " && pm grant " + pkg + " android.permission.READ_EXTERNAL_STORAGE"
                + (android.os.Build.VERSION.SDK_INT == 30 ? "" : " && " + allowInstalls)
                // Fire OS 6 never binds the Home button service: HomeKeeper watches the screen in front instead
                // (7.1 keeps app-op changes in memory for 30 minutes; write them now, or pulling the plug loses it),
                // and may draw over Amazon's home for the moment after Home (HomeCover). DUMP: when the remote was
                // last used, for the koi pond's idle time (HomeKeeper)
                + " && { [ \"$(getprop ro.build.version.sdk)\" -gt 25 ] || { appops set " + pkg + " GET_USAGE_STATS allow"
                + " && appops set " + pkg + " SYSTEM_ALERT_WINDOW allow && appops write-settings"
                + " && pm grant " + pkg + " android.permission.DUMP; }; }"
                // The Bluetooth pill's on / off icon: a runtime permission from Android 12, nothing to grant before
                + " && { [ \"$(getprop ro.build.version.sdk)\" -lt 31 ] || pm grant " + pkg + " android.permission.BLUETOOTH_CONNECT; }"
                // "cmd notification" only exists from Android 8.1; on 7.1 (Fire OS 6) it prints "No shell command
                // implementation." and still succeeds, so there the list is written directly, like the one below
                + " && if [ \"$(getprop ro.build.version.sdk)\" -lt 27 ]; then n=$(settings get secure enabled_notification_listeners)"
                + " && case \"$n\" in *" + listener + "*) ;;"
                + " ''|null) settings put secure enabled_notification_listeners " + listener + " ;;"
                + " *) settings put secure enabled_notification_listeners \"$n:" + listener + "\" ;; esac;"
                + " else cmd notification allow_listener " + listener + "; fi"
                // Android 13+ blocks accessibility for sideloaded apps until restricted settings are allowed
                + " && { [ \"$(getprop ro.build.version.sdk)\" -lt 33 ] || appops set " + pkg + " ACCESS_RESTRICTED_SETTINGS allow; }"
                + " && e=$(settings get secure enabled_accessibility_services)"
                + " && case \"$e\" in *" + service + "*) ;;"
                + " ''|null) settings put secure enabled_accessibility_services " + service + " ;;"
                + " *) settings put secure enabled_accessibility_services \"$e:" + service + "\" ;; esac"
                + " && settings put secure accessibility_enabled 1"
                + (android.os.Build.VERSION.SDK_INT != 30 ? "" : " && case \"$(appops get " + pkg + " REQUEST_INSTALL_PACKAGES)\" in"
                + " *': allow'*) ;; *) trap '' HUP; setsid sh -c 'sleep 6; " + allowInstalls + "' >/dev/null 2>&1 </dev/null & ;; esac")
                + " && echo " + SETUP_OK;
        return script;
    }

    private final java.util.concurrent.atomic.AtomicBoolean pairBusy = new java.util.concurrent.atomic.AtomicBoolean(false);

    /** How setup or pairing ended: the phone page shows it too, as a screen on the TV can cover the notice. */
    interface SetupDone { void done(boolean ok, String message); }

    private void setupEnded(SetupDone done, boolean ok, String message) {
        activity.runOnUiThread(() -> host.notice(message));
        done.done(ok, message);
    }

    /** Android 11+ Wireless Debugging (no PC, no port 5555): pair with 6-digit code and run setup. */
    void pairAndSetUp(String code, int manualPort, SetupDone done) {
        if (android.os.Build.VERSION.SDK_INT < 30) {
            setupEnded(done, false, activity.getString(R.string.notice_adb_pair_need_11));
            return;
        }
        String c = code == null ? "" : code.trim();
        if (!c.matches("\\d{6}")) {
            setupEnded(done, false, activity.getString(R.string.notice_adb_pair_code));
            return;
        }
        if (!pairBusy.compareAndSet(false, true)) {
            setupEnded(done, false, activity.getString(R.string.notice_adb_busy));
            return;
        }
        host.notice(activity.getString(R.string.notice_adb_pair_finding));
        new Thread(() -> {
            try {
                int pairPort = manualPort > 0
                        ? manualPort
                        : com.glassprolauncher.adb.AdbMdns.findLocalPort(activity, com.glassprolauncher.adb.AdbMdns.PAIRING, 12000);
                if (pairPort <= 0) {
                    setupEnded(done, false, activity.getString(R.string.notice_adb_pair_no_port));
                    return;
                }
                String[] pairHosts = new String[]{localWifiIp(), "127.0.0.1", "::1"};
                com.glassprolauncher.adb.AdbPairClient.Result pr = null;
                for (String ph : pairHosts) {
                    if (ph == null || ph.isEmpty()) continue;
                    android.util.Log.i("AdbTls", "trying pair on " + ph + ":" + pairPort);
                    pr = com.glassprolauncher.adb.AdbPairClient.pair(activity, ph, pairPort, c);
                    if (pr != null && (pr.ok || pr.wrongCode)) break;
                }
                
                if (pr == null || !pr.ok) {
                    String msg = (pr != null && pr.message != null) ? pr.message : "";
                    setupEnded(done, false, pr != null && pr.wrongCode ? activity.getString(R.string.notice_adb_pair_wrong_code)
                            : activity.getString(R.string.notice_adb_pair_failed, msg));
                    return;
                }
                activity.runOnUiThread(() -> host.notice(activity.getString(R.string.notice_adb_pair_connecting)));
                Thread.sleep(1500);
                int connectPort = com.glassprolauncher.adb.AdbMdns.findLocalPort(activity, com.glassprolauncher.adb.AdbMdns.CONNECT, 12000);
                if (connectPort <= 0) {
                    setupEnded(done, false, activity.getString(R.string.notice_adb_pair_no_connect_port));
                    return;
                }
                com.glassprolauncher.adb.AdbTlsIdentity id = com.glassprolauncher.adb.AdbTlsIdentity.loadOrCreate(activity);
                android.util.Log.i("AdbTls", "pairPort=" + pairPort + " pairOk=" + pr.ok + " connectPort=" + connectPort);
                String[] hosts = new String[]{"127.0.0.1", "::1", localWifiIp()};
                com.glassprolauncher.adb.AdbTlsClient client = null;
                String connectedHost = null;
                for (String h : hosts) {
                    if (h == null || h.isEmpty()) continue;
                    try {
                        com.glassprolauncher.adb.AdbTlsClient c2 = new com.glassprolauncher.adb.AdbTlsClient();
                        c2.tls = true;
                        c2.setClientCert(id.privateKey, id.certPem);
                        if (c2.connect(h, connectPort, id.privateKey)) {
                            client = c2;
                            connectedHost = h;
                            break;
                        }
                        c2.close();
                    } catch (Throwable ex) {
                        android.util.Log.w("AdbTls", "connect failed on " + h + ": " + ex.getMessage());
                    }
                }
                if (client == null) {
                    setupEnded(done, false, activity.getString(R.string.notice_adb_pair_auth_failed));
                    return;
                }
                try {
                    android.util.Log.i("AdbTls", "connected to " + connectedHost + ":" + connectPort);
                    String out = client.shell(buildSetupScript());
                    android.util.Log.i("AdbTls", "shell out=" + out);
                    boolean ok = out != null && out.contains(SETUP_OK);
                    setupEnded(done, ok, activity.getString(ok ? R.string.notice_adb_setup_done : R.string.notice_adb_setup_failed));
                    if (ok) activity.runOnUiThread(this::setUpWorked);
                } finally {
                    client.close();
                }

            } catch (Throwable t) {
                String msg = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
                setupEnded(done, false, activity.getString(R.string.notice_adb_pair_error, msg));
            } finally {
                pairBusy.set(false);
            }
        }, "adb-tls-pair").start();
    }

    /**
     * "Allow USB debugging?" got no answer. On Fire OS that usually means it was closed with Back:
     * adbd then waits on it for good and shows no new one until ADB debugging restarts. Glass
     * restarts it itself when it already may (set up before, from here or a computer) and asks
     * again once; otherwise it tells you how to do that in Developer options.
     */
    private void promptClosed(boolean retried, SetupDone done) {
        android.content.ContentResolver cr = activity.getContentResolver();
        boolean canRestart = activity.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS)
                == android.content.pm.PackageManager.PERMISSION_GRANTED;
        if (canRestart && !retried) {
            host.notice(activity.getString(R.string.notice_adb_prompt_again));
            new Thread(() -> {
                try {
                    android.provider.Settings.Global.putInt(cr, android.provider.Settings.Global.ADB_ENABLED, 0);
                    Thread.sleep(1500);
                    android.provider.Settings.Global.putInt(cr, android.provider.Settings.Global.ADB_ENABLED, 1);
                    Thread.sleep(3000); // adbd back up and listening
                } catch (Exception ignored) {
                }
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) setUpOverPort(true, done);
                    else done.done(false, closedMeanwhile());
                });
            }, "glass-adb-restart").start();
            return;
        }
        done.done(false, activity.getString(R.string.adb_prompt_closed_title)); // what to do is on the TV
        if (activity.isFinishing() || activity.isDestroyed()) return;
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.adb_prompt_closed_title)
                .setMessage(R.string.adb_prompt_closed_message)
                .setPositiveButton(R.string.adb_open_developer_options, (d, w) -> openDeveloperOptions())
                .setNegativeButton(R.string.adb_close, null)
                .show();
        // Fire OS centres each line of a dialog's message: numbered steps read better from one edge
        TextView message = dialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setGravity(android.view.Gravity.START);
            message.setTextAlignment(android.view.View.TEXT_ALIGNMENT_VIEW_START);
        }
    }

    private void openDeveloperOptions() {
        try {
            activity.startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (Exception e) {
            activity.startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
        }
    }

    /** Settings › ADB Shell › Run a command: type it, see what it printed. */
    void askForCommand() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setHint(R.string.adb_command_hint);
        input.setTypeface(Typeface.MONOSPACE);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(EditorInfo.IME_ACTION_GO);
        FrameLayout box = new FrameLayout(activity);
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.adb_command_title)
                .setView(box)
                .setPositiveButton(R.string.adb_run, (d, w) -> runCommand(input.getText().toString()))
                .setNegativeButton(R.string.rename_cancel, null)
                .create();
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_GO) return false;
            dialog.dismiss();
            runCommand(input.getText().toString());
            return true;
        });
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        dialog.show();
        input.requestFocus();
    }

    private final java.util.concurrent.atomic.AtomicBoolean tlsBusy = new java.util.concurrent.atomic.AtomicBoolean(false);

    /**
     * Runs one shell command via Android 11+ Wireless Debugging (TLS) when already paired,
     * falling back to the VPN / port 5555 path if TLS is unavailable.
     */
    private void runCommand(String command) {
        String cmd = command.trim();
        if (cmd.isEmpty()) return;
        runWithTlsFallback(cmd, output -> showOutput(cmd, output), null);
    }

    /**
     * A command typed on the phone page (WebApi /api/adb/run): the output goes back to the phone,
     * not to a dialog on the TV. done always hears once, also when the command couldn't start.
     */
    void runForPhone(String command, java.util.function.Consumer<String> done) {
        String cmd = command.trim();
        if (cmd.isEmpty()) {
            done.accept(activity.getString(R.string.adb_output_empty));
            return;
        }
        runWithTlsFallback(cmd, done, () -> done.accept(activity.getString(R.string.notice_adb_vpn_denied)));
    }

    private void runWithTlsFallback(String cmd, java.util.function.Consumer<String> done, Runnable vpnDenied) {
        Runnable runViaVpn = () -> withVpn(() -> {
            boolean started = start(Collections.singletonList(cmd), activity.getString(R.string.notice_adb_running),
                    (outputs, error) -> done.accept(AdbVpnService.portClosed(error) ? activity.getString(R.string.notice_adb_port_closed)
                            : error != null
                            ? activity.getString(R.string.notice_adb_failed, error)
                            : outputs.isEmpty() || outputs.get(0).isEmpty() ? activity.getString(R.string.adb_output_empty)
                            : outputs.get(0)));
            if (!started) done.accept(activity.getString(R.string.notice_adb_busy));
        }, vpnDenied);

        if (android.os.Build.VERSION.SDK_INT < 30 || !com.glassprolauncher.adb.AdbTlsIdentity.exists(activity)) {
            runViaVpn.run();
            return;
        }
        if (!tlsBusy.compareAndSet(false, true)) {
            host.notice(activity.getString(R.string.notice_adb_busy));
            done.accept(activity.getString(R.string.notice_adb_busy));
            return;
        }
        host.notice(activity.getString(R.string.notice_adb_running));
        new Thread(() -> {
            boolean ranTls = false;
            String tlsOutput = null;
            try {
                int connectPort = com.glassprolauncher.adb.AdbMdns.findLocalPort(
                        activity, com.glassprolauncher.adb.AdbMdns.CONNECT, 4000);
                if (connectPort > 0) {
                    com.glassprolauncher.adb.AdbTlsIdentity id = com.glassprolauncher.adb.AdbTlsIdentity.loadOrCreate(activity);
                    String[] hosts = new String[]{"127.0.0.1", "::1", localWifiIp()};
                    com.glassprolauncher.adb.AdbTlsClient client = null;
                    for (String h : hosts) {
                        if (h == null || h.isEmpty()) continue;
                        try {
                            com.glassprolauncher.adb.AdbTlsClient c2 = new com.glassprolauncher.adb.AdbTlsClient();
                            c2.tls = true;
                            c2.setClientCert(id.privateKey, id.certPem);
                            if (c2.connect(h, connectPort, id.privateKey)) {
                                client = c2;
                                break;
                            }
                            c2.close();
                        } catch (Throwable ignored) {
                        }
                    }
                    if (client != null) {
                        try {
                            String out = client.shell(cmd);
                            String trimmed = out == null ? "" : out.trim();
                            tlsOutput = trimmed.isEmpty() ? activity.getString(R.string.adb_output_empty) : trimmed;
                            ranTls = true;
                        } finally {
                            client.close();
                        }
                    }
                }
            } catch (Throwable ex) {
                android.util.Log.w("AdbTls", "TLS command failed, falling back to VPN: " + ex.getMessage());
            } finally {
                tlsBusy.set(false);
            }
            if (ranTls) {
                String finalOut = tlsOutput;
                // Also when the activity is gone: the phone page waits for this (showOutput checks for itself)
                activity.runOnUiThread(() -> done.accept(finalOut));
            } else {
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) runViaVpn.run();
                    else done.accept(closedMeanwhile());
                });
            }
        }, "adb-tls-cmd").start();
    }

    /** For the phone, which waits for an answer: the home screen it needed is gone. */
    private String closedMeanwhile() {
        return activity.getString(R.string.notice_adb_failed, "Glass Pro Launcher was closed");
    }

    private void showOutput(String cmd, String output) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (output.length() > OUTPUT_MAX_CHARS) output = output.substring(0, OUTPUT_MAX_CHARS) + "\n…";
        TextView text = new TextView(activity);
        text.setText(output);
        text.setTypeface(Typeface.MONOSPACE);
        text.setTextIsSelectable(false);
        text.setFocusable(true); // so the remote's Up / Down scroll it
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        text.setPadding(pad, pad / 2, pad, pad / 2);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(text);
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("$ " + cmd)
                .setView(scroll)
                .setPositiveButton(R.string.adb_close, null)
                .setNeutralButton(R.string.adb_run_another, (d, w) -> askForCommand())
                .show();
    }

    /** False (and says so on the TV) when another command is still running. */
    private boolean start(List<String> commands, String startNotice, AdbVpnService.Callback callback) {
        if (!AdbVpnService.run(activity, commands, callback)) {
            host.notice(activity.getString(R.string.notice_adb_busy));
            return false;
        }
        host.notice(startNotice);
        return true;
    }

    /** Runs r once the TV's VPN request is accepted (asks for it the first time). */
    private void withVpn(Runnable r) {
        withVpn(r, null);
    }

    /** denied: also run when the VPN request is turned down (or can't be shown); may be null. */
    private void withVpn(Runnable r, Runnable denied) {
        Intent consent = VpnService.prepare(activity);
        if (consent == null) {
            r.run();
            return;
        }
        afterVpn = r;
        afterVpnDenied = denied;
        try {
            activity.startActivityForResult(consent, VPN_REQUEST);
        } catch (Exception e) {
            afterVpn = null;
            afterVpnDenied = null;
            host.notice(activity.getString(R.string.notice_adb_vpn_denied));
            if (denied != null) denied.run();
        }
    }

    /** From HomeActivity.onActivityResult. */
    void onVpnResult(boolean accepted) {
        Runnable r = afterVpn, denied = afterVpnDenied;
        afterVpn = null;
        afterVpnDenied = null;
        if (r == null) return;
        if (accepted) {
            r.run();
            return;
        }
        host.notice(activity.getString(R.string.notice_adb_vpn_denied));
        if (denied != null) denied.run();
    }

    private String localWifiIp() {
        return WebService.localAddress();
    }

    private static final java.util.concurrent.atomic.AtomicBoolean REPAIRING = new java.util.concurrent.atomic.AtomicBoolean(false);
    private static volatile long lastRepairMs = -30_000L;

    /**
     * Back on the home screen with the Home button service gone (an update blocked it again): puts it back without a
     * word where Wireless Debugging is on, else the home screen says what to do (see AdbRepair).
     */
    void repairViaTlsIfNeeded() {
        android.content.Context app = activity.getApplicationContext();
        boolean needed = AdbRepair.needed(app);
        if (!needed && !AdbRepair.turnedOn(app)) return;
        long now = android.os.SystemClock.elapsedRealtime();
        if (needed && now - lastRepairMs < 30_000L) return;
        if (!REPAIRING.compareAndSet(false, true)) return;
        new Thread(() -> {
            try {
                if (!needed) {
                    AdbRepair.switchOffAgain(app); // a set up the TV was switched off in the middle of
                    return;
                }
                boolean ok = AdbRepair.repair(app, buildSetupScript(), SETUP_OK, 8000);
                lastRepairMs = android.os.SystemClock.elapsedRealtime();
                activity.runOnUiThread(() -> {
                    if (ok) setUpWorked();
                    else host.homeButtonOff();
                });
            } finally {
                REPAIRING.set(false);
            }
        }, "adb-tls-repair").start();
    }

    /**
     * Paired before: the permissions over Wireless Debugging. Where it's off it's switched on for this, and Android may
     * ask about the network ("Always allow", as the notice says).
     */
    private void setUpOverWireless(SetupDone done) {
        if (!REPAIRING.compareAndSet(false, true)) {
            setupEnded(done, false, activity.getString(R.string.notice_adb_busy));
            return;
        }
        android.content.Context app = activity.getApplicationContext();
        host.notice(activity.getString(R.string.notice_adb_setup_start));
        new Thread(() -> {
            int how;
            boolean port = false;
            try {
                how = AdbRepair.setUp(app, buildSetupScript(), SETUP_OK, activity::hasWindowFocus);
                if (how == AdbRepair.NOT_LET_IN || how == AdbRepair.NOT_FOUND) port = portOpen();
            } finally {
                REPAIRING.set(false);
            }
            if (port) {
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) setUpOverPort(false, done);
                    else done.done(false, closedMeanwhile());
                });
                return;
            }
            boolean ok = how == AdbRepair.DONE;
            if (ok) activity.runOnUiThread(this::setUpWorked);
            setupEnded(done, ok, activity.getString(ok ? R.string.notice_adb_setup_done
                    : how == AdbRepair.NOT_LET_IN ? R.string.notice_adb_pair_again : R.string.notice_adb_setup_failed));
        }, "adb-tls-setup").start();
    }

    private void setUpWorked() {
        HomeKeeper.start(activity);
        host.reloadApps();
        // Android 11 may end the app in a few seconds (see buildSetupScript): the phone using the page carries on after it
        if (android.os.Build.VERSION.SDK_INT == 30) WebService.keepPage(activity);
    }

    /** Network debugging (port 5555) is on as well: the way in without a pairing. */
    private static boolean portOpen() {
        try (java.net.Socket s = new java.net.Socket()) {
            s.connect(new java.net.InetSocketAddress("127.0.0.1", 5555), 700);
            return true;
        } catch (java.io.IOException e) {
            return false;
        }
    }
}
