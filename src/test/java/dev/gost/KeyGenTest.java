package dev.gost;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyGenTest {

    @Test
    void generatedKeyPairIsConsistent() {
        GostKeyPair keyPair = GostParams.SIGNER.generateKeyPair();
        assertEquals(GostParams.SIGNER.publicKeyFor(keyPair.secretKey()), keyPair.publicKey());
        assertTrue(keyPair.secretKey().compareTo(BigInteger.ZERO) > 0);
        assertTrue(keyPair.secretKey().compareTo(GostParams.ORDER_Q) < 0);
    }

    @Test
    void signatureWithRandomKVerifies() {
        GostKeyPair keyPair = GostParams.SIGNER.generateKeyPair();
        GostSignature signature =
                GostParams.SIGNER.signMessage("Привет, встречаемся в 19:00", keyPair.secretKey());
        assertTrue(GostParams.SIGNER.verifyMessage(
                "Привет, встречаемся в 19:00", signature, keyPair.publicKey())
        );
    }

    @Test
    void eachSignatureUsesFreshK() {
        GostKeyPair keyPair = GostParams.SIGNER.generateKeyPair();
        GostSignature first = GostParams.SIGNER.signMessage("один и тот же текст", keyPair.secretKey());
        GostSignature second = GostParams.SIGNER.signMessage("один и тот же текст", keyPair.secretKey());
        assertNotEquals(first, second);
    }
}