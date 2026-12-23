package com.glassprolauncher.adb;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.SystemClock;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Finds this TV's own Android 11+ Wireless Debugging pairing or connect port via mDNS.
 *
 * Switched off and on again, a TV can go on announcing the port it had before next to the new one (seen on a Google TV,
 * as "adb-..." and "adb-... (2)"), so a port only counts once it answers.
 */
public final class AdbMdns {
    public static final String PAIRING = "_adb-tls-pairing._tcp.";
    public static final String CONNECT = "_adb-tls-connect._tcp.";
    /** Only ports that don't answer so far: after this long without another one, asks afresh. */
    private static final long ASK_AGAIN_MS = 1500;
    private static final int ASK_AGAIN = 0, NONE = -1;

    private AdbMdns() {}

    /** Returns the discovered local port, or -1 on timeout. Must be called off the main thread. */
    public static int findLocalPort(Context context, String serviceType, long timeoutMs) {
        NsdManager nsd = (NsdManager) context.getApplicationContext().getSystemService(Context.NSD_SERVICE);
        if (nsd == null) return NONE;
        long end = SystemClock.elapsedRealtime() + timeoutMs;
        int port;
        do {
            port = look(nsd, serviceType, end);
        } while (port == ASK_AGAIN);
        return port;
    }

    private static int look(NsdManager nsd, String serviceType, long end) {
        Finder finder = new Finder(nsd);
        try {
            nsd.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, finder);
            boolean dead = false;
            while (true) {
                long left = end - SystemClock.elapsedRealtime();
                if (left <= 0) return NONE;
                InetSocketAddress at = finder.found.poll(dead ? Math.min(left, ASK_AGAIN_MS) : left, TimeUnit.MILLISECONDS);
                if (at == null) return dead ? ASK_AGAIN : NONE;
                if (at == Finder.FAILED) return NONE;
                if (answers(at)) return at.getPort();
                dead = true;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return NONE;
        } catch (RuntimeException e) {
            return NONE;
        } finally {
            try { nsd.stopServiceDiscovery(finder); } catch (RuntimeException ignored) {}
        }
    }

    private static boolean answers(InetSocketAddress at) {
        for (InetSocketAddress a : new InetSocketAddress[] {new InetSocketAddress("127.0.0.1", at.getPort()), at}) {
            try (Socket s = new Socket()) {
                s.connect(a, 1000);
                return true;
            } catch (IOException ignored) {
            }
        }
        return false;
    }

    /** Collects where this TV's services are. One is resolved at a time: before Android 14 a second one is refused. */
    private static final class Finder implements NsdManager.DiscoveryListener {
        static final InetSocketAddress FAILED = new InetSocketAddress(0);
        final BlockingQueue<InetSocketAddress> found = new LinkedBlockingQueue<>();
        private final NsdManager nsd;
        private final Set<String> localIps = localAddresses();
        private final Queue<NsdServiceInfo> waiting = new ArrayDeque<>();
        private boolean resolving;

        Finder(NsdManager nsd) {
            this.nsd = nsd;
        }

        @Override public void onDiscoveryStarted(String regType) {}
        @Override public void onDiscoveryStopped(String serviceType) {}
        @Override public void onStartDiscoveryFailed(String serviceType, int errorCode) { found.add(FAILED); }
        @Override public void onStopDiscoveryFailed(String serviceType, int errorCode) {}
        @Override public void onServiceLost(NsdServiceInfo info) {}

        @Override
        public synchronized void onServiceFound(NsdServiceInfo info) {
            waiting.add(info);
            if (!resolving) next();
        }

        private synchronized void next() {
            NsdServiceInfo info = waiting.poll();
            resolving = info != null;
            if (!resolving) return;
            try {
                nsd.resolveService(info, new NsdManager.ResolveListener() {
                    @Override public void onResolveFailed(NsdServiceInfo s, int errorCode) { next(); }

                    @Override
                    public void onServiceResolved(NsdServiceInfo s) {
                        InetAddress host = s.getHost();
                        if (host != null && (host.isLoopbackAddress() || localIps.contains(host.getHostAddress()))) {
                            found.add(new InetSocketAddress(host, s.getPort()));
                        }
                        next();
                    }
                });
            } catch (RuntimeException e) {
                next();
            }
        }
    }

    private static Set<String> localAddresses() {
        Set<String> out = new HashSet<>();
        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            while (ifaces != null && ifaces.hasMoreElements()) {
                Enumeration<InetAddress> addrs = ifaces.nextElement().getInetAddresses();
                while (addrs.hasMoreElements()) {
                    String ip = addrs.nextElement().getHostAddress();
                    if (ip != null) out.add(ip);
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }
}
