package dev.gost;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StreebogTest {

    private static final BigInteger D =
            new BigInteger("2DFBC5B10D1E1C39D6D92A6A7E9C0A1F9C04A6F22394D4A5E1B6C3A4D5279B41", 16);
    private static final BigInteger K =
            new BigInteger("0A1B2C3D4E5F60718293A4B5C6D7E8F9000102030405060708090A0B0C0D0E0F", 16);

    @Test
    void hashMatchesOfficialRfc6986Vector() {
            assertEquals(
                new BigInteger("00557BE5E584FD52A449B16B0251D05D27F94AB76CBAA6DA890B59D8EF1E159D", 16),
                Streebog.hashSB("012345678901234567890123456789012345678901234567890123456789012")
            );
    }

    @Test
    void messageCycleSignsAndVerifies() {
        GostSignature signature =
                GostParams.SIGNER.signMessage("Привет встречаемся в 19:00", D, K);
        assertTrue(GostParams.SIGNER.verifyMessage(
                "Привет встречаемся в 19:00", signature, GostParams.SIGNER.publicKeyFor(D))
            );
    }

    @Test
    void verificationFailsForChangedMessage() {
        GostSignature signature =
                GostParams.SIGNER.signMessage("Привет встречаемся в 19:00", D, K);
        assertFalse(GostParams.SIGNER.verifyMessage(
                "Привет встречаемся в 20:00", signature, GostParams.SIGNER.publicKeyFor(D))
            );
    }

    @Test
    void byteAndStringSigningMatch() {
        byte[] bytes = "Привет, встречаемся в 19:00".getBytes(StandardCharsets.UTF_8);
        assertEquals(
                GostParams.SIGNER.sign(bytes, D, K),
                GostParams.SIGNER.signMessage("Привет, встречаемся в 19:00", D, K));
    }
}