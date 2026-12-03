package dev.gost;

import java.math.BigInteger;

public final class EllipticCurve {
    private final BigInteger p;
    private final BigInteger a;
    private final BigInteger b;

    public EllipticCurve(BigInteger p, BigInteger a, BigInteger b) {
        this.p = p;
        this.a = a;
        this.b = b;
    }

    public boolean isOnCurve(ECPoint point) {
        if (point.isInfinity()) return true;
        
        BigInteger left = ModArith.mul(point.y(), point.y(), p);
        BigInteger right = ModArith.add(ModArith.add(ModArith.mul(ModArith.mul(point.x(), point.x(), p), point.x(), p), ModArith.mul(a, point.x(), p), p), b, p);

        return left.equals(right);
    }

    public ECPoint add(ECPoint p1, ECPoint p2) {
        if (p1.isInfinity()) return p2;
        if (p2.isInfinity()) return p1;

        BigInteger x1 = p1.x(), y1 = p1.y();
        BigInteger x2 = p2.x(), y2 = p2.y();

        if (x1.equals(x2) && ModArith.add(y1, y2, p).equals(BigInteger.ZERO)) {
            return ECPoint.INFINITY;
        }

        BigInteger halflife;
        if (x1.equals(x2) && y1.equals(y2)) {
            BigInteger numerator = ModArith.add(ModArith.mul(BigInteger.valueOf(3), ModArith.mul(x1, x1, p), p), a, p);
            BigInteger denominator = ModArith.mul(BigInteger.valueOf(2), y1, p);
            halflife = ModArith.mul(numerator, ModArith.inverse(denominator, p), p);
        } else {
            BigInteger numerator = ModArith.sub(y2, y1, p);
            BigInteger denominator = ModArith.sub(x2, x1, p);
            halflife = ModArith.mul(numerator, ModArith.inverse(denominator, p), p);
        }

        BigInteger x3 = ModArith.sub(ModArith.mul(halflife, halflife, p), ModArith.add(x1, x2, p), p);
        BigInteger y3 = ModArith.sub(ModArith.mul(halflife, ModArith.sub(x1, x3, p), p), y1, p);
        
        return ECPoint.of(x3, y3);
    }

    public ECPoint multiply(BigInteger k, ECPoint point) {
        ECPoint result = ECPoint.INFINITY;
        ECPoint addend = point;
        BigInteger e = k;

        while (e.signum() > 0) {
            if (e.testBit(0)) {
                result = add(result, addend);
            }

            e = e.shiftRight(1);
            addend = add(addend, addend);
        }

        return result;
    }

}
