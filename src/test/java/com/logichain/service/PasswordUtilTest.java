
package com.logichain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void doitVerifierLeBonMotDePasse() {
        char[] password = "demo".toCharArray();

        String hash = PasswordUtil.hash(password);

        assertTrue(
                PasswordUtil.verify("demo".toCharArray(), hash)
        );
    }

    @Test
    void doitRefuserUnMauvaisMotDePasse() {
        char[] password = "demo".toCharArray();

        String hash = PasswordUtil.hash(password);

        assertFalse(
                PasswordUtil.verify("incorrect".toCharArray(), hash)
        );
    }

    @Test
    void deuxHachagesDoiventEtreDifferents() {
        String hash1 = PasswordUtil.hash("demo".toCharArray());
        String hash2 = PasswordUtil.hash("demo".toCharArray());

        assertNotEquals(hash1, hash2);
    }
}
