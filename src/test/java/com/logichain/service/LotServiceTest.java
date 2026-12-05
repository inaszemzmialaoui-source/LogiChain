
package com.logichain.service;

import com.logichain.entity.*;
import com.logichain.enumeration.AccesRefuseException;
import com.logichain.enumeration.TransitionInterditeException;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LotServiceTest {

    private EntityManager em;
    private LotService lotService;
    private Lot lot;
    private Acteur acteur;

    @BeforeEach
    void setUp() throws Exception {

        em = mock(EntityManager.class);

        lotService = new LotService();

        // Injection de l'EntityManager simulé
        var champEm = LotService.class.getDeclaredField("em");
        champEm.setAccessible(true);
        champEm.set(lotService, em);

        // Injection du vrai TransitionService
        var champTransition =
                LotService.class.getDeclaredField("transitionService");
        champTransition.setAccessible(true);
        champTransition.set(lotService, new TransitionService());

        Produit produit = new Produit(
                "MED-001",
                "Produit médical",
                "Produit de test"
        );

        lot = new Lot(
                "LOT-001",
                produit,
                100,
                LocalDate.now()
        );

        acteur = new Acteur(
                "Utilisateur Test",
                "test@logichain.com",
                "motdepasse",
                "Organisation Test"
        );

        when(em.find(Lot.class, 1L)).thenReturn(lot);
        when(em.find(Acteur.class, 10L)).thenReturn(acteur);
    }

    @Test
    void transitionValide() {

        assertDoesNotThrow(() ->
                lotService.transitionner(
                        1L,
                        EtatLot.EN_TRANSIT,
                        10L,
                        "TRANSPORTEUR"
                )
        );

        assertEquals(EtatLot.EN_TRANSIT, lot.getEtatCourant());

        verify(em).persist(any(EvenementTrace.class));
        verify(em).flush();
    }

    @Test
    void transitionInterdite() {

        assertThrows(
                TransitionInterditeException.class,
                () -> lotService.transitionner(
                        1L,
                        EtatLot.LIVRE,
                        10L,
                        "ENTREPOT"
                )
        );

        assertEquals(EtatLot.FABRIQUE, lot.getEtatCourant());

        verify(em, never()).persist(any(EvenementTrace.class));
    }

    @Test
    void mauvaisRoleRefuse() {

        assertThrows(
                AccesRefuseException.class,
                () -> lotService.transitionner(
                        1L,
                        EtatLot.EN_TRANSIT,
                        10L,
                        "FOURNISSEUR"
                )
        );

        assertEquals(EtatLot.FABRIQUE, lot.getEtatCourant());

        verify(em, never()).persist(any(EvenementTrace.class));
    }

    @Test
    void doubleSoumissionRefusee() {

        // Première transition : acceptée
        lotService.transitionner(
                1L,
                EtatLot.EN_TRANSIT,
                10L,
                "TRANSPORTEUR"
        );

        // Deuxième transition identique : refusée
        assertThrows(
                TransitionInterditeException.class,
                () -> lotService.transitionner(
                        1L,
                        EtatLot.EN_TRANSIT,
                        10L,
                        "TRANSPORTEUR"
                )
        );

        assertEquals(EtatLot.EN_TRANSIT, lot.getEtatCourant());

        // Un seul événement doit être enregistré
        verify(em, times(1)).persist(any(EvenementTrace.class));
    }
}