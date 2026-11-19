package com.logichain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentServiceRegleTest {

    @Test
    void leGestionnaire_estAccepte_quelleQueSoitLaCasse() {
        assertDoesNotThrow(() -> IncidentService.exigerGestionnaire("GESTIONNAIRE"));
        assertDoesNotThrow(() -> IncidentService.exigerGestionnaire("gestionnaire"));
    }

    @Test
    void unAutreRole_estRefuse() {
        assertThrows(SecurityException.class, () -> IncidentService.exigerGestionnaire("CLIENT"));
        assertThrows(SecurityException.class, () -> IncidentService.exigerGestionnaire("ENTREPOT"));
        assertThrows(SecurityException.class, () -> IncidentService.exigerGestionnaire("FOURNISSEUR"));
    }

    @Test
    void unRoleAbsent_estRefuse() {
        assertThrows(SecurityException.class, () -> IncidentService.exigerGestionnaire(null));
        assertThrows(SecurityException.class, () -> IncidentService.exigerGestionnaire(""));
    }
}