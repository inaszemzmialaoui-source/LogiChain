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
import static org.junit.jupiter.api.Assertions.assertTrue;

class MesLivraisonsRequeteTest {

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
    void unClientNeVoitQueSesLivraisons() throws SQLException {
        long c1 = acteur("T-C1"), c2 = acteur("T-C2");
        long a = lot("T-A"), b = lot("T-B");
        livrer(a, c1, 1);
        livrer(b, c2, 1);

        assertEquals(List.of("T-A:OK"), mesLivraisons(c1));
        assertEquals(List.of("T-B:OK"), mesLivraisons(c2));
    }

    @Test
    void unClientSansLivraison_obtientUneListeVide() throws SQLException {
        long c1 = acteur("T-C1");

        assertTrue(mesLivraisons(c1).isEmpty());
    }

    @Test
    void incidentSurUnComposantLointain_metLeLotLivreEnRappel() throws SQLException {
        long c = acteur("T-C");
        long l1 = lot("T-L1"), l2 = lot("T-L2"), l3 = lot("T-L3");
        compose(l2, l1);                       // L2 utilise L1
        compose(l3, l2);                       // L3 utilise L2
        incident(l1, "OUVERT");
        livrer(l3, c, 1);

        assertEquals(List.of("T-L3:RAPPEL"), mesLivraisons(c));
    }

    @Test
    void incidentSurLeLotLivreLuiMeme_metEnRappel() throws SQLException {
        long c = acteur("T-C");
        long l1 = lot("T-L1");
        incident(l1, "OUVERT");
        livrer(l1, c, 1);

        assertEquals(List.of("T-L1:RAPPEL"), mesLivraisons(c));
    }

    @Test
    void incidentClos_neMetPasEnRappel() throws SQLException {
        long c = acteur("T-C");
        long l1 = lot("T-L1"), l2 = lot("T-L2");
        compose(l2, l1);
        incident(l1, "CLOS");
        livrer(l2, c, 1);

        assertEquals(List.of("T-L2:OK"), mesLivraisons(c));
    }

    @Test
    void lotSansLienAvecLIncident_resteConforme() throws SQLException {
        long c = acteur("T-C");
        long l1 = lot("T-L1"), l2 = lot("T-L2"), independant = lot("T-IND");
        compose(l2, l1);
        incident(l1, "OUVERT");
        livrer(l2, c, 1);
        livrer(independant, c, 2);

        assertEquals(List.of("T-L2:RAPPEL", "T-IND:OK"), mesLivraisons(c));   // la plus récente en premier
    }

    @Test
    void graphEnLosange_neDupliquePasLaLigne() throws SQLException {
        long c = acteur("T-C");
        long l1 = lot("T-L1"), l2 = lot("T-L2"), l4 = lot("T-L4"), l8 = lot("T-L8");
        compose(l2, l1);
        compose(l4, l1);
        compose(l8, l2);
        compose(l8, l4);                       // L8 atteint L1 par deux chemins
        incident(l1, "OUVERT");
        livrer(l8, c, 1);

        assertEquals(List.of("T-L8:RAPPEL"), mesLivraisons(c));
    }

    @Test
    void laLivraisonLaPlusRecenteVientEnPremier() throws SQLException {
        long c = acteur("T-C");
        long ancien = lot("T-OLD"), recent = lot("T-NEW");
        livrer(ancien, c, 5);
        livrer(recent, c, 1);

        assertEquals(List.of("T-NEW:OK", "T-OLD:OK"), mesLivraisons(c));
    }

    // ---------- utilitaires ----------

    /** Rejoue la requête du service pour un client ; renvoie « numéro de lot:OK » ou « numéro de lot:RAPPEL ». */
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

    private void incident(long lot, String statut) throws SQLException {
        insert("INSERT INTO incident(lot_id, declarant_id, description, statut) VALUES (?, ?, ?, ?)",
                lot, gestionnaire, "Incident de test", statut);
    }

    /** Livraison datée de « joursAvant » jours dans le passé. */
    private void livrer(long lot, long client, int joursAvant) throws SQLException {
        insert("INSERT INTO livraison(lot_id, client_id, quantite, date_livraison) VALUES (?, ?, 10, now() - (? * interval '1 day'))",
                lot, client, joursAvant);
    }

    private long insert(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql + " RETURNING id")) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getLong(1); }
        }
    }
}