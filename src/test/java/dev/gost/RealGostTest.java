package dev.gost;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RealGostTest {

    private static final BigInteger D =
            new BigInteger("2DFBC5B10D1E1C39D6D92A6A7E9C0A1F9C04A6F22394D4A5E1B6C3A4D5279B41", 16);
    private static final BigInteger K =
            new BigInteger("0A1B2C3D4E5F60718293A4B5C6D7E8F9000102030405060708090A0B0C0D0E0F", 16);
    private static final BigInteger E =
            new BigInteger("E23F386F60AC310C7A0C612A1B8A7091D84D1FC1C34495548065AC3781B7FA6F", 16);

    @Test
    void basePointHasCorrectOrder() {
        assertEquals(ECPoint.INFINITY,
                GostParams.CURVE.multiply(GostParams.ORDER_Q, GostParams.BASE_POINT));
    }

    @Test
    void publicKeyMatchesPythonDemo() {
        assertEquals(ECPoint.of(
                        new BigInteger("6650084BCD02100252FB60141DB2FD11FCB636A2E9D240D7A61AD204205D2B8D", 16),
                        new BigInteger("E0E6BF20ED4B280A6DE5116288B672C50CA56664DB106A8597E14F6910A215A9", 16)),
                GostParams.SIGNER.publicKeyFor(D)
        );
    }

    @Test
    void signatureMatchesPythonDemo() {
        GostSignature signature = GostParams.SIGNER.sign(E, D, K);
        assertEquals(
                "30C6EE319BBA0A203F701BDA67E4C2A7448A600808BC8E54C5D263E92D9C455E"
                + "311819938C414F0F992BF1ACFD720B02C660F46242754B8DB785A89BA92007FC",
                signature.toHex()
        );
    }

    @Test
    void verificationPassesAndHexRoundTrips() {
        GostSignature signature = GostParams.SIGNER.sign(E, D, K);
        assertTrue(GostParams.SIGNER.verify(E, signature, GostParams.SIGNER.publicKeyFor(D)));
        assertEquals(signature, GostSignature.fromHex(signature.toHex()));
    }
}