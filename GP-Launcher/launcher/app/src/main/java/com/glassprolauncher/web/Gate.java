package com.glassprolauncher.web;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

/**
 * Who may use the phone page: the one-time key from the QR code (128 random bits, new each time the
 * QR panel opens) and one phone at a time. A phone that stops checking in for LOCK_MS frees its
 * place; the TV can also send it away. Too many wrong keys shut the server (someone guessing).
 * Pure Java: tested on the computer.
 */
public final class Gate {

    public static final long LOCK_MS = 120_000;
    public static final int MAX_BAD_KEYS = 10;

    public enum Result { OK, BAD_KEY, BUSY, LOCKED_OUT }

    private String key;
    private String owner;
    private long ownerSeen;
    private int badKeys;

    public Gate() {
        newKey();
    }

    /** A fresh key; the phone using the old one is sent away. Returns the key. */
    public synchronized String newKey() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        key = base64Url(b);
        owner = null;
        badKeys = 0;
        return key;
    }

    /** The key from before the app was ended under the phone: that phone goes on with it. */
    public synchronized void takeUp(String oldKey) {
        key = oldKey;
        owner = null;
        badKeys = 0;
    }

    public synchronized String key() {
        return key;
    }

    /** Frees the phone's place (the TV's "Disconnect phone"); the key stays the same. */
    public synchronized void release() {
        owner = null;
    }

    public synchronized boolean phoneConnected(long now) {
        return owner != null && now - ownerSeen <= LOCK_MS;
    }

    /** Checks a request's key and session (a random id the page makes for itself). */
    public synchronized Result check(String givenKey, String session, long now) {
        if (badKeys >= MAX_BAD_KEYS) return Result.LOCKED_OUT;
        if (givenKey == null || !constantTimeEquals(givenKey, key)) {
            badKeys++;
            return badKeys >= MAX_BAD_KEYS ? Result.LOCKED_OUT : Result.BAD_KEY;
        }
        if (session == null || session.length() < 8 || session.length() > 64) return Result.BAD_KEY;
        if (owner != null && !owner.equals(session) && now - ownerSeen <= LOCK_MS) return Result.BUSY;
        owner = session;
        ownerSeen = now;
        return Result.OK;
    }

    static boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    static String base64Url(byte[] b) {
        final String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
        StringBuilder sb = new StringBuilder();
        int bits = 0, value = 0;
        for (byte x : b) {
            value = (value << 8) | (x & 0xFF);
            bits += 8;
            while (bits >= 6) {
                bits -= 6;
                sb.append(alphabet.charAt((value >>> bits) & 63));
            }
        }
        if (bits > 0) sb.append(alphabet.charAt((value << (6 - bits)) & 63));
        return sb.toString();
    }
}
