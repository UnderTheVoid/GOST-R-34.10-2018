package dev.gost;

import java.math.BigInteger;

public record GostKeyPair(BigInteger secretKey, ECPoint publicKey) {}

