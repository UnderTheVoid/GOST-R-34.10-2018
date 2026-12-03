package dev.gost;

import java.math.BigInteger;

public record GostSignature(BigInteger r, BigInteger s) {

    public static GostSignature fromHex(String hex) {
        if (hex == null || hex.length() != 128) {
            throw new IllegalArgumentException("Подпись hex должна быть ровно 128 символов");
        }

        BigInteger r = new BigInteger(hex.substring(0, 64), 16);
        BigInteger s = new BigInteger(hex.substring(64, 128), 16);

        return new GostSignature(r, s);
    }

    public String toHex() {
        String rHex = toPaddedHex(r);
        String sHex = toPaddedHex(s);
        return rHex + sHex;
    }

    private static String toPaddedHex(BigInteger n) {
        String hex = n.toString(16).toUpperCase();
        return "0".repeat(64 - hex.length()) + hex;
    }

}
