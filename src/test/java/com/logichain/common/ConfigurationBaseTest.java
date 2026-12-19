package com.logichain.common;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationBaseTest {

    private static Map<String, String> envNeon() {
        Map<String, String> e = new HashMap<>();
        e.put("DB_HOST", "ep-exemple-123456.eu-central-1.aws.neon.tech");
        e.put("DB_PORT", "5432");
        e.put("DB_NAME", "neondb");
        e.put("DB_USERNAME", "neondb_owner");
        e.put("DB_PASSWORD", "S3cr&t/pa$$:mot@passe");
        e.put("DB_SSL_MODE", "require");
        return e;
    }

    @Test
    void configurationValideEtUrlJdbc() {
        ConfigurationBase c = ConfigurationBase.depuis(envNeon());
        assertEquals("ep-exemple-123456.eu-central-1.aws.neon.tech", c.getHote());
        assertEquals(5432, c.getPort());
        assertEquals("neondb", c.getNomBase());
        assertEquals("neondb_owner", c.getUtilisateur());
        assertEquals("jdbc:postgresql://ep-exemple-123456.eu-central-1.aws.neon.tech:5432/neondb"
                + "?sslmode=require&connectTimeout=15&ApplicationName=LogiChain", c.urlJdbc());
    }

    @Test
    void leMotDePasseNApparaitNiDansLUrlNiDansToString() {
        ConfigurationBase c = ConfigurationBase.depuis(envNeon());
        assertFalse(c.urlJdbc().contains("S3cr"));
        assertFalse(c.toString().contains("S3cr"));
        assertTrue(c.toString().contains("********"));
    }

    @Test
    void portEtModeSslOntDesValeursParDefaut() {
        Map<String, String> e = envNeon();
        e.remove("DB_PORT");
        e.remove("DB_SSL_MODE");
        ConfigurationBase c = ConfigurationBase.depuis(e);
        assertEquals(5432, c.getPort());
        assertEquals("require", c.getModeSsl());
        e.put("DB_PORT", " ");
        e.put("DB_SSL_MODE", "");
        assertEquals(5432, ConfigurationBase.depuis(e).getPort());
    }

    @Test
    void verifyFullEstAccepteEtNormalise() {
        Map<String, String> e = envNeon();
        e.put("DB_SSL_MODE", " Verify-Full ");
        assertEquals("verify-full", ConfigurationBase.depuis(e).getModeSsl());
    }

    @Test
    void variablesManquantesSontNommeesSansRevelerLesValeurs() {
        Map<String, String> e = envNeon();
        e.remove("DB_HOST");
        e.put("DB_PASSWORD", " ");
        assertEquals(List.of("DB_HOST", "DB_PASSWORD"), ConfigurationBase.manquantes(e));
        assertFalse(ConfigurationBase.estDefinie(e));
        ValidationException ex = assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e));
        assertTrue(ex.getMessage().contains("DB_HOST, DB_PASSWORD"));
        assertTrue(ex.getMessage().contains(".env.example"));
        assertTrue(ConfigurationBase.estDefinie(envNeon()));
        assertFalse(ConfigurationBase.estDefinie(new HashMap<>()));
    }

    @Test
    void modesSslSansChiffrementRefuses() {
        for (String mode : new String[]{"disable", "allow", "prefer", "n'importe-quoi"}) {
            Map<String, String> e = envNeon();
            e.put("DB_SSL_MODE", mode);
            ValidationException ex = assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e), mode);
            assertTrue(ex.getMessage().contains("TLS"));
        }
    }

    @Test
    void hoteInvalideRefuse() {
        for (String hote : new String[]{"https://ep-x.neon.tech", "ep-x.neon.tech:5432", "ep x.neon.tech", "ep-x.neon.tech/neondb", "-ep.neon.tech", "ep.neon.tech?x=1"}) {
            Map<String, String> e = envNeon();
            e.put("DB_HOST", hote);
            assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e), hote);
        }
    }

    @Test
    void portEtNomDeBaseInvalidesRefuses() {
        for (String port : new String[]{"abc", "0", "70000", "-1"}) {
            Map<String, String> e = envNeon();
            e.put("DB_PORT", port);
            assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e), port);
        }
        for (String nom : new String[]{"neon db", "base;DROP", "a/b", "x".repeat(64)}) {
            Map<String, String> e = envNeon();
            e.put("DB_NAME", nom);
            assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e), nom);
        }
    }

    @Test
    void caracteresDeControleRefusesDansLesIdentifiants() {
        Map<String, String> e = envNeon();
        e.put("DB_PASSWORD", "abc\ndef");
        ValidationException ex = assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e));
        assertFalse(ex.getMessage().contains("abc"));
    }

    @Test
    void lesMessagesDErreurNeContiennentJamaisLeMotDePasse() {
        Map<String, String> e = envNeon();
        e.put("DB_SSL_MODE", "disable");
        assertFalse(assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e)).getMessage().contains("S3cr"));
        e.put("DB_PORT", "zzz");
        assertFalse(assertThrows(ValidationException.class, () -> ConfigurationBase.depuis(e)).getMessage().contains("S3cr"));
    }
}
