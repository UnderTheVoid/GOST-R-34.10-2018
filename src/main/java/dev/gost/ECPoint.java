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
    
}
