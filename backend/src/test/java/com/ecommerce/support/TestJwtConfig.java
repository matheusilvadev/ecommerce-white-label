package com.ecommerce.support;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Gera um par de chaves RSA em memória para uso nos testes de integração.
 *
 * Uso nos testes com @DynamicPropertySource:
 * <pre>
 *   @DynamicPropertySource
 *   static void jwtProperties(DynamicPropertyRegistry registry) {
 *       registry.add("jwt.private-key", TestJwtConfig::privateKeyPem);
 *       registry.add("jwt.public-key",  TestJwtConfig::publicKeyPem);
 *   }
 * </pre>
 */
public final class TestJwtConfig {

    private static final KeyPair KEY_PAIR = generateKeyPair();

    private TestJwtConfig() {}

    public static String privateKeyPem() {
        String encoded = Base64.getEncoder()
            .encodeToString(KEY_PAIR.getPrivate().getEncoded());
        return "-----BEGIN PRIVATE KEY-----\n" + encoded + "\n-----END PRIVATE KEY-----";
    }

    public static String publicKeyPem() {
        String encoded = Base64.getEncoder()
            .encodeToString(KEY_PAIR.getPublic().getEncoded());
        return "-----BEGIN PUBLIC KEY-----\n" + encoded + "\n-----END PUBLIC KEY-----";
    }

    /** Expõe o par de chaves caso algum teste precise assinar tokens manualmente. */
    public static KeyPair keyPair() {
        return KEY_PAIR;
    }

    private static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
}
