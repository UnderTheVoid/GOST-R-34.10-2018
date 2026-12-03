package dev.gost;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ElipticCurveTest {
    private static final EllipticCurve CURVE = new EllipticCurve(BigInteger.valueOf(17), BigInteger.valueOf(2), BigInteger.valueOf(2));

    private static BigInteger bi(long n) {
        return BigInteger.valueOf(n);
    }

    private static final ECPoint P = ECPoint.of(bi(5), bi(1));
    
    private static final ECPoint[] MULTIPLES = {
        null,
        ECPoint.of(bi(5), bi(1)),   // 1P
        ECPoint.of(bi(6), bi(3)),   // 2P
        ECPoint.of(bi(10), bi(6)),  // 3P
        ECPoint.of(bi(3), bi(1)),   // 4P
        ECPoint.of(bi(9), bi(16)),  // 5P
        ECPoint.of(bi(16), bi(13)), // 6P
        ECPoint.of(bi(0), bi(6)),   // 7P
        ECPoint.of(bi(13), bi(7)),  // 8P
        ECPoint.of(bi(7), bi(6)),   // 9P
        ECPoint.of(bi(7), bi(11)),  // 10P
        ECPoint.of(bi(13), bi(10)), // 11P
        ECPoint.of(bi(0), bi(11)),  // 12P
        ECPoint.of(bi(16), bi(4)),  // 13P
        ECPoint.of(bi(9), bi(1)),   // 14P
        ECPoint.of(bi(3), bi(16)),  // 15P
        ECPoint.of(bi(10), bi(11)), // 16P
        ECPoint.of(bi(6), bi(14)),  // 17P
        ECPoint.of(bi(5), bi(16)),  // 18P
        ECPoint.INFINITY,           // 19P = O
    };

    @Test
    void tableOfMultiplesReproducesHandTable() {
        for (int k = 1; k <= 19; k++) {
            assertEquals(MULTIPLES[k], CURVE.multiply(bi(k), P),
                    "Не сошлось для k = " + k);
        }
    }

    @Test
    void additionAndDoublingMatchHandCalculations() {
        assertEquals(ECPoint.of(bi(3), bi(16)),
                CURVE.add(ECPoint.of(bi(0), bi(6)), ECPoint.of(bi(13), bi(7))));
        assertEquals(ECPoint.of(bi(9), bi(1)),
                CURVE.add(ECPoint.of(bi(0), bi(6)), ECPoint.of(bi(0), bi(6))));
    }
    
    @Test
    void infinityIsNeutralAndOppositesCancel() {
        assertEquals(P, CURVE.add(P, ECPoint.INFINITY));
        assertEquals(ECPoint.INFINITY,
                CURVE.add(ECPoint.of(bi(5), bi(1)), ECPoint.of(bi(5), bi(16))));
    }

     @Test
    void allTablePointsLieOnCurve() {
        for (int k = 1; k <= 18; k++) {
            assertTrue(CURVE.isOnCurve(MULTIPLES[k]), "точка " + k + "P не на кривой");
        }
    }
    
}


