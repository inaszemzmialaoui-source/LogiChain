package com.logichain.filter;

import com.logichain.entity.Acteur;
import com.logichain.securite.PolitiqueAcces;
import com.logichain.service.PorteeService;
import com.logichain.testutil.Donnees;
import com.logichain.testutil.Echange;
import com.logichain.testutil.Navigateur;
import com.logichain.testutil.PorteeRepositoryMemoire;
import jakarta.servlet.DispatcherType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PorteeFilterTest {

    /** Lot minimal avec getId() / getEtatCourant(), comme l'entité Lot de la partie A. */
    public static class LotFactice {
        private final Long id;
        public LotFactice(long id) { this.id = id; }
        public Long getId() { return id; }
    }

    /** Élément de liste sans getId() : doit être exclu (échec fermé). */
    public static class Inconnu { }

    private PorteeFilter filtre;
    private final Acteur t1 = Donnees.acteur(10, "T1", "t1@demo.ma", "TRANSPORTEUR");
    private final Acteur admin = Donnees.acteur(1, "Admin", "admin@demo.ma", "ADMIN");

    @BeforeEach
    void init() {
        PorteeRepositoryMemoire repo = new PorteeRepositoryMemoire()
                .lot(1, "FABRIQUE").lot(2, "EN_TRANSIT").lot(3, "EN_TRANSIT").lot(4, "LIVRE");
        repo.evenement(10, 2).evenement(11, 3);
        filtre = new PorteeFilter(new PorteeService(repo, PolitiqueAcces.parDefaut()));
        System.clearProperty(PorteeService.PROP_LOTS_A_PRENDRE);
    }

    @AfterEach
    void nettoyer() { System.clearProperty(PorteeService.PROP_LOTS_A_PRENDRE); }

    private Echange liste(Acteur a, String jsp) throws Exception {
        Echange e = new Navigateur().connecte(a).get(jsp).dispatcher(DispatcherType.FORWARD)
                .attr("lots", List.of(new LotFactice(1), new LotFactice(2), new LotFactice(3), new LotFactice(4)))
                .attr("totalLots", 4L).attr("lotsFabriques", 1L).attr("lotsEnTransit", 2L)
                .attr("lotsEnStock", 0L).attr("lotsLivres", 1L);
        filtre.doFilter(e.req, e.resp, e.chaine);
        return e;
    }

    private static List<Long> ids(Echange e) {
        return ((List<?>) e.attributs.get("lots")).stream().map(o -> ((LotFactice) o).getId()).toList();
    }

    @Test
    void transporteurNeVoitQueSesLotsDansLaListe() throws Exception {
        Echange e = liste(t1, "/lots/liste.jsp");
        assertTrue(e.chaineAppelee);
        assertEquals(List.of(1L, 2L), ids(e));
        assertEquals(2L, e.attributs.get("totalLots"), "le compteur reflète la portée, pas la base entière");
        assertEquals(1L, e.attributs.get("lotsFabriques"));
        assertEquals(1L, e.attributs.get("lotsEnTransit"));
        assertEquals(0L, e.attributs.get("lotsLivres"));
    }

    @Test
    void memeRestrictionSurLHistoriqueGeneral() throws Exception {
        assertEquals(List.of(1L, 2L), ids(liste(t1, "/lots/historique-general.jsp")));
    }

    @Test
    void adminVoitTouteLaListeSansModification() throws Exception {
        Echange e = liste(admin, "/lots/liste.jsp");
        assertEquals(4, ((List<?>) e.attributs.get("lots")).size());
        assertEquals(4L, e.attributs.get("totalLots"));
    }

    @Test
    void elementSansIdentifiantExclu() throws Exception {
        Echange e = new Navigateur().connecte(t1).get("/lots/liste.jsp").dispatcher(DispatcherType.FORWARD)
                .attr("lots", List.of(new LotFactice(2), new Inconnu()));
        filtre.doFilter(e.req, e.resp, e.chaine);
        assertEquals(List.of(2L), ids(e));
    }

    @Test
    void accesDirectAUnLotHorsPorteeRefuse() throws Exception {
        for (String chemin : new String[]{"/lots/historique", "/lots/composition", "/transport/etape", "/entrepot/reception"}) {
            Echange e = new Navigateur().connecte(t1).post(chemin).param("lotId", "3");
            filtre.doFilter(e.req, e.resp, e.chaine);
            assertEquals(403, e.erreur, chemin);
            assertTrue(e.bloquee(), chemin);
        }
    }

    @Test
    void composantHorsPorteeRefuse() throws Exception {
        Echange e = new Navigateur().connecte(t1).post("/lots/composition").param("lotId", "2").param("lotComposantId", "3");
        filtre.doFilter(e.req, e.resp, e.chaine);
        assertEquals(403, e.erreur);
    }

    @Test
    void accesDirectAUnLotDeSaPorteeOuSansLotIdOuNonNumeriquePasse() throws Exception {
        for (String lotId : new String[]{"2", "1", null, "abc", ""}) {
            Echange e = new Navigateur().connecte(t1).get("/lots/historique");
            if (lotId != null) e.param("lotId", lotId);
            filtre.doFilter(e.req, e.resp, e.chaine);
            assertTrue(e.chaineAppelee, "lotId=" + lotId);
            assertNull(e.erreur);
        }
    }

    @Test
    void adminPeutOuvrirNImporteQuelLot() throws Exception {
        Echange e = new Navigateur().connecte(admin).get("/lots/historique").param("lotId", "3");
        filtre.doFilter(e.req, e.resp, e.chaine);
        assertTrue(e.chaineAppelee);
    }

    @Test
    void sansSessionEchecFerme() throws Exception {
        Echange e = new Navigateur().get("/lots/historique").param("lotId", "2");
        filtre.doFilter(e.req, e.resp, e.chaine);
        assertTrue(e.bloquee());
        assertTrue(e.redirection.contains("/login"));
    }
}
