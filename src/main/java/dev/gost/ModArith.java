package dev.gost;

import java.math.BigInteger;

public final class ModArith {
    
    private ModArith() {}

    public static BigInteger mod(BigInteger a, BigInteger m) {
        return a.mod(m);
    }

    public static BigInteger add(BigInteger a, BigInteger b, BigInteger m) {
        return a.add(b).mod(m);
    }

    public static BigInteger sub(BigInteger a, BigInteger b, BigInteger m) {
        return a.subtract(b).mod(m);
    }

    public static BigInteger mul(BigInteger a, BigInteger b, BigInteger m) {
        return a.multiply(b).mod(m);
    }

    public static BigInteger inverse(BigInteger a, BigInteger m) {
        BigInteger r0 = a.mod(m);
        BigInteger r1 = m;
        BigInteger s0 = BigInteger.ONE;
        BigInteger s1 = BigInteger.ZERO;

        while (!r1.equals(BigInteger.ZERO)) {
            BigInteger q = r0.divide(r1);
            BigInteger nextR = r0.subtract(q.multiply(r1));
            BigInteger nextS = s0.subtract(q.multiply(s1));

            r0 = r1;
            r1 = nextR;
            s0 = s1;
            s1 = nextS;
        }

        if (!r0.equals(BigInteger.ONE)) {
            throw new IllegalArgumentException("Нет обратного: НОД(" + a + "," + m + ") = " + r0);
        }

        return s0.mod(m);
    }

    public static BigInteger pow(BigInteger base, BigInteger exp, BigInteger m) {
        BigInteger result = BigInteger.ONE;
        BigInteger b = base.mod(m);
        BigInteger e = exp;

        while (e.signum() > 0) {
            if (e.testBit(0)) {
                result = result.multiply(b).mod(m);
            }
            
            e = e.shiftRight(1);
            b = b.multiply(b).mod(m);
        }

        return result;
    }

}
