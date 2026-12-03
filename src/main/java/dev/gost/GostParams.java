package dev.gost;

import java.math.BigInteger;

public final class GostParams {
    public static final BigInteger P = new BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFD97", 16);
    public static final BigInteger A = new BigInteger("C2173F1513981673AF4892C23035A27CE25E2013BF95AA33B22C656F277E7335", 16);
    public static final BigInteger B = new BigInteger("295F9BAE7428ED9CCC20E7C359A9D41A22FCCD9108E17BF7BA9337A6F8AE9513", 16);
    public static final BigInteger ORDER_Q = new BigInteger("400000000000000000000000000000000FD8CDDFC87B6635C115AF556C360C67", 16);
    public static final ECPoint BASE_POINT = ECPoint.of(
        new BigInteger("91E38443A5E82C0D880923425712B2BB658B9196932E02C78B2582FE742DAA28", 16),
        new BigInteger("32879423AB1A0375895786C4BB46E9565FDE0B5344766740AF268ADB32322E5C", 16)
    );
    public static final EllipticCurve CURVE = new EllipticCurve(P, A, B);
    public static final GostSigner SIGNER = new GostSigner(CURVE, ORDER_Q, BASE_POINT);

    private GostParams() {}
}