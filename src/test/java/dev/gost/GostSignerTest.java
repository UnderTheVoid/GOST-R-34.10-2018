package dev.gost;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GostSignerTest {

    private static final GostSigner SIGNER = new GostSigner(
            new EllipticCurve(bi(17), bi(2), bi(2)),
            bi(19),
            ECPoint.of(bi(5), bi(1)));

    private static BigInteger bi(long n) {
        return BigInteger.valueOf(n);
    }

    @Test
    void publicKeyMatchesHandCalculation() {
        assertEquals(ECPoint.of(bi(10), bi(6)), SIGNER.publicKeyFor(bi(3)));
        assertEquals(ECPoint.of(bi(9), bi(16)), SIGNER.publicKeyFor(bi(5)));
    }

    @Test
    void signAndVerifyFullCycle() {
        GostSignature signature = SIGNER.sign(bi(15), bi(3), bi(4));
        assertEquals(new GostSignature(bi(3), bi(12)), signature);
        assertTrue(SIGNER.verify(bi(15), signature, SIGNER.publicKeyFor(bi(3))));
    }

    @Test
    void secondCycleFromHomework() {
        GostSignature signature = SIGNER.sign(bi(13), bi(6), bi(9));
        assertEquals(new GostSignature(bi(7), bi(7)), signature);
        assertTrue(SIGNER.verify(bi(13), signature, SIGNER.publicKeyFor(bi(6))));
    }

    @Test
    void zeroSRequiresAnotherK() {
        assertThrows(IllegalArgumentException.class,
                () -> SIGNER.sign(bi(13), bi(5), bi(9)));
    }

    @Test
    void verificationFailsForDifferentHash() {
        GostSignature signature = SIGNER.sign(bi(15), bi(3), bi(4));
        assertFalse(SIGNER.verify(bi(14), signature, SIGNER.publicKeyFor(bi(3))));
    }
}