package com.logichain.service;

import com.logichain.entity.Acteur;
import com.logichain.securite.PolitiqueAcces;
import com.logichain.securite.Portee;
import com.logichain.testutil.Donnees;
import com.logichain.testutil.PorteeRepositoryMemoire;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PorteeServiceTest {

    private PorteeRepositoryMemoire repo;
    private PorteeService service;
    private final Acteur t1 = Donnees.acteur(10, "T1", "t1@demo.ma", "TRANSPORTEUR");
    private final Acteur t2 = Donnees.acteur(11, "T2", "t2@demo.ma", "TRANSPORTEUR");

    @BeforeEach
    void init() {
        repo = new PorteeRepositoryMemoire()
                .lot(1, "FABRIQUE").lot(2, "EN_TRANSIT").lot(3, "EN_TRANSIT").lot(4, "LIVRE");
        repo.evenement(10, 2).evenement(11, 3).evenement(11, 4);
        repo.livraison(20, 4);
        service = new PorteeService(repo, PolitiqueAcces.parDefaut());
        System.clearProperty(PorteeService.PROP_LOTS_A_PRENDRE);
    }

    @AfterEach
    void nettoyer() { System.clearProperty(PorteeService.PROP_LOTS_A_PRENDRE); }

    @Test
    void transporteurNeVoitQueSesLotsPlusLesLotsAPrendreEnCharge() {
        assertEquals(Set.of(1L, 2L), service.porteeLots(t1).getIds());
        assertEquals(Set.of(1L, 3L, 4L), service.porteeLots(t2).getIds());
        assertFalse(service.peutVoirLot(t1, 3L), "le lot 3 appartient à l'autre transporteur");
        assertTrue(service.peutVoirLot(t1, 2L));
    }

    @Test
    void modeStrictSansLesLotsAPrendreEnCharge() {
        System.setProperty(PorteeService.PROP_LOTS_A_PRENDRE, "false");
        assertEquals(Set.of(2L), service.porteeLots(t1).getIds());
    }

    @Test
    void roleSansDonneesNeVoitRien() {
        Acteur nouveau = Donnees.acteur(12, "T3", "t3@demo.ma", "TRANSPORTEUR");
        repo.etatDesLots.clear();
        assertTrue(service.porteeLots(nouveau).getIds().isEmpty());
    }

    @Test
    void adminGestionnaireEntrepotFournisseurVoientTout() {
        for (String r : List.of("ADMIN", "GESTIONNAIRE", "ENTREPOT", "FOURNISSEUR")) {
            assertTrue(service.porteeLots(Donnees.acteur(30, "X", "x@demo.ma", r)).isTous(), r);
        }
    }

    @Test
    void clientNeVoitQueSesLivraisons() {
        Acteur client = Donnees.acteur(20, "Pharmacie", "client@demo.ma", "CLIENT");
        Acteur autreClient = Donnees.acteur(21, "Autre", "autre@demo.ma", "CLIENT");
        assertEquals(Set.of(4L), service.porteeLots(client).getIds());
        assertTrue(service.porteeLots(autreClient).getIds().isEmpty());
    }

    @Test
    void rolesCumulesUnionDesPortees() {
        Acteur mixte = Donnees.acteur(20, "Mixte", "m@demo.ma", "CLIENT", "TRANSPORTEUR");
        repo.evenement(20, 2);
        assertEquals(Set.of(1L, 2L, 4L), service.porteeLots(mixte).getIds());
    }

    @Test
    void roleCumuleAvecUnRoleVoyantToutVoitTout() {
        assertTrue(service.porteeLots(Donnees.acteur(10, "T", "t@x.ma", "TRANSPORTEUR", "GESTIONNAIRE")).isTous());
    }

    @Test
    void acteurSansRoleOuNulNeVoitRien() {
        assertTrue(service.porteeLots(Donnees.acteur(40, "Sans", "s@x.ma")).getIds().isEmpty());
        assertTrue(service.porteeLots((Acteur) null).getIds().isEmpty());
    }

    @Test
    void erreurDeLectureEchoueFerme() {
        repo.echecLecture = true;
        Portee p = service.porteeLots(t1);
        assertFalse(p.isTous());
        assertTrue(p.getIds().isEmpty(), "en cas d'erreur de base, on ne montre rien (jamais tout)");
    }

    @Test
    void statistiquesParEtatPourUnePorteeRestreinte() {
        var stats = service.compterParEtat(service.porteeLots(t1));
        assertEquals(1L, stats.get("FABRIQUE"));
        assertEquals(1L, stats.get("EN_TRANSIT"));
        assertNull(stats.get("LIVRE"));
    }

    @Test
    void porteeFiltrerEtContient() {
        Portee p = Portee.limitee(Set.of(1L, 2L));
        assertEquals(List.of(2L), p.filtrer(List.of(2L, 3L), x -> x));
        assertFalse(p.contient(null));
        assertTrue(Portee.toutes().contient(999L));
    }

    @Test
    void autorisationParChemin() {
        assertTrue(service.peutAcceder(Set.of("ADMIN"), "/admin/acteurs"));
        assertFalse(service.peutAcceder(Set.of("TRANSPORTEUR"), "/admin/acteurs"));
        assertTrue(service.estPublic("/index.jsp"));
    }
}
