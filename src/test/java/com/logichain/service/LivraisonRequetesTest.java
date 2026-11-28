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

import static org.junit.jupiter.api.Assertions.*;

class LivraisonRequetesTest {

    private Connection cx;
    private long produit;
    private long roleClient;

    @BeforeEach
    void ouvrir() throws SQLException {
        String url = System.getProperty("test.db.url");
        Assumptions.assumeTrue(url != null, "test.db.url non défini : test PostgreSQL ignoré");
        cx = DriverManager.getConnection(url,
                System.getProperty("test.db.user"), System.getProperty("test.db.password"));
        cx.setAutoCommit(false);
        produit = insert("INSERT INTO produit(reference,nom) VALUES (?,?)", "REF-" + UUID.randomUUID(), "Produit test");        roleClient = roleClient();
    }

    @AfterEach
    void annuler() throws SQLException {
        if (cx != null) { cx.rollback(); cx.close(); }
    }

    @Test
    void lotsEnStock_excluentLesLotsLivresEtEpuises_etCalculentLeDisponible() throws SQLException {
        long client = client("TC-Client");
        long intact = lot("T-INTACT", "EN_STOCK", "500");
        long partiel = lot("T-PARTIEL", "EN_STOCK", "300");
        long epuise = lot("T-EPUISE", "EN_STOCK", "100");
        lot("T-LIVRE", "LIVRE", "400");
        livrer(partiel, client, "100");
        livrer(epuise, client, "100");

        List<String> lots = new ArrayList<>();
        try (Statement st = cx.createStatement(); ResultSet rs = st.executeQuery(LivraisonService.SQL_LOTS_EN_STOCK)) {
            while (rs.next()) {
                if (rs.getString(2).startsWith("T-")) {
                    lots.add(rs.getString(2) + "=" + rs.getBigDecimal(4).stripTrailingZeros().toPlainString());
                }
            }
        }
        assertEquals(List.of("T-INTACT=500", "T-PARTIEL=200"), lots);
    }

    @Test
    void clients_neRetournentQueLesActeursDeRoleClientActifs() throws SQLException {
        long client = client("TC-Client");
        acteur("TC-SansRole");
        long inactif = client("TC-Inactif");
        try (PreparedStatement ps = cx.prepareStatement("UPDATE acteur SET actif = FALSE WHERE id = ?")) {
            ps.setLong(1, inactif); ps.executeUpdate();
        }

        List<String> noms = new ArrayList<>();
        try (Statement st = cx.createStatement(); ResultSet rs = st.executeQuery(LivraisonService.SQL_CLIENTS)) {
            while (rs.next()) if (rs.getString(2).startsWith("TC-")) noms.add(rs.getString(2));
        }
        assertEquals(List.of("TC-Client"), noms);
        assertTrue(clientValide(client));
        assertFalse(clientValide(inactif));
    }

    @Test
    void totalLivre_additionneLesLivraisonsDuLot() throws SQLException {
        long client = client("TC-Client");
        long lot = lot("T-TOTAL", "EN_STOCK", "500");
        livrer(lot, client, "120.5");
        livrer(lot, client, "79.5");

        try (PreparedStatement ps = cx.prepareStatement(LivraisonService.SQL_TOTAL_LIVRE.replace("?1", "?"))) {
            ps.setLong(1, lot);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                assertEquals(0, new BigDecimal("200").compareTo(rs.getBigDecimal(1)));
            }
        }
    }

    @Test
    void verrouDuLot_retourneLaQuantiteEtLEtat() throws SQLException {
        long lot = lot("T-VERROU", "EN_STOCK", "500");

        try (PreparedStatement ps = cx.prepareStatement(LivraisonService.SQL_VERROU_LOT.replace("?1", "?"))) {
            ps.setLong(1, lot);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(0, new BigDecimal("500").compareTo(rs.getBigDecimal(1)));
                assertEquals("EN_STOCK", rs.getString(2));
            }
        }
    }

    // ---------- utilitaires ----------

    private boolean clientValide(long acteurId) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(LivraisonService.SQL_CLIENT_VALIDE.replace("?1", "?"))) {
            ps.setLong(1, acteurId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private long roleClient() throws SQLException {
        try (Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery("SELECT id FROM role WHERE UPPER(nom) = '" + LivraisonService.ROLE_CLIENT + "'")) {
            if (rs.next()) return rs.getLong(1);
        }
        return insert("INSERT INTO role(nom) VALUES (?)", LivraisonService.ROLE_CLIENT);
    }

    private long acteur(String nom) throws SQLException {
        return insert("INSERT INTO acteur(nom, email) VALUES (?, ?)", nom, nom + "-" + UUID.randomUUID() + "@test.local");
    }

    private long client(String nom) throws SQLException {
        long id = acteur(nom);
        try (PreparedStatement ps = cx.prepareStatement("INSERT INTO acteur_role(acteur_id, role_id) VALUES (?, ?)")) {
            ps.setLong(1, id); ps.setLong(2, roleClient); ps.executeUpdate();
        }
        return id;
    }

    private long lot(String numero, String etat, String quantite) throws SQLException {
        return insert("INSERT INTO lot(numero_lot, produit_id, quantite, etat_courant) VALUES (?, ?, ?, ?)",
                numero, produit, new BigDecimal(quantite), etat);
    }

    private void livrer(long lot, long client, String quantite) throws SQLException {
        insert("INSERT INTO livraison(lot_id, client_id, quantite, date_livraison) VALUES (?, ?, ?, now())",
                lot, client, new BigDecimal(quantite));
    }

    private long insert(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql + " RETURNING id")) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }
}