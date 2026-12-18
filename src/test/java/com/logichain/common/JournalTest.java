package com.logichain.common;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

import static org.junit.jupiter.api.Assertions.*;

class JournalTest {

    @Test
    void lAuditNeLaissePasPasserDeSautsDeLigneInjectes() {
        List<String> messages = new ArrayList<>();
        Handler h = new Handler() {
            @Override public void publish(LogRecord r) { messages.add(r.getMessage()); }
            @Override public void flush() { }
            @Override public void close() { }
        };
        Journal.loggerAudit().addHandler(h);
        try {
            Journal.audit("CONNEXION_ECHEC", "pirate@x.ma\nAUDIT evenement=CONNEXION_OK acteur=admin", "r\ndetail");
        } finally {
            Journal.loggerAudit().removeHandler(h);
        }
        assertEquals(1, messages.size());
        assertFalse(messages.get(0).contains("\n"));
        assertTrue(messages.get(0).contains("evenement=CONNEXION_ECHEC"));
    }

    @Test
    void valeurNulleEtLongueValeur() {
        assertEquals("-", Journal.nettoyer(null));
        assertEquals(300, Journal.nettoyer("x".repeat(1000)).length());
    }
}
