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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class CompositionRequetesTest {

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
        if (cx != null) { cx.rollback(); cx.close(); }
    }

    @Test
    void cycleDirect_estDetecte() throws SQLException {
        long a = lot("T-A"), b = lot("T-B");
        compose(a, b);                                  // A utilise B

        assertTrue(creeUnCycle(b, a));                  // ajouter « B utilise A » fermerait la boucle
    }

    @Test
    void cycleSurTroisNiveaux_estDetecte() throws SQLException {
        long l1 = lot("T-L1"), l2 = lot("T-L2"), l3 = lot("T-L3");
        compose(l2, l1);                                // L2 utilise L1
        compose(l3, l2);                                // L3 utilise L2

        assertTrue(creeUnCycle(l1, l3));                // « L1 utilise L3 » fermerait la boucle L1 > L3 > L2 > L1
        assertFalse(creeUnCycle(l3, l1));               // « L3 utilise L1 » : déjà vrai indirectement, mais aucune boucle
    }

    @Test
    void diamantSansCycle_estAutorise() throws SQLException {
        long l1 = lot("T-L1"), l2 = lot("T-L2"), l3 = lot("T-L3");
        compose(l2, l1);                                // L2 utilise L1
        compose(l3, l1);                                // L3 utilise L1

        assertFalse(creeUnCycle(l3, l2));               // « L3 utilise L2 » : deux chemins vers L1, pas de boucle
    }

    @Test
    void unLotCommeSonPropreComposant_estDetecte() throws SQLException {
        long a = lot("T-A");

        assertTrue(creeUnCycle(a, a));
    }

    @Test
    void candidats_excluentLeLotLesComposantsEtLesUtilisateurs() throws SQLException {
        long p = lot("T-P"), b = lot("T-B"), u = lot("T-U"), x = lot("T-X");
        compose(p, b);                                  // P utilise déjà B
        compose(u, p);                                  // U utilise P

        List<String> proposes = new ArrayList<>();
        try (PreparedStatement ps = preparer(GenealogieService.SQL_CANDIDATS, p, p);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (rs.getString(2).startsWith("T-")) proposes.add(rs.getString(2));
            }
        }
        assertEquals(List.of("T-X"), proposes);         // ni T-P, ni T-B, ni T-U
    }

    @Test
    void composantsEtDoublon_sontRetrouves() throws SQLException {
        long p = lot("T-P"), b = lot("T-B"), x = lot("T-X");
        compose(p, b, "25.5");

        try (PreparedStatement ps = preparer(GenealogieService.SQL_COMPOSANTS, p);
             ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            assertEquals("T-B", rs.getString(2));
            assertEquals(0, new BigDecimal("25.5").compareTo(rs.getBigDecimal(4)));
            assertFalse(rs.next());
        }
        assertTrue(existe(GenealogieService.SQL_DEJA_COMPOSANT, p, b));
        assertFalse(existe(GenealogieService.SQL_DEJA_COMPOSANT, p, x));
    }

    // ---------- utilitaires ----------

    private boolean creeUnCycle(long parent, long composant) throws SQLException {
        return existe(GenealogieService.SQL_CREE_UN_CYCLE, parent, composant);
    }

    private boolean existe(String sql, long... valeurs) throws SQLException {
        try (PreparedStatement ps = preparer(sql, valeurs); ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    /** Remplace ?1, ?2... par des ? JDBC et lie chaque valeur selon le numéro indiqué dans la requête. */
    private PreparedStatement preparer(String sql, long... valeurs) throws SQLException {
        Matcher m = Pattern.compile("\\?(\\d)").matcher(sql);
        List<Integer> ordre = new ArrayList<>();
        while (m.find()) ordre.add(Integer.parseInt(m.group(1)));
        PreparedStatement ps = cx.prepareStatement(sql.replaceAll("\\?\\d", "?"));
        for (int i = 0; i < ordre.size(); i++) {
            ps.setLong(i + 1, valeurs[ordre.get(i) - 1]);
        }
        return ps;
    }

    private long lot(String numero) throws SQLException {
        return insert("INSERT INTO lot(numero_lot, produit_id, quantite, etat_courant) VALUES (?, ?, ?, ?)",
                numero, produit, new BigDecimal("100"), "FABRIQUE");
    }

    private void compose(long parent, long composant) throws SQLException {
        compose(parent, composant, "10");
    }

    private void compose(long parent, long composant, String quantite) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(
                "INSERT INTO composition_lot(lot_parent_id, lot_composant_id, quantite_utilisee) VALUES (?, ?, ?)")) {
            ps.setLong(1, parent); ps.setLong(2, composant); ps.setBigDecimal(3, new BigDecimal(quantite));
            ps.executeUpdate();
        }
    }

    private long insert(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql + " RETURNING id")) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }
}