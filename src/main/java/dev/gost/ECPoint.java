package dev.gost;

import java.math.BigInteger;

public record ECPoint(BigInteger x, BigInteger y) {

    public static final ECPoint INFINITY = new ECPoint(null, null);

    public boolean isInfinity() {
        return x == null;
    }

    public static ECPoint of(BigInteger x, BigInteger y) {
        return new ECPoint(x, y);
    }
    
    public String toHexPair() {
        return toPaddedHex(x) + " " + toPaddedHex(y);
    }

    public static ECPoint fromHexPair(String hexPair) {
        String[] parts = hexPair.trim().split("\\s+");

        if (parts.length != 2 || parts[0].length() != 64 || parts[1].length() != 64) {
            throw new IllegalArgumentException("Ожидается два 64-символьных hex-числа через пробел");
        }

        return new ECPoint(new BigInteger(parts[0], 16), new BigInteger(parts[1], 16));
    }

    private static String toPaddedHex(BigInteger n) {
        String hex = n.toString(16).toUpperCase();
        return "0".repeat(64 - hex.length()) + hex;
    }
}
