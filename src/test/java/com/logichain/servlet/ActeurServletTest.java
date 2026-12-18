package com.logichain.servlet;

import com.logichain.dto.ActeurVue;
import com.logichain.entity.Acteur;
import com.logichain.service.ActeurService;
import com.logichain.service.ContexteUtilisateur;
import com.logichain.testutil.ActeurRepositoryMemoire;
import com.logichain.testutil.Echange;
import com.logichain.testutil.FausseSession;
import com.logichain.testutil.Navigateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ActeurServletTest {

    private ActeurRepositoryMemoire repo;
    private Acteur admin;
    private Acteur client;

    @BeforeEach
    void init() {
        repo = new ActeurRepositoryMemoire();
        admin = repo.ajouter("Admin", "admin@demo.ma", "ADMIN");
        client = repo.ajouter("Pharmacie", "client@demo.ma", "CLIENT");
    }

    private Echange appeler(Navigateur nav, Echange e) throws Exception {
        ActeurService service = new ActeurService(repo, new ContexteUtilisateur(e.req));
        new ActeurServlet(service).service(e.req, e.resp);
        return e;
    }

    private Echange post(Navigateur nav, String action, String... params) throws Exception {
        Echange e = nav.post("/admin/acteurs").param("action", action);
        String jeton = (String) nav.derniereSession().getAttribute("csrfToken");
        e.param("_csrf", jeton);
        for (int i = 0; i + 1 < params.length; i += 2) e.param(params[i], params[i + 1]);
        return appeler(nav, e);
    }

    @Test
    void listeDesActeursPourUnAdmin() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        repo.definirActif(client.getId(), false);
        Echange e = appeler(nav, nav.get("/admin/acteurs"));
        assertEquals("/admin/acteurs.jsp", e.forward);
        @SuppressWarnings("unchecked")
        List<ActeurVue> vues = (List<ActeurVue>) e.attributs.get("acteurs");
        assertEquals(2, vues.size());
        assertTrue(vues.stream().filter(v -> v.getEmail().equals("admin@demo.ma")).findFirst().get().isActif());
        assertFalse(vues.stream().filter(v -> v.getEmail().equals("client@demo.ma")).findFirst().get().isActif());
        assertEquals(6, ((List<?>) e.attributs.get("rolesDisponibles")).size());
        assertNull(e.attributs.get("edition"));
    }

    @Test
    void ouvertureDuFormulaireDEdition() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        Echange e = appeler(nav, nav.get("/admin/acteurs").param("id", String.valueOf(client.getId())));
        ActeurVue edition = (ActeurVue) e.attributs.get("edition");
        assertEquals("Pharmacie", edition.getNom());
        assertTrue(edition.possede("CLIENT"));
        assertNull(appeler(nav, nav.get("/admin/acteurs").param("id", "abc")).attributs.get("edition"));
    }

    @Test
    void lesVuesNeContiennentJamaisLeHacheDuMotDePasse() {
        for (java.lang.reflect.Method m : ActeurVue.class.getMethods()) {
            assertFalse(m.getName().toLowerCase().contains("motdepasse"), m.getName());
        }
    }

    @Test
    void nonAdminRecoit403EnGetEtEnPost() throws Exception {
        Navigateur nav = new Navigateur().connecte(client);
        assertEquals(403, appeler(nav, nav.get("/admin/acteurs")).erreur);
        assertEquals(403, post(nav, "supprimer", "id", String.valueOf(admin.getId())).erreur);
        assertTrue(repo.parId(admin.getId()).isPresent());
    }

    @Test
    void postSansJetonCsrfOuAvecMauvaisJetonRefuse() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        Echange sans = appeler(nav, nav.post("/admin/acteurs").param("action", "supprimer").param("id", String.valueOf(client.getId())));
        assertEquals(403, sans.erreur);
        Echange faux = appeler(nav, nav.post("/admin/acteurs").param("action", "supprimer")
                .param("id", String.valueOf(client.getId())).param("_csrf", "jeton-forge"));
        assertEquals(403, faux.erreur);
        assertTrue(repo.parId(client.getId()).isPresent(), "aucune suppression sans jeton valide");
    }

    @Test
    void creationPuisRedirectionPostRedirectGet() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        Echange e = post(nav, "creer", "nom", "Nouveau", "email", "nouveau@demo.ma", "motDePasse", "Motdepasse1",
                "organisation", "Org", "roles", "TRANSPORTEUR");
        assertEquals("/admin/acteurs", e.redirectionRelative());
        assertEquals("Acteur créé.", nav.derniereSession().getAttribute("flashMessage"));
        assertTrue(repo.parEmail("nouveau@demo.ma").get().possedeRole("TRANSPORTEUR"));
        Echange suite = appeler(nav, nav.get("/admin/acteurs"));
        assertEquals("Acteur créé.", suite.attributs.get("flashMessage"));
        assertNull(nav.derniereSession().getAttribute("flashMessage"), "le message n'est affiché qu'une fois");
    }

    @Test
    void erreurDeValidationAfficheUnMessageSansPlanterNiCreer() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        Echange e = post(nav, "creer", "nom", "X", "email", "admin@demo.ma", "motDePasse", "Motdepasse1", "roles", "CLIENT");
        assertEquals("/admin/acteurs", e.redirectionRelative());
        assertEquals("Un acteur avec cet email existe déjà.", nav.derniereSession().getAttribute("flashErreur"));
        assertEquals(2, repo.acteurs.size());
    }

    @Test
    void rolesMotDePasseActivationSuppression() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        String id = String.valueOf(client.getId());
        post(nav, "roles", "id", id, "roles", "ENTREPOT", "roles", "CLIENT");
        assertTrue(repo.parId(client.getId()).get().possedeRole("ENTREPOT"));
        post(nav, "motdepasse", "id", id, "motDePasse", "Nouveau12345");
        post(nav, "desactiver", "id", id);
        assertFalse(repo.estActif(client.getId()));
        post(nav, "activer", "id", id);
        assertTrue(repo.estActif(client.getId()));
        post(nav, "modifier", "id", id, "nom", "Renommé", "email", "client@demo.ma", "organisation", "Org2");
        assertEquals("Renommé", repo.parId(client.getId()).get().getNom());
        post(nav, "supprimer", "id", id);
        assertTrue(repo.parId(client.getId()).isEmpty());
    }

    @Test
    void actionInconnueOuIdInvalide() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        post(nav, "detruire");
        assertEquals("Action inconnue.", nav.derniereSession().getAttribute("flashErreur"));
        post(nav, "supprimer", "id", "abc");
        assertEquals("Identifiant invalide.", nav.derniereSession().getAttribute("flashErreur"));
        post(nav, "supprimer", "id", "999");
        assertTrue(((String) nav.derniereSession().getAttribute("flashErreur")).contains("introuvable"));
        assertEquals(2, repo.acteurs.size());
    }

    @Test
    void adminNePeutPasSupprimerSonPropreCompte() throws Exception {
        Navigateur nav = new Navigateur().connecte(admin);
        post(nav, "supprimer", "id", String.valueOf(admin.getId()));
        assertTrue(repo.parId(admin.getId()).isPresent());
        assertNotNull(nav.derniereSession().getAttribute("flashErreur"));
    }
}
