package com.logichain.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LivraisonServiceTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 11, 20);

    private static BigDecimal d(String valeur) { return new BigDecimal(valeur); }

    @Test
    void saisieValide_neLevePasDErreur() {
        assertDoesNotThrow(() -> LivraisonService.validerSaisie(1L, 2L, d("200"), JOUR));
    }

    @Test
    void lotAbsent_estRefuse() {
        assertThrows(IllegalArgumentException.class, () -> LivraisonService.validerSaisie(null, 2L, d("1"), JOUR));
    }

    @Test
    void clientAbsent_estRefuse() {
        assertThrows(IllegalArgumentException.class, () -> LivraisonService.validerSaisie(1L, null, d("1"), JOUR));
    }

    @Test
    void quantiteNulleOuNegative_estRefusee() {
        assertThrows(IllegalArgumentException.class, () -> LivraisonService.validerSaisie(1L, 2L, null, JOUR));
        assertThrows(IllegalArgumentException.class, () -> LivraisonService.validerSaisie(1L, 2L, d("0"), JOUR));
        assertThrows(IllegalArgumentException.class, () -> LivraisonService.validerSaisie(1L, 2L, d("-5"), JOUR));
    }

    @Test
    void quantiteAvecTropDeDecimales_estRefusee() {
        assertThrows(IllegalArgumentException.class, () -> LivraisonService.validerSaisie(1L, 2L, d("1.0001"), JOUR));
        assertDoesNotThrow(() -> LivraisonService.validerSaisie(1L, 2L, d("1.500"), JOUR));   // 3 décimales : accepté
    }

    @Test
    void dateAbsente_estRefusee() {
        assertThrows(IllegalArgumentException.class, () -> LivraisonService.validerSaisie(1L, 2L, d("1"), null));
    }

    @Test
    void quantiteSuperieureAuDisponible_estRefusee() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> LivraisonService.verifierDisponible(d("201"), d("200")));
        assertTrue(e.getMessage().contains("200"));
    }

    @Test
    void quantiteEgaleAuDisponible_estAcceptee() {
        assertDoesNotThrow(() -> LivraisonService.verifierDisponible(d("200"), d("200.000")));
    }

    @Test
    void livraisonPartielle_neSoldePasLeLot() {
        assertFalse(LivraisonService.toutEstLivre(d("0"), d("200"), d("500")));
    }

    @Test
    void derniereLivraison_soldeLeLot() {
        assertTrue(LivraisonService.toutEstLivre(d("200"), d("300"), d("500")));
    }
}