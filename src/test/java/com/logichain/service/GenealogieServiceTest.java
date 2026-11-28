package com.logichain.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenealogieServiceTest {

    private Connection cx;
    private long produit;

    @BeforeEach
    void ouvrir() throws SQLException {
        String url = System.getProperty("test.db.url");
        Assumptions.assumeTrue(url != null, "test.db.url non défini : test PostgreSQL ignoré");
        cx = DriverManager.getConnection(url,
                System.getProperty("test.db.user"), System.getProperty("test.db.password"));
        cx.setAutoCommit(false);
        produit = insert("INSERT INTO produit(reference,nom) VALUES (?,?)", "REF-" + UUID.randomUUID(), "Produit test");    }

    @AfterEach
    void annuler() throws SQLException {
        if (cx != null) { cx.rollback(); cx.close(); }   // la base reste intacte
    }

    // ---------- cas de test ----------

    @Test
    void unNiveau_retrouveLeClientDuLotDerive() throws SQLException {
        long l1 = lot("L1"), l2 = lot("L2");
        compose(l2, l1);
        livrer(l2, client("C1"));

        assertEquals(List.of("C1:L2"), rappel(l1));
    }

    @Test
    void troisNiveaux_remonteJusquAuProduitFini() throws SQLException {
        long l1 = lot("L1"), l2 = lot("L2"), l3 = lot("L3");
        compose(l2, l1);
        compose(l3, l2);
        livrer(l3, client("C1"));

        assertEquals(List.of("C1:L3"), rappel(l1));
    }

    @Test
    void leLotSourceLivreDirectement_estInclus() throws SQLException {
        long l1 = lot("L1");
        livrer(l1, client("C1"));

        assertEquals(List.of("C1:L1"), rappel(l1));
    }

    @Test
    void lotSansLivraison_donneUneListeVide() throws SQLException {
        long l1 = lot("L1"), l2 = lot("L2");
        compose(l2, l1);

        assertTrue(rappel(l1).isEmpty());
    }

    @Test
    void lotIndependant_nEstPasImpacte() throws SQLException {
        long l1 = lot("L1"), l2 = lot("L2"), l6 = lot("L6");
        compose(l2, l1);
        livrer(l2, client("C1"));
        livrer(l6, client("C3"));

        assertEquals(List.of("C1:L2"), rappel(l1));   // C3 absent
    }

    @Test
    void graphEnLosange_neDupliquePasLesLignes() throws SQLException {
        long l1 = lot("L1"), l2 = lot("L2"), l4 = lot("L4"), l8 = lot("L8");
        compose(l2, l1);
        compose(l4, l1);
        compose(l8, l2);
        compose(l8, l4);               // L8 atteint par deux chemins
        livrer(l8, client("C1"));

        assertEquals(List.of("C1:L8"), rappel(l1));
    }

    @Test
    void unMemeLotLivreADeuxClients_donneDeuxLignes() throws SQLException {
        long l1 = lot("L1"), l2 = lot("L2");
        compose(l2, l1);
        livrer(l2, client("C1"));
        livrer(l2, client("C2"));

        assertEquals(List.of("C1:L2", "C2:L2"), rappel(l1));
    }

    // ---------- utilitaires ----------

    private List<String> rappel(long lotSource) throws SQLException {
        String sql = GenealogieService.SQL_LIVRAISONS_IMPACTEES.replace("?1", "?");
        List<String> lignes = new ArrayList<>();
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setLong(1, lotSource);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lignes.add(rs.getString(2) + ":" + rs.getString(5));   // nom client : numéro de lot
            }
        }
        return lignes;
    }

    private long lot(String numero) throws SQLException {
        return insert("INSERT INTO lot(numero_lot, produit_id, quantite, etat_courant) VALUES (?, ?, ?, ?)",
                numero, produit, new BigDecimal("100"), "FABRIQUE");
    }

    private long client(String nom) throws SQLException {
        return insert("INSERT INTO acteur(nom, email) VALUES (?, ?)", nom, nom + "-" + UUID.randomUUID() + "@test.local");
    }

    private void compose(long parent, long composant) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(
                "INSERT INTO composition_lot(lot_parent_id, lot_composant_id, quantite_utilisee) VALUES (?, ?, 10)")) {
            ps.setLong(1, parent); ps.setLong(2, composant); ps.executeUpdate();
        }
    }

    private void livrer(long lot, long client) throws SQLException {
        insert("INSERT INTO livraison(lot_id, client_id, quantite, date_livraison) VALUES (?, ?, 10, now())", lot, client);
    }

    private long insert(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql + " RETURNING id")) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }
}