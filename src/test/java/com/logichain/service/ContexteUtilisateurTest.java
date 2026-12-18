package com.logichain.service;

import com.logichain.common.AccesInterditException;
import com.logichain.testutil.Donnees;
import com.logichain.testutil.Navigateur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContexteUtilisateurTest {

    @Test
    void utilisateurConnecte() {
        Navigateur nav = new Navigateur().connecte(Donnees.acteur(7, "Aya", "aya@demo.ma", "CLIENT", "GESTIONNAIRE"));
        ContexteUtilisateur c = new ContexteUtilisateur(nav.get("/lots").req);
        assertTrue(c.estConnecte());
        assertEquals(7L, c.id());
        assertEquals("Aya", c.nom());
        assertEquals(java.util.Set.of("CLIENT", "GESTIONNAIRE"), c.roles());
        assertEquals("GESTIONNAIRE", c.role(), "rôle principal : GESTIONNAIRE est prioritaire sur CLIENT");
        assertTrue(c.possedeRole("client"));
        assertFalse(c.estAdmin());
    }

    @Test
    void utilisateurAnonymeSansCreerDeSession() {
        Navigateur nav = new Navigateur();
        ContexteUtilisateur c = new ContexteUtilisateur(nav.get("/lots").req);
        assertFalse(c.estConnecte());
        assertNull(c.id());
        assertNull(c.role());
        assertTrue(c.roles().isEmpty());
        assertNull(nav.derniereSession(), "le contexte ne doit jamais créer de session");
    }

    @Test
    void exigerRole() {
        ContexteUtilisateur c = new ContexteUtilisateur(
                new Navigateur().connecte(Donnees.acteur(1, "T", "t@x.ma", "TRANSPORTEUR")).get("/x").req);
        c.exigerRole("TRANSPORTEUR");
        c.exigerRole("ADMIN", "TRANSPORTEUR");
        assertThrows(AccesInterditException.class, () -> c.exigerRole("ADMIN"));
        assertThrows(AccesInterditException.class,
                () -> new ContexteUtilisateur(new Navigateur().get("/x").req).exigerRole("ADMIN"));
    }
}
