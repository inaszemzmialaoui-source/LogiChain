package com.logichain.servlet;

import com.logichain.entity.Acteur;
import com.logichain.securite.PolitiqueAcces;
import com.logichain.service.PasswordUtil;
import com.logichain.service.PorteeService;
import com.logichain.testutil.ActeurRepositoryMemoire;
import com.logichain.testutil.ChaineSecurite;
import com.logichain.testutil.Echange;
import com.logichain.testutil.FausseSession;
import com.logichain.testutil.Navigateur;
import com.logichain.testutil.PorteeRepositoryMemoire;
import jakarta.servlet.DispatcherType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Scénarios de bout en bout sur l'application intégrée : la connexion est celle de la partie A (LoginServlet, LogoutServlet,
 * AuthentificationFilter), les autorisations sont celles de la partie C (AuthFilter, RoleFilter, PorteeFilter, ActeurServlet).
 * Seuls le conteneur de servlets et la base de données sont simulés.
 */
class ScenariosSecuriteTest {

    private ActeurRepositoryMemoire repo;
    private PorteeRepositoryMemoire lots;
    private PorteeService portee;
    private ChaineSecurite chaine;
    private Acteur transporteur1;
    private Acteur transporteur2;

    @BeforeEach
    void init() {
        repo = new ActeurRepositoryMemoire();
        repo.ajouter("Admin", "admin@demo.ma", "ADMIN");
        repo.ajouter("Client", "client@demo.ma", "CLIENT");
        repo.ajouter("Entrepot", "entrepot@demo.ma", "ENTREPOT");
        transporteur1 = repo.ajouter("Trans 1", "transport@demo.ma", "TRANSPORTEUR");
        transporteur2 = repo.ajouter("Trans 2", "transport2@demo.ma", "TRANSPORTEUR");
        lots = new PorteeRepositoryMemoire().lot(1, "FABRIQUE").lot(2, "EN_TRANSIT").lot(3, "EN_TRANSIT").lot(4, "EN_STOCK");
        lots.evenement(transporteur1.getId(), 2).evenement(transporteur2.getId(), 3);
        portee = new PorteeService(lots, PolitiqueAcces.parDefaut());
        chaine = new ChaineSecurite(repo, portee);
    }

    private Navigateur seConnecter(String email) throws Exception { return seConnecter(chaine, email, "demo"); }

    private static Navigateur seConnecter(ChaineSecurite c, String email, String motDePasse) throws Exception {
        Navigateur nav = new Navigateur();
        Echange e = nav.post("/login").param("email", email).param("motDePasse", motDePasse);
        c.executer(e);
        assertEquals("/lots", e.redirectionRelative(), "connexion de " + email + " par LoginServlet (partie A)");
        return nav;
    }

    @Test
    void scenario1_utilisateurNonConnecteNePeutPasAccederAuxPagesProtegees() throws Exception {
        for (String chemin : List.of("/lots", "/lots/historique", "/admin/acteurs", "/admin/acteurs.jsp",
                "/transport/etape", "/client/mes-livraisons", "/accueil", "/produits", "/rappel/declarer", "/lots/composition")) {
            Echange e = chaine.executer(new Navigateur().get(chemin));
            assertFalse(e.servletAtteinte, chemin);
            assertTrue(e.redirection.endsWith("/login"), chemin + " -> " + e.redirection);
        }
        assertTrue(chaine.executer(new Navigateur().get("/login")).servletAtteinte, "la page de connexion de A reste publique");
        assertTrue(chaine.executer(new Navigateur().get("/css/style.css")).servletAtteinte);
    }

