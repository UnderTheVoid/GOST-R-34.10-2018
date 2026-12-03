package dev.gost;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ModArithTest {
    
    private static final BigInteger M17 = BigInteger.valueOf(17);

    @Test
    void modKeepsResultInRange() {
        assertEquals(BigInteger.valueOf(3), ModArith.mod(BigInteger.valueOf(-17), BigInteger.valueOf(5)));
        assertEquals(BigInteger.valueOf(8), ModArith.mod(BigInteger.valueOf(-3), BigInteger.valueOf(11)));
        assertEquals(BigInteger.ONE, ModArith.mod(BigInteger.valueOf(-50), M17));
    }

    @Test
    void inverseMatchesHandCalculations() {
        assertEquals(BigInteger.valueOf(8), ModArith.inverse(BigInteger.valueOf(7), BigInteger.valueOf(11)));
        assertEquals(BigInteger.valueOf(17), ModArith.inverse(BigInteger.valueOf(5), BigInteger.valueOf(21)));
        assertEquals(BigInteger.valueOf(4), ModArith.inverse(BigInteger.valueOf(13), M17));
    }

    @Test
    void inverseThrowsWhenGcdIsNotOne() {
        assertThrows(IllegalArgumentException.class, () -> ModArith.inverse(BigInteger.valueOf(6), BigInteger.valueOf(21)));
    }

    @Test
    void powUsesSquareAndMultiply() {
        assertEquals(BigInteger.ONE, ModArith.pow(BigInteger.valueOf(2), BigInteger.valueOf(1000), BigInteger.valueOf(11)));
        assertEquals(BigInteger.valueOf(4), ModArith.pow(BigInteger.valueOf(3), BigInteger.valueOf(100), BigInteger.valueOf(7)));
        assertEquals(BigInteger.valueOf(12), ModArith.pow(BigInteger.valueOf(3), BigInteger.valueOf(13), M17));
    }

    
}

