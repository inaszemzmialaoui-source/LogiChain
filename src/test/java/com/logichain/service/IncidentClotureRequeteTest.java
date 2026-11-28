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

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncidentClotureRequeteTest {

    private Connection cx;
    private long produit;
    private long gestionnaire;

    @BeforeEach
    void ouvrir() throws SQLException {
        String url = System.getProperty("test.db.url");
        Assumptions.assumeTrue(url != null, "test.db.url non défini : test PostgreSQL ignoré");
        cx = DriverManager.getConnection(url,
                System.getProperty("test.db.user"), System.getProperty("test.db.password"));
        cx.setAutoCommit(false);
        produit = insert("INSERT INTO produit(reference,nom) VALUES (?,?)", "REF-" + UUID.randomUUID(), "Produit test");        gestionnaire = acteur("T-Gestionnaire");
    }

    @AfterEach
    void annuler() throws SQLException {
        if (cx != null) { cx.rollback(); cx.close(); }
    }

    @Test
    void incidentOuvert_devientClos() throws SQLException {
        long incident = incident(lot("T-L1"), "OUVERT");

        assertEquals(1, cloturer(incident));
        assertEquals("CLOS", statut(incident));
    }

    @Test
    void incidentDejaClos_n_estPasModifie() throws SQLException {
        long incident = incident(lot("T-L1"), "CLOS");

        assertEquals(0, cloturer(incident));            // zéro ligne modifiée : le service en déduit « déjà clos »
        assertEquals("CLOS", statut(incident));
    }

    @Test
    void incidentInconnu_ne_modifie_rien() throws SQLException {
        assertEquals(0, cloturer(999_999_999_999L));
    }

    @Test
    void clotureNeToucheQueLIncidentVise() throws SQLException {
        long lot = lot("T-L1");
        long vise = incident(lot, "OUVERT");
        long autre = incident(lot, "OUVERT");

        assertEquals(1, cloturer(vise));
        assertEquals("CLOS", statut(vise));
        assertEquals("OUVERT", statut(autre));
    }

    @Test
    void clotureRetireLeBadgeRappelPourLeClient() throws SQLException {
        long client = acteur("T-Client");
        long l1 = lot("T-L1"), l2 = lot("T-L2");
        compose(l2, l1);                                // L2 utilise L1
        livrer(l2, client);
        long incident = incident(l1, "OUVERT");

        assertEquals(List.of("T-L2:RAPPEL"), mesLivraisons(client));
        cloturer(incident);
        assertEquals(List.of("T-L2:OK"), mesLivraisons(client));
    }

    // ---------- utilitaires ----------

    private int cloturer(long incidentId) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(IncidentService.SQL_CLOTURER.replace("?1", "?"))) {
            ps.setLong(1, incidentId);
            return ps.executeUpdate();
        }
    }

    private String statut(long incidentId) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement("SELECT statut FROM incident WHERE id = ?")) {
            ps.setLong(1, incidentId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getString(1); }
        }
    }

    /** Rejoue la requête de la page client ; renvoie « numéro de lot:OK » ou « numéro de lot:RAPPEL ». */
    private List<String> mesLivraisons(long clientId) throws SQLException {
        List<String> lignes = new ArrayList<>();
        try (PreparedStatement ps = preparer(LivraisonService.SQL_MES_LIVRAISONS, clientId, clientId);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lignes.add(rs.getString(1) + ":" + (rs.getBoolean(5) ? "RAPPEL" : "OK"));
        }
        return lignes;
    }

    /** Remplace ?1, ?2... par des ? JDBC et lie chaque valeur selon le numéro indiqué dans la requête. */
    private PreparedStatement preparer(String sql, long... valeurs) throws SQLException {
        Matcher m = Pattern.compile("\\?(\\d)").matcher(sql);
        List<Integer> ordre = new ArrayList<>();
        while (m.find()) ordre.add(Integer.parseInt(m.group(1)));
        PreparedStatement ps = cx.prepareStatement(sql.replaceAll("\\?\\d", "?"));
        for (int i = 0; i < ordre.size(); i++) ps.setLong(i + 1, valeurs[ordre.get(i) - 1]);
        return ps;
    }

    private long acteur(String nom) throws SQLException {
        return insert("INSERT INTO acteur(nom, email) VALUES (?, ?)", nom, nom + "-" + UUID.randomUUID() + "@test.local");
    }

    private long lot(String numero) throws SQLException {
        return insert("INSERT INTO lot(numero_lot, produit_id, quantite, etat_courant) VALUES (?, ?, ?, ?)",
                numero, produit, new BigDecimal("100"), "EN_STOCK");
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

    private long incident(long lot, String statut) throws SQLException {
        return insert("INSERT INTO incident(lot_id, declarant_id, description, statut) VALUES (?, ?, ?, ?)",
                lot, gestionnaire, "Incident de test", statut);
    }

    private long insert(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql + " RETURNING id")) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }
}