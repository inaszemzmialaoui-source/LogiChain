package com.logichain.service;

import com.logichain.common.AccesInterditException;
import com.logichain.common.RessourceIntrouvableException;
import com.logichain.common.ValidationException;
import com.logichain.entity.Acteur;
import com.logichain.testutil.ActeurRepositoryMemoire;
import com.logichain.testutil.Navigateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ActeurServiceTest {

    private ActeurRepositoryMemoire repo;
    private Acteur admin;
    private Acteur transporteur;
    private ActeurService enAdmin;

    private ActeurService service(Acteur connecte) {
        Navigateur nav = new Navigateur();
        if (connecte != null) nav.connecte(connecte);
        return new ActeurService(repo, new ContexteUtilisateur(nav.get("/admin/acteurs").req));
    }

    @BeforeEach
    void init() {
        repo = new ActeurRepositoryMemoire();
        admin = repo.ajouter("Admin", "admin@demo.ma", "ADMIN");
        transporteur = repo.ajouter("Trans", "transport@demo.ma", "TRANSPORTEUR");
        enAdmin = service(admin);
    }

    // ---------- gestion des acteurs (scénario 8) ----------

    @Test
    void creationAvecMotDePasseHache() {
        Acteur a = enAdmin.creer("  Nouveau ", " Nouveau@Demo.ma ", "Motdepasse1", "Org", Set.of("client"));
        assertEquals("Nouveau", a.getNom());
        assertEquals("nouveau@demo.ma", a.getEmail());
        assertTrue(a.possedeRole("CLIENT"));
        assertNotEquals("Motdepasse1", a.getMotDePasse());
        assertTrue(PasswordUtil.verify("Motdepasse1".toCharArray(), a.getMotDePasse()));
    }

    @Test
    void creationRefuseDonneesInvalides() {
        assertThrows(ValidationException.class, () -> enAdmin.creer("", "a@b.ma", "Motdepasse1", null, Set.of("CLIENT")));
        assertThrows(ValidationException.class, () -> enAdmin.creer("N", "pas-un-email", "Motdepasse1", null, Set.of("CLIENT")));
        assertThrows(ValidationException.class, () -> enAdmin.creer("N", "a@b.ma", "faible", null, Set.of("CLIENT")));
        assertThrows(ValidationException.class, () -> enAdmin.creer("N", "a@b.ma", "Motdepasse1", null, Set.of()));
        assertThrows(ValidationException.class, () -> enAdmin.creer("N", "a@b.ma", "Motdepasse1", null, Set.of("SUPERMAN")));
        assertThrows(ValidationException.class, () -> enAdmin.creer("N", "ADMIN@demo.ma", "Motdepasse1", null, Set.of("CLIENT")));
        assertEquals(2, repo.acteurs.size(), "aucune création partielle");
    }

    @Test
    void modificationEtConflitDEmail() {
        enAdmin.modifier(transporteur.getId(), "Trans 2", "t2@demo.ma", "Nouvelle Org");
        assertEquals("t2@demo.ma", repo.parId(transporteur.getId()).get().getEmail());
        assertThrows(ValidationException.class, () -> enAdmin.modifier(transporteur.getId(), "T", "admin@demo.ma", null));
        enAdmin.modifier(transporteur.getId(), "T", "t2@demo.ma", null);   // garder son propre email est permis
        assertThrows(RessourceIntrouvableException.class, () -> enAdmin.modifier(999L, "T", "x@y.ma", null));
    }

    @Test
    void changementDeRoles() {
        enAdmin.definirRoles(transporteur.getId(), Set.of("ENTREPOT", "CLIENT"));
        Acteur a = repo.parId(transporteur.getId()).get();
        assertTrue(a.possedeRole("ENTREPOT") && a.possedeRole("CLIENT"));
        assertFalse(a.possedeRole("TRANSPORTEUR"));
    }

    @Test
    void reinitialisationDuMotDePasse() {
        enAdmin.reinitialiserMotDePasse(transporteur.getId(), "Nouveau1234");
        String hache = repo.parId(transporteur.getId()).get().getMotDePasse();
        assertTrue(PasswordUtil.verify("Nouveau1234".toCharArray(), hache));
        assertFalse(PasswordUtil.verify("demo".toCharArray(), hache));
        assertThrows(ValidationException.class, () -> enAdmin.reinitialiserMotDePasse(transporteur.getId(), "court"));
    }

    @Test
    void activationEtDesactivation() {
        enAdmin.definirActif(transporteur.getId(), false);
        assertFalse(enAdmin.estActif(transporteur.getId()));
        enAdmin.definirActif(transporteur.getId(), true);
        assertTrue(enAdmin.estActif(transporteur.getId()));
    }

    @Test
    void suppressionSimple() {
        enAdmin.supprimer(transporteur.getId());
        assertTrue(repo.parId(transporteur.getId()).isEmpty());
    }

    @Test
    void suppressionRefuseeSiActeurDansLHistoriqueImmuable() {
        repo.avecEvenements.add(transporteur.getId());
        assertThrows(ValidationException.class, () -> enAdmin.supprimer(transporteur.getId()));
        assertTrue(repo.parId(transporteur.getId()).isPresent());
    }

    // ---------- garde-fous ----------

    @Test
    void unAdminNePeutNiSeDesactiverNiSeSupprimerNiSeRetirerLeRole() {
        Acteur autreAdmin = repo.ajouter("Admin2", "admin2@demo.ma", "ADMIN");
        assertThrows(ValidationException.class, () -> enAdmin.definirActif(admin.getId(), false));
        assertThrows(ValidationException.class, () -> enAdmin.supprimer(admin.getId()));
        assertThrows(ValidationException.class, () -> enAdmin.definirRoles(admin.getId(), Set.of("CLIENT")));
        assertTrue(autreAdmin.possedeRole("ADMIN"));
    }

    @Test
    void ledernierAdministrateurActifEstProtege() {
        Acteur admin2 = repo.ajouter("Admin2", "admin2@demo.ma", "ADMIN");
        ActeurService enAdmin2 = service(admin2);
        enAdmin2.definirActif(admin.getId(), false);                 // il reste admin2
        ActeurService s = service(admin);                              // admin (désactivé) agit encore via sa session
        assertThrows(ValidationException.class, () -> s.definirActif(admin2.getId(), false));
        assertThrows(ValidationException.class, () -> s.supprimer(admin2.getId()));
        assertThrows(ValidationException.class, () -> s.definirRoles(admin2.getId(), Set.of("CLIENT")));
    }

    // ---------- contrôle d'accès du service ----------

    @Test
    void lesOperationsDAdministrationExigentLeRoleAdmin() {
        for (ActeurService s : new ActeurService[]{service(transporteur), service(null)}) {
            assertThrows(AccesInterditException.class, s::lister);
            assertThrows(AccesInterditException.class, () -> s.creer("N", "n@x.ma", "Motdepasse1", null, Set.of("CLIENT")));
            assertThrows(AccesInterditException.class, () -> s.definirRoles(admin.getId(), Set.of("CLIENT")));
            assertThrows(AccesInterditException.class, () -> s.definirActif(admin.getId(), false));
            assertThrows(AccesInterditException.class, () -> s.supprimer(admin.getId()));
            assertThrows(AccesInterditException.class, () -> s.reinitialiserMotDePasse(admin.getId(), "Motdepasse1"));
        }
        assertTrue(repo.parId(admin.getId()).get().possedeRole("ADMIN"), "rien n'a été modifié");
    }

    @Test
    void estActifNExigePasDeRole() {
        assertTrue(service(null).estActif(admin.getId()));
        assertFalse(service(null).estActif(12345L));
    }
}
