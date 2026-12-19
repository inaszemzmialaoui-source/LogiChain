package com.logichain.securite;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PolitiqueAccesTest {

    private final PolitiqueAcces p = PolitiqueAcces.parDefaut();

    @Test
    void pagesPubliques() {
        for (String c : List.of("/", "/index.jsp", "/login", "/logout", "/css/logichain-c.css", "/erreur/403.jsp")) {
            assertTrue(p.estPublic(c), c);
        }
        for (String c : List.of("/lots", "/admin/acteurs", "/accueil", "/produits")) {
            assertFalse(p.estPublic(c), c);
        }
    }

    @Test
    void matriceDesAutorisations() {
        assertTrue(p.autorise(Set.of("ADMIN"), "/admin/acteurs"));
        assertTrue(p.autorise(Set.of("ADMIN"), "/admin/acteurs.jsp"));
        for (String r : List.of("FOURNISSEUR", "TRANSPORTEUR", "ENTREPOT", "CLIENT", "GESTIONNAIRE")) {
            assertFalse(p.autorise(Set.of(r), "/admin/acteurs"), r + " ne doit pas administrer");
        }
        assertTrue(p.autorise(Set.of("TRANSPORTEUR"), "/transport/etape"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/transport/etape"));
        assertFalse(p.autorise(Set.of("ADMIN"), "/transport/etape"));
        assertTrue(p.autorise(Set.of("ENTREPOT"), "/entrepot/reception"));
        assertFalse(p.autorise(Set.of("FOURNISSEUR"), "/entrepot/livraison"));
        assertTrue(p.autorise(Set.of("CLIENT"), "/client/mes-livraisons"));
        assertFalse(p.autorise(Set.of("ENTREPOT"), "/client/mes-livraisons"));
        assertTrue(p.autorise(Set.of("FOURNISSEUR"), "/lots/creer"));
        assertTrue(p.autorise(Set.of("ADMIN"), "/lots/creer"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/lots/creer"));
        assertTrue(p.autorise(Set.of("ADMIN"), "/produits"));
        assertFalse(p.autorise(Set.of("FOURNISSEUR"), "/produits"));
        assertTrue(p.autorise(Set.of("GESTIONNAIRE"), "/rappel/cloturer"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/rappel/cloturer"));
    }

    @Test
    void cheminSansRegleOuvertATousLesActeursConnectes() {
        assertTrue(p.autorise(Set.of("CLIENT"), "/lots"));
        assertTrue(p.autorise(Set.of("TRANSPORTEUR"), "/rappel/declarer"));
        assertTrue(p.autorise(Set.of(), "/lots"), "aucune restriction déclarée pour ce chemin");
    }

    @Test
    void rolesCumulesOuvrentLaUnionDesAcces() {
        assertTrue(p.autorise(Set.of("CLIENT", "TRANSPORTEUR"), "/transport/etape"));
        assertTrue(p.autorise(Set.of("CLIENT", "TRANSPORTEUR"), "/client/mes-livraisons"));
    }

    @Test
    void contournementsParLaForme_DuChemin_ne_marchent_pas() {
        assertFalse(p.autorise(Set.of("CLIENT"), "/Admin/acteurs"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/ADMIN/ACTEURS.JSP"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/admin;jsessionid=1/acteurs"));
        assertFalse(p.autorise(Set.of("CLIENT"), "//admin//acteurs"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/lots/../admin/acteurs"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/./admin/acteurs"));
        assertFalse(p.autorise(Set.of("CLIENT"), "/admin/"));
        assertFalse(p.autorise(Set.of("CLIENT"), "\\admin\\acteurs"));
        assertFalse(p.estPublic("/css/../admin/acteurs"));
    }

    @Test
    void unPrefixeNeCouvrePasUnAutreSegment() {
        assertTrue(p.autorise(Set.of("CLIENT"), "/administration"), "/admin ne doit pas couvrir /administration");
        assertTrue(p.autorise(Set.of("CLIENT"), "/transporteur-info"));
    }

    @Test
    void menuSelonLesRoles() {
        List<String> admin = p.menuPour(Set.of("ADMIN")).stream().map(ItemMenu::getUrl).toList();
        List<String> client = p.menuPour(Set.of("CLIENT")).stream().map(ItemMenu::getUrl).toList();
        assertTrue(admin.contains("/admin/acteurs"));
        assertFalse(client.contains("/admin/acteurs"));
        assertTrue(client.contains("/client/mes-livraisons"));
        assertFalse(admin.contains("/client/mes-livraisons"));
        assertTrue(client.contains("/lots"), "entrée ouverte à tous");
    }

    @Test
    void ruleInvalideEstSignalee() {
        java.util.Properties pr = new java.util.Properties();
        pr.setProperty("regle.1", "sans-separateur");
        assertThrows(IllegalArgumentException.class, () -> PolitiqueAcces.depuis(pr));
    }
}
