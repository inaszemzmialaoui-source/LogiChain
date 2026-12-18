package com.logichain.servlet;

import com.logichain.securite.ItemMenu;
import com.logichain.securite.PolitiqueAcces;
import com.logichain.service.PorteeService;
import com.logichain.testutil.Donnees;
import com.logichain.testutil.Echange;
import com.logichain.testutil.Navigateur;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccueilServletTest {

    private final AccueilServlet servlet = new AccueilServlet(new PorteeService(null, PolitiqueAcces.parDefaut()));

    private Echange accueil(String... roles) throws Exception {
        Echange e = new Navigateur().connecte(Donnees.acteur(1, "Sara", "s@demo.ma", roles)).get("/accueil");
        servlet.service(e.req, e.resp);
        return e;
    }

    @SuppressWarnings("unchecked")
    private static List<String> urls(Echange e) {
        return ((List<ItemMenu>) e.attributs.get("menu")).stream().map(ItemMenu::getUrl).toList();
    }

    @Test
    void accueilAdaptéAuRole() throws Exception {
        Echange admin = accueil("ADMIN");
        assertEquals("/WEB-INF/partiec/accueil.jsp", admin.forward);
        assertEquals("Administrateur", admin.attributs.get("roleLibelle"));
        assertEquals("Sara", admin.attributs.get("nomActeur"));
        assertTrue(urls(admin).contains("/admin/acteurs"));

        Echange client = accueil("CLIENT");
        assertEquals("Client", client.attributs.get("roleLibelle"));
        assertTrue(urls(client).contains("/client/mes-livraisons"));
        assertFalse(urls(client).contains("/admin/acteurs"));
        assertFalse(urls(client).contains("/produits"));

        Echange transporteur = accueil("TRANSPORTEUR");
        assertFalse(urls(transporteur).contains("/lots/creer"));
        assertFalse(urls(transporteur).contains("/client/mes-livraisons"));
    }

    @Test
    void sansSessionRedirectionVersLaConnexion() throws Exception {
        Echange e = new Navigateur().get("/accueil");
        servlet.service(e.req, e.resp);
        assertEquals("/login", e.redirectionRelative());
        assertNull(e.forward);
    }
}
