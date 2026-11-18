package com.logichain.service;

import com.logichain.enumeration.AccesRefuseException;
import com.logichain.enumeration.TransitionInterditeException;
import com.logichain.entity.EtatLot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransitionServiceTest {

    private final TransitionService service = new TransitionService();

    @Test
    void transitionValide() {
        assertDoesNotThrow(() -> service.verifier(EtatLot.FABRIQUE, EtatLot.EN_TRANSIT, "TRANSPORTEUR"));
    }

    @Test
    void sautDEtapeRefuse() {
        assertThrows(TransitionInterditeException.class,
            () -> service.verifier(EtatLot.FABRIQUE, EtatLot.LIVRE, "ENTREPOT"));
    }

    @Test
    void mauvaisRoleRefuse() {
        assertThrows(AccesRefuseException.class,
            () -> service.verifier(EtatLot.FABRIQUE, EtatLot.EN_TRANSIT, "FOURNISSEUR"));
    }
}
