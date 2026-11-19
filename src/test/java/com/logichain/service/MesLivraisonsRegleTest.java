package com.logichain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MesLivraisonsRegleTest {

    @Test
    void leRoleClient_estAccepte_quelleQueSoitLaCasse() {
        assertDoesNotThrow(() -> LivraisonService.exigerClient("CLIENT"));
        assertDoesNotThrow(() -> LivraisonService.exigerClient("client"));
    }

    @Test
    void unAutreRole_estRefuse() {
        assertThrows(SecurityException.class, () -> LivraisonService.exigerClient("GESTIONNAIRE"));
        assertThrows(SecurityException.class, () -> LivraisonService.exigerClient("ENTREPOT"));
    }

    @Test
    void unRoleAbsent_estRefuse() {
        assertThrows(SecurityException.class, () -> LivraisonService.exigerClient(null));
        assertThrows(SecurityException.class, () -> LivraisonService.exigerClient(""));
    }
}