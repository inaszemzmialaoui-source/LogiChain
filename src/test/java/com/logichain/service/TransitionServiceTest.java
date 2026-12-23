
package com.logichain.service;

import com.logichain.enumeration.AccesRefuseException;
import com.logichain.enumeration.TransitionInterditeException;
import com.logichain.entity.EtatLot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransitionServiceTest {

    private final TransitionService service = new TransitionService();

    @Test
    void transitionValide() {
        assertDoesNotThrow(() ->
                service.verifier(
                        EtatLot.FABRIQUE,
                        EtatLot.EN_TRANSIT,
                        "TRANSPORTEUR"
                )
        );
    }

    @Test
    void sautDEtapeRefuse() {
        assertThrows(TransitionInterditeException.class, () ->
                service.verifier(
                        EtatLot.FABRIQUE,
                        EtatLot.LIVRE,
                        "ENTREPOT"
                )
        );
    }

    @Test
    void mauvaisRoleRefuse() {
        assertThrows(AccesRefuseException.class, () ->
                service.verifier(
                        EtatLot.FABRIQUE,
                        EtatLot.EN_TRANSIT,
                        "FOURNISSEUR"
                )
        );
    }

    @Test
    void miseEnQuarantaineAutoriseePourEntrepot() {
        assertDoesNotThrow(() ->
                service.verifier(
                        EtatLot.EN_TRANSIT,
                        EtatLot.BLOQUE,
                        "ENTREPOT"
                )
        );
    }

    @Test
    void miseEnQuarantaineRefuseePourAdmin() {
        assertThrows(AccesRefuseException.class, () ->
                service.verifier(
                        EtatLot.EN_TRANSIT,
                        EtatLot.BLOQUE,
                        "ADMIN"
                )
        );
    }

    @Test
    void lotBloqueNePeutPasEtreExpedie() {
        assertThrows(TransitionInterditeException.class, () ->
                service.verifier(
                        EtatLot.BLOQUE,
                        EtatLot.EN_TRANSIT,
                        "TRANSPORTEUR"
                )
        );
    }

    @Test
    void rappelAutoriseDepuisFabrique() {
        assertDoesNotThrow(() ->
                service.verifier(
                        EtatLot.FABRIQUE,
                        EtatLot.RAPPELE,
                        "ADMIN"
                )
        );
    }

    @Test
    void rappelAutoriseDepuisEnTransit() {
        assertDoesNotThrow(() ->
                service.verifier(
                        EtatLot.EN_TRANSIT,
                        EtatLot.RAPPELE,
                        "ADMIN"
                )
        );
    }

    @Test
    void rappelAutoriseDepuisEnStock() {
        assertDoesNotThrow(() ->
                service.verifier(
                        EtatLot.EN_STOCK,
                        EtatLot.RAPPELE,
                        "ADMIN"
                )
        );
    }

    @Test
    void rappelAutoriseDepuisLivre() {
        assertDoesNotThrow(() ->
                service.verifier(
                        EtatLot.LIVRE,
                        EtatLot.RAPPELE,
                        "ADMIN"
                )
        );
    }

    @Test
    void rappelAutoriseDepuisBloque() {
        assertDoesNotThrow(() ->
                service.verifier(
                        EtatLot.BLOQUE,
                        EtatLot.RAPPELE,
                        "ADMIN"
                )
        );
    }

    @Test
    void lotRappeleNePeutPlusChangerDEtat() {
        assertThrows(TransitionInterditeException.class, () ->
                service.verifier(
                        EtatLot.RAPPELE,
                        EtatLot.EN_STOCK,
                        "ENTREPOT"
                )
        );
    }
}
