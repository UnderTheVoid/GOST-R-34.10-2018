package dev.gost;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public final class GostSigner {

    private final EllipticCurve curve;
    private final BigInteger q;
    private final ECPoint p;
    private final SecureRandom random = new SecureRandom();

    public GostSigner(EllipticCurve curve, BigInteger q, ECPoint p) {
        this.curve = curve;
        this.q = q;
        this.p = p;
    }

    public GostKeyPair generateKeyPair() {
        BigInteger secretKey = randomInRange(q);
        return new GostKeyPair(secretKey, publicKeyFor(secretKey));
    }

    public ECPoint publicKeyFor(BigInteger secretKey) {
        return curve.multiply(secretKey, p);
    }

    public GostSignature sign(BigInteger hash, BigInteger secretKey, BigInteger k) {
        BigInteger alpha = hash.mod(q);
        if (alpha.equals(BigInteger.ZERO)) {
            alpha = BigInteger.ONE;
        }

        ECPoint c = curve.multiply(k, p);
        BigInteger r = c.x().mod(q);
        if (r.equals(BigInteger.ZERO)) {
            throw new IllegalArgumentException("r = 0: необходим другой k");
        }

        BigInteger s = ModArith.add(
                ModArith.mul(r, secretKey, q),
                ModArith.mul(k, alpha, q),
                q);
        if (s.equals(BigInteger.ZERO)) {
            throw new IllegalArgumentException("s = 0: необходим другой k");
        }
        return new GostSignature(r, s);
    }

    public GostSignature sign(byte[] message, BigInteger secretKey, BigInteger k) {
        return sign(Streebog.hashSB(message), secretKey, k);
    }

    public GostSignature sign(byte[] message, BigInteger secretKey) {
        while (true) {
            BigInteger k = randomInRange(q);
            try {
                return sign(message, secretKey, k);
            } catch (IllegalArgumentException e) {
            }
        }
    }

    public GostSignature signMessage(String message, BigInteger secretKey) {
        return sign(message.getBytes(StandardCharsets.UTF_8), secretKey);
    }

    public GostSignature signMessage(String message, BigInteger secretKey, BigInteger k) {
        return sign(Streebog.hashSB(message), secretKey, k);
    }

    public boolean verify(BigInteger hash, GostSignature signature, ECPoint publicKey) {
        BigInteger r = signature.r(), s = signature.s();
        if (r.compareTo(BigInteger.ZERO) <= 0 || r.compareTo(q) >= 0
                || s.compareTo(BigInteger.ZERO) <= 0 || s.compareTo(q) >= 0) {
            return false;
        }

        BigInteger alpha = hash.mod(q);
        if (alpha.equals(BigInteger.ZERO)) {
            alpha = BigInteger.ONE;
        }

        BigInteger v = ModArith.inverse(alpha, q);
        BigInteger z1 = ModArith.mul(s, v, q);
        BigInteger z2 = ModArith.mul(ModArith.sub(q, r, q), v, q);

        ECPoint c = curve.add(curve.multiply(z1, p), curve.multiply(z2, publicKey));
        return c.x().mod(q).equals(r);
    }

    public boolean verify(byte[] message, GostSignature signature, ECPoint publicKey) {
        return verify(Streebog.hashSB(message), signature, publicKey);
    }

    public boolean verifyMessage(String message, GostSignature signature, ECPoint publicKey) {
        return verify(Streebog.hashSB(message), signature, publicKey);
    }

    private BigInteger randomInRange(BigInteger upperExclusive) {
        BigInteger value;
        do {
            value = new BigInteger(upperExclusive.bitLength(), random);
        } while (value.compareTo(upperExclusive) >= 0 || value.signum() <= 0);
        return value;
    }
}