    @Test
    void scenario2_utilisateurConnecteNePeutPasUtiliserUneFonctionReserveeAUnAutreRole() throws Exception {
        Navigateur client = seConnecter("client@demo.ma");
        assertEquals(403, chaine.executer(client.get("/admin/acteurs")).erreur);
        assertEquals(403, chaine.executer(client.post("/admin/acteurs").param("action", "supprimer")).erreur);
        assertEquals(403, chaine.executer(client.post("/transport/etape").param("lotId", "1")).erreur);
        assertEquals(403, chaine.executer(client.get("/entrepot/livraison")).erreur);
        assertTrue(chaine.executer(client.get("/client/mes-livraisons")).servletAtteinte, "route de la partie B ouverte au client");
        Navigateur transporteur = seConnecter("transport@demo.ma");
        assertEquals(403, chaine.executer(transporteur.get("/admin/acteurs")).erreur);
        assertEquals(403, chaine.executer(transporteur.get("/client/mes-livraisons")).erreur);
        assertEquals(403, chaine.executer(transporteur.get("/produits")).erreur);
        assertTrue(chaine.executer(transporteur.post("/transport/etape").param("lotId", "2")).servletAtteinte);
        Navigateur entrepot = seConnecter("entrepot@demo.ma");
        assertTrue(chaine.executer(entrepot.get("/entrepot/livraison")).servletAtteinte, "route de la partie B ouverte à l'entrepôt");
        assertTrue(chaine.executer(entrepot.post("/entrepot/livraison/valider").param("lotId", "4")).servletAtteinte, "route de A déplacée");
    }

    @Test
    void scenario3_unTransporteurNeVoitQueLesLotsDeSaPortee() throws Exception {
        Navigateur t1 = seConnecter("transport@demo.ma");
        Echange liste = chaine.executer(t1.get("/lots/liste.jsp").dispatcher(DispatcherType.FORWARD)
                .attr("lots", List.of(lot(1), lot(2), lot(3), lot(4))).attr("totalLots", 4L));
        assertEquals(List.of(1L, 2L), idsDe(liste), "lot à prendre en charge (1) + son lot (2) ; pas le lot 3 d'un autre transporteur ni le lot 4 en stock");
        assertEquals(403, chaine.executer(t1.get("/lots/historique").param("lotId", "3")).erreur);
        assertEquals(403, chaine.executer(t1.get("/lots/composition").param("lotId", "3")).erreur, "route de B protégée par la portée");
        assertTrue(chaine.executer(t1.get("/lots/historique").param("lotId", "2")).servletAtteinte);

        Navigateur t2 = seConnecter("transport2@demo.ma");
        Echange liste2 = chaine.executer(t2.get("/lots/liste.jsp").dispatcher(DispatcherType.FORWARD)
                .attr("lots", List.of(lot(1), lot(2), lot(3), lot(4))).attr("totalLots", 4L));
        assertEquals(List.of(1L, 3L), idsDe(liste2));

        Navigateur admin = seConnecter("admin@demo.ma");
        Echange tout = chaine.executer(admin.get("/lots/liste.jsp").dispatcher(DispatcherType.FORWARD)
                .attr("lots", List.of(lot(1), lot(2), lot(3), lot(4))).attr("totalLots", 4L));
        assertEquals(List.of(1L, 2L, 3L, 4L), idsDe(tout));
    }

    @Test
    void scenario4_unAdministrateurGereLesActeursEtLesRoles() throws Exception {
        Navigateur admin = seConnecter("admin@demo.ma");
        assertTrue(chaine.executer(admin.get("/admin/acteurs")).servletAtteinte);
        String jeton = (String) admin.derniereSession().getAttribute("csrfToken");
        assertNotNull(jeton, "le jeton CSRF est créé à la première requête protégée");
        Echange creation = chaine.executer(admin.post("/admin/acteurs").param("_csrf", jeton).param("action", "creer")
                .param("nom", "Nouveau").param("email", "nouveau@demo.ma").param("motDePasse", "Motdepasse1")
                .param("roles", "ENTREPOT"));
        assertEquals("/admin/acteurs", creation.redirectionRelative());
        Acteur cree = repo.parEmail("nouveau@demo.ma").orElseThrow();
        assertTrue(cree.possedeRole("ENTREPOT"));
        assertTrue(PasswordUtil.verify("Motdepasse1".toCharArray(), cree.getMotDePasse()), "haché au format de PasswordUtil (partie A)");
        chaine.executer(admin.post("/admin/acteurs").param("_csrf", jeton).param("action", "roles")
                .param("id", String.valueOf(cree.getId())).param("roles", "FOURNISSEUR").param("roles", "CLIENT"));
        assertTrue(cree.possedeRole("FOURNISSEUR") && cree.possedeRole("CLIENT") && !cree.possedeRole("ENTREPOT"));
        // le nouvel acteur se connecte par la connexion de A avec le mot de passe défini par C, puis perd l'accès une fois désactivé
        Navigateur nouveau = seConnecter(chaine, "nouveau@demo.ma", "Motdepasse1");
        assertTrue(chaine.executer(nouveau.get("/lots")).servletAtteinte);
        chaine.executer(admin.post("/admin/acteurs").param("_csrf", jeton).param("action", "desactiver")
                .param("id", String.valueOf(cree.getId())));
        assertFalse(chaine.executer(nouveau.get("/lots")).servletAtteinte, "compte désactivé : accès immédiatement coupé");
    }

