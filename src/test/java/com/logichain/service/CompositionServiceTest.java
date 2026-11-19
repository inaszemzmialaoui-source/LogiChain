package com.logichain.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CompositionServiceTest {

    private static BigDecimal d(String valeur) { return new BigDecimal(valeur); }

    @Test
    void saisieValide_neLevePasDErreur() {
        assertDoesNotThrow(() -> GenealogieService.validerSaisie(1L, 2L, d("120.5")));
    }

    @Test
    void lotAComposerAbsent_estRefuse() {
        assertThrows(IllegalArgumentException.class, () -> GenealogieService.validerSaisie(null, 2L, d("1")));
    }

    @Test
    void lotComposantAbsent_estRefuse() {
        assertThrows(IllegalArgumentException.class, () -> GenealogieService.validerSaisie(1L, null, d("1")));
    }

    @Test
    void unLotNePeutPasEtreSonPropreComposant() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> GenealogieService.validerSaisie(5L, 5L, d("1")));
        assertTrue(e.getMessage().contains("propre composant"));
    }

    @Test
    void quantiteNulleOuNegative_estRefusee() {
        assertThrows(IllegalArgumentException.class, () -> GenealogieService.validerSaisie(1L, 2L, null));
        assertThrows(IllegalArgumentException.class, () -> GenealogieService.validerSaisie(1L, 2L, d("0")));
        assertThrows(IllegalArgumentException.class, () -> GenealogieService.validerSaisie(1L, 2L, d("-3")));
    }

    @Test
    void quantiteAvecTropDeDecimales_estRefusee() {
        assertThrows(IllegalArgumentException.class, () -> GenealogieService.validerSaisie(1L, 2L, d("1.0001")));
        assertDoesNotThrow(() -> GenealogieService.validerSaisie(1L, 2L, d("1.500")));
    }

    @Test
    void quantiteTropGrande_estRefusee() {
        assertThrows(IllegalArgumentException.class, () -> GenealogieService.validerSaisie(1L, 2L, d("123456789012")));
    }
}