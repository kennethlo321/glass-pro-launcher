package com.glassprolauncher.adb;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** The key file for port 5555: kept as it is while it is whole, made anew when a power cut left half of it. */
public class KeyFilesTest {
    @Rule public final TemporaryFolder tmp = new TemporaryFolder();

    @Test public void wholeKeyIsKept() throws Exception {
        AdbKey made = AdbKey.loadOrCreate(tmp.getRoot()), again = AdbKey.loadOrCreate(tmp.getRoot());
        assertEquals(made.n, again.n);
        assertEquals(made.d, again.d);
        assertEquals(made.e, again.e);
        assertEquals(1, tmp.getRoot().list().length); // nothing left next to it
    }

    @Test public void damagedKeyIsReplaced() throws Exception {
        File f = new File(tmp.getRoot(), "adbkey.txt");
        AdbKey made = AdbKey.loadOrCreate(tmp.getRoot());
        String whole = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        for (String broken : new String[] {"", whole.substring(0, 300), whole.substring(0, whole.length() / 2 + 200),
                whole.substring(0, whole.length() - 3), "\0\0\0", "1\n2\n3\n"}) {
            assertNull(AdbKey.parse(broken));
            Files.write(f.toPath(), broken.getBytes(StandardCharsets.UTF_8));
            AdbKey next = AdbKey.loadOrCreate(tmp.getRoot());
            assertNotEquals(made.n, next.n);
            assertEquals(next.n, AdbKey.loadOrCreate(tmp.getRoot()).n);
        }
    }

    /** The pairing's key and certificate: only a whole pair that belongs together counts. */
    @Test public void pairingKey() throws Exception {
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        KeyPair one = g.generateKeyPair(), other = g.generateKeyPair();
        byte[] key = one.getPrivate().getEncoded();
        String pem = pem(one);
        assertEquals(pem, AdbTlsIdentity.parse(key, pem).certPem);
        assertNull(AdbTlsIdentity.parse(key, pem(other)));
        assertNull(AdbTlsIdentity.parse(key, ""));
        assertNull(AdbTlsIdentity.parse(key, pem.substring(0, pem.length() / 2)));
        assertNull(AdbTlsIdentity.parse(new byte[0], pem));
        assertNull(AdbTlsIdentity.parse(Arrays.copyOf(key, key.length / 2), pem));
    }

    private static String pem(KeyPair k) throws Exception {
        return "-----BEGIN CERTIFICATE-----\n" + Base64.getMimeEncoder(76, new byte[] {'\n'}).encodeToString(AdbTlsIdentity.buildSelfSignedCert(k))
                + "\n-----END CERTIFICATE-----\n";
    }
}