    @Test
    void scenario5_apresDeconnexionLaSessionNeDonnePlusAcces() throws Exception {
        Navigateur nav = seConnecter("admin@demo.ma");
        assertTrue(chaine.executer(nav.get("/admin/acteurs")).servletAtteinte);
        FausseSession ancienne = nav.derniereSession();
        Echange sortie = chaine.executer(nav.get("/logout"));
        assertEquals("/login", sortie.redirectionRelative().replaceAll("\\?.*", ""), "LogoutServlet (partie A)");
        assertTrue(ancienne.estInvalidee());
        Echange apres = chaine.executer(nav.get("/admin/acteurs"));
        assertFalse(apres.servletAtteinte);
        assertTrue(apres.redirection.endsWith("/login"));
        Echange rejeu = chaine.executer(new Navigateur().avecCookieDe(ancienne).get("/lots"));
        assertFalse(rejeu.servletAtteinte);
        assertTrue(rejeu.redirection.endsWith("/login"));
    }

    @Test
    void connexionEchoueeNeDonneAucunAcces() throws Exception {
        Navigateur nav = new Navigateur();
        Echange e = chaine.executer(nav.post("/login").param("email", "admin@demo.ma").param("motDePasse", "mauvais"));
        assertEquals("/auth/login.jsp", e.forward);
        assertEquals("Email ou mot de passe incorrect.", e.attributs.get("erreur"));
        assertFalse(chaine.executer(nav.get("/lots")).servletAtteinte);
    }

    @Test
    void lOrdreDesFiltresDAuthentificationEstSansEffet() throws Exception {
        ChaineSecurite inverse = new ChaineSecurite(repo, portee, false);
        assertFalse(inverse.executer(new Navigateur().get("/lots")).servletAtteinte);
        Navigateur client = seConnecter(inverse, "client@demo.ma", "demo");
        assertEquals(403, inverse.executer(client.get("/admin/acteurs")).erreur);
        assertEquals(403, inverse.executer(client.get("/entrepot/livraison")).erreur);
        assertTrue(inverse.executer(client.get("/client/mes-livraisons")).servletAtteinte);
        inverse.executer(client.get("/logout"));
        assertFalse(inverse.executer(client.get("/lots")).servletAtteinte);
    }

    @Test
    void laSessionCreeeParLaConnexionDeAEstLaSessionLueParLaPartieCEtLaPartieB() throws Exception {
        Navigateur nav = seConnecter("entrepot@demo.ma");
        FausseSession s = nav.derniereSession();
        assertNotNull(s.getAttribute("acteurConnecte"));
        assertNotNull(s.getAttribute("acteurId"));
        assertNotNull(s.getAttribute("acteurNom"));
        assertNotNull(s.getAttribute("roles"));
        Echange accueil = chaine.executer(nav.get("/accueil"));
        assertEquals("/WEB-INF/partiec/accueil.jsp", accueil.forward);
        assertEquals("Entrepôt", accueil.attributs.get("roleLibelle"));
        assertEquals(Set.of("ENTREPOT"), accueil.attributs.get("ctxRoles"));
    }

    // --- outils ---
    public static class LotFactice { private final Long id; public LotFactice(long id) { this.id = id; } public Long getId() { return id; } }
    private static Object lot(long id) { return new LotFactice(id); }
    private static List<Long> idsDe(Echange e) {
        return ((List<?>) e.attributs.get("lots")).stream().map(o -> ((LotFactice) o).getId()).toList();
    }
}
