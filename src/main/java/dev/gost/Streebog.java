package dev.gost;

import org.bouncycastle.crypto.digests.GOST3411_2012_256Digest;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

public final class Streebog {
    
    private Streebog() {}

    public static BigInteger hashSB(String message) {
        return hashSB(message.getBytes(StandardCharsets.UTF_8));
    }

    public static BigInteger hashSB(byte[] message) {
        GOST3411_2012_256Digest digest = new GOST3411_2012_256Digest();
        digest.update(message, 0, message.length);
        byte[] hash = new byte[digest.getDigestSize()];
        digest.doFinal(hash, 0);
        byte[] standardOrder = reverse(hash);
        return new BigInteger(1, standardOrder);
    }

    private static byte[] reverse(byte[] array) {
        byte[] reversed = new byte[array.length];

        for (int i = 0; i < array.length; i++) {
            reversed[i] = array[array.length - 1 - i];
        }

        return reversed;
    }

}
