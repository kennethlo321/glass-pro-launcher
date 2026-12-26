package com.glassprolauncher.adb;

import static org.junit.Assert.*;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** A shell command over the wireless debugging connection, against packets written down beforehand. */
public class ShellTest {

    private final ByteArrayOutputStream tv = new ByteArrayOutputStream(), sent = new ByteArrayOutputStream();

    private void packet(String cmd, int arg0, int arg1, byte[] data) throws IOException {
        byte[] h = new byte[24];
        System.arraycopy(cmd.getBytes(StandardCharsets.US_ASCII), 0, h, 0, 4);
        AdbClient.le(h, 4, arg0);
        AdbClient.le(h, 8, arg1);
        AdbClient.le(h, 12, data.length);
        tv.write(h);
        tv.write(data);
    }

    private AdbTlsClient client() {
        return new AdbTlsClient(new ByteArrayInputStream(tv.toByteArray()), sent);
    }

    private static final byte[] NONE = new byte[0];

    @Test public void charactersSplitOverPacketsStayWhole() throws Exception {
        byte[] text = "主頁鍵 ✓".getBytes(StandardCharsets.UTF_8);
        packet("OKAY", 7, 1, NONE);
        for (byte b : text) packet("WRTE", 7, 1, new byte[] {b});
        packet("CLSE", 7, 1, NONE);
        assertEquals("主頁鍵 ✓", client().shell("x"));
    }

    @Test public void eachCommandHearsOnlyItsOwnOutput() throws Exception {
        packet("OKAY", 7, 1, NONE);
        packet("WRTE", 7, 1, "one".getBytes());
        packet("CLSE", 7, 1, NONE);
        packet("WRTE", 7, 1, "late".getBytes());
        packet("CLSE", 7, 1, NONE);
        packet("OKAY", 8, 2, NONE);
        packet("WRTE", 8, 2, "two".getBytes());
        packet("CLSE", 8, 2, NONE);
        AdbTlsClient client = client();
        assertEquals("one", client.shell("x"));
        assertEquals("two", client.shell("y"));
    }

    @Test public void longOutputIsKeptAndAnEndlessOneIsCutAndClosed() throws Exception {
        packet("OKAY", 7, 1, NONE);
        for (int i = 0; i < 3000; i++) packet("WRTE", 7, 1, "0123456789".getBytes()); // more than 2000 packets
        packet("CLSE", 7, 1, NONE);
        assertEquals(30_000, client().shell("x").length());

        tv.reset();
        sent.reset();
        packet("OKAY", 7, 1, NONE);
        byte[] line = new byte[3000];
        for (int i = 0; i < 3000; i += 3) System.arraycopy("鍵".getBytes(StandardCharsets.UTF_8), 0, line, i, 3);
        for (int i = 0; i < 100; i++) packet("WRTE", 7, 1, line);
        String cut = client().shell("logcat");
        assertTrue(cut.endsWith("鍵\n…"));
        assertEquals(AdbClient.OUTPUT_MAX / 3 + 2, cut.length());
        byte[] all = sent.toByteArray(); // the last thing said is that it may stop
        assertEquals("CLSE", new String(Arrays.copyOfRange(all, all.length - 24, all.length - 20), StandardCharsets.US_ASCII));
    }

    @Test public void aCommandThatStartedIsNeverTakenForOneThatDidnt() throws Exception {
        packet("OKAY", 7, 1, NONE);
        packet("WRTE", 7, 1, "half".getBytes());
        try {
            client().shell("reboot"); // the connection goes with it
            fail("no end");
        } catch (AdbTlsClient.CutOff e) {
            assertEquals("half", e.output);
        }

        InputStream silent = new InputStream() {
            private final InputStream first = new ByteArrayInputStream(Arrays.copyOf(tv.toByteArray(), 24));
            @Override public int read() throws IOException {
                int c = first.read();
                if (c < 0) throw new java.net.SocketTimeoutException();
                return c;
            }
        };
        try {
            new AdbTlsClient(silent, sent).shell("sleep 1000");
            fail("no end");
        } catch (AdbTlsClient.CutOff e) {
            assertEquals("", e.output);
            assertEquals("no end after 100 s", e.getMessage());
        }

        try {
            new AdbTlsClient(new ByteArrayInputStream(NONE), sent).shell("x");
            fail("no answer");
        } catch (IOException e) {
            assertFalse("never started: the other way may run it", e instanceof AdbTlsClient.CutOff);
        }
    }
}
