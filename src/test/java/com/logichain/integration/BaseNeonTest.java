package com.logichain.integration;

import com.logichain.common.ConfigurationBase;
import com.logichain.dao.RequetesSql;
import com.logichain.service.PasswordUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de base de données contre le PostgreSQL de Neon, via JDBC.
 *
 * <ul>
 *   <li><b>Ignorés automatiquement</b> si les variables DB_HOST, DB_NAME, DB_USERNAME, DB_PASSWORD ne sont pas définies
 *       (comme les tests PostgreSQL de la partie B avec test.db.url).</li>
 *   <li><b>Aucune donnée n'est conservée</b> : chaque test s'exécute dans une transaction annulée (rollback).</li>
 *   <li>Prérequis : le pilote org.postgresql (déjà en dépendance de test dans le pom) et les scripts db/01_schema.sql, db/02_donnees_demo.sql puis db/migrations/V001 et V002 déjà appliqués à la base.</li>
 *   <li>À exécuter de préférence sur une branche Neon de test, jamais sur des données de production.</li>
 * </ul>
 */
class BaseNeonTest {

    private Connection cx;

    @BeforeEach
    void ouvrir() throws SQLException {
        Assumptions.assumeTrue(ConfigurationBase.estDefinie(System.getenv()),
                "Variables DB_* non définies : tests Neon ignorés");
        cx = ConfigurationBase.depuisEnvironnement().connecter();
        cx.setAutoCommit(false);
    }

    @AfterEach
    void annuler() throws SQLException {
        if (cx != null) {
            cx.rollback();
            cx.close();
        }
    }

    // ---------- connexion ----------

    @Test
    void connexionChiffreeEnTls() throws SQLException {
        Object ssl = valeur("SELECT ssl FROM pg_stat_ssl WHERE pid = pg_backend_pid()");
        assertEquals(Boolean.TRUE, ssl, "la connexion à Neon doit être chiffrée (TLS)");
    }

    @Test
    void versionDePostgreSqlSupportee() throws SQLException {
        int version = Integer.parseInt(String.valueOf(valeur("SHOW server_version_num")));
        assertTrue(version >= 140000, "PostgreSQL 14 ou plus attendu, obtenu " + version);
    }

    // ---------- structure attendue après db/03_partie_c_ajouts.sql ----------

    @Test
    void tablesDesTroisPartiesPresentes() throws SQLException {
        for (String table : new String[]{"acteur", "role", "acteur_role", "lot", "evenement_trace", "produit",
                "composition_lot", "incident", "livraison"}) {
            assertNotNull(valeur("SELECT to_regclass('public." + table + "')"), "table absente : " + table);
        }
    }

    @Test
    void colonneActifAjouteeParLaMigrationV002() throws SQLException {
        assertEquals(1L, compter("SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'acteur' AND column_name = 'actif'"),
                "colonne acteur.actif absente : appliquez db/migrations/V002__acteurs_securite.sql");
    }

    @Test
    void numeroDeLotDeLaPartieAEstConserve() throws SQLException {
        assertEquals(1L, compter("SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'lot' AND column_name = 'numero'"),
                "lot.numero (schéma de la partie A) attendu ; les requêtes de la partie B l'utilisent");
        assertEquals(0L, compter("SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'lot' AND column_name = 'numero_lot'"),
                "lot.numero_lot ne doit pas exister : le schéma de A est la référence");
    }

    @Test
    void lesSixRolesDeLogiChainExistent() throws SQLException {
        List<String> codes = new ArrayList<>();
        try (PreparedStatement ps = cx.prepareStatement("SELECT code FROM role");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) codes.add(rs.getString(1));
        }
        for (String attendu : List.of("FOURNISSEUR", "TRANSPORTEUR", "ENTREPOT", "CLIENT", "GESTIONNAIRE", "ADMIN")) {
            assertTrue(codes.contains(attendu), "rôle manquant : " + attendu);
        }
    }

    @Test
    void indexUniqueSurLEmailInsensibleALaCasse() throws SQLException {
        assertEquals(1L, compter("SELECT COUNT(*) FROM pg_indexes WHERE indexname = 'ux_acteur_email_lower'"));
    }

    // ---------- lecture / écriture (annulées) ----------

    @Test
    void ecritureEtLectureDUnActeurPuisActivationEtDesactivation() throws SQLException {
        long id = creerActeur("lecture-ecriture-" + UUID.randomUUID() + "@test.ma", "CLIENT");
        assertEquals(Boolean.TRUE, requete(RequetesSql.ACTEUR_EST_ACTIF, Map.of("id", id)), "un nouvel acteur est actif");
        executer(RequetesSql.ACTEUR_DEFINIR_ACTIF, Map.of("actif", false, "id", id));
        assertEquals(Boolean.FALSE, requete(RequetesSql.ACTEUR_EST_ACTIF, Map.of("id", id)));
        assertTrue(colonne(RequetesSql.ACTEURS_INACTIFS).contains(id), "l'acteur désactivé figure dans la liste des inactifs");
    }

    @Test
    void comptageDesAdministrateursActifs() throws SQLException {
        long avant = ((Number) requete(RequetesSql.ADMINS_ACTIFS, Map.of())).longValue();
        long id = creerActeur("admin-test-" + UUID.randomUUID() + "@test.ma", "ADMIN");
        assertEquals(avant + 1, ((Number) requete(RequetesSql.ADMINS_ACTIFS, Map.of())).longValue());
        executer(RequetesSql.ACTEUR_DEFINIR_ACTIF, Map.of("actif", false, "id", id));
        assertEquals(avant, ((Number) requete(RequetesSql.ADMINS_ACTIFS, Map.of())).longValue());
    }

    @Test
    void emailEnDoubleRefuseMemeAvecUneCasseDifferente() throws SQLException {
        String email = "doublon-" + UUID.randomUUID() + "@test.ma";
        creerActeur(email, "CLIENT");
        SQLException e = assertThrows(SQLException.class, () -> creerActeur(email.toUpperCase(), "CLIENT"));
        assertEquals("23505", e.getSQLState(), "violation d'unicité attendue (index sur LOWER(email))");
    }

    // ---------- requêtes de la portée (syntaxe et exécution) ----------

    @Test
    void requetesDePorteeDesLotsS_executent() throws SQLException {
        assertNotNull(requeteListe(RequetesSql.LOTS_TRANSPORTEUR, Map.of("id", -1L)));
        assertNotNull(requeteListe(RequetesSql.LOTS_TRANSPORTEUR_AVEC_FABRIQUES, Map.of("id", -1L)));
        assertNotNull(requeteListe(RequetesSql.LOTS_PAR_ETAT, Map.of("ids", List.of(-1L, -2L))));
        assertEquals(0L, ((Number) requete(RequetesSql.EVENEMENTS_DE_L_ACTEUR, Map.of("id", -1L))).longValue());
    }

    @Test
    void requeteDePorteeDUnClientS_executeSiLaTableLivraisonDeLaPartieBExiste() throws SQLException {
        Assumptions.assumeTrue(valeur("SELECT to_regclass('public.livraison')") != null,
                "table livraison (partie B) absente : test ignoré");
        assertNotNull(requeteListe(RequetesSql.LOTS_CLIENT, Map.of("id", -1L)));
    }

    // ---------- mots de passe ----------

    @Test
    void lesComptesDeDemoSeConnectentAvecLeMotDePasseDemo() throws SQLException {
        String hache = (String) valeur("SELECT mot_de_passe FROM acteur WHERE email = 'admin@demo.ma'");
        Assumptions.assumeTrue(hache != null, "compte admin@demo.ma absent : test ignoré");
        assertTrue(PasswordUtil.verify("demo".toCharArray(), hache), "le haché stocké doit être valide pour le mot de passe demo");
    }

    @Test
    void aucunMotDePasseEnClairNEstStocke() throws SQLException {
        assertEquals(0L, compter("SELECT COUNT(*) FROM acteur WHERE mot_de_passe NOT LIKE 'pbkdf2_sha256$%'"),
                "des mots de passe en clair subsistent : hachez-les au format de PasswordUtil");
    }

    // ---------- utilitaires ----------

    private long creerActeur(String email, String codeRole) throws SQLException {
        long id;
        try (PreparedStatement ps = cx.prepareStatement(
                "INSERT INTO acteur(nom, email, mot_de_passe, organisation) VALUES (?, ?, ?, ?) RETURNING id")) {
            ps.setString(1, "Acteur de test");
            ps.setString(2, email);
            ps.setString(3, PasswordUtil.hash("Motdepasse1".toCharArray()));
            ps.setString(4, "Test");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                id = rs.getLong(1);
            }
        }
        try (PreparedStatement ps = cx.prepareStatement(
                "INSERT INTO acteur_role(acteur_id, role_id) SELECT ?, id FROM role WHERE code = ?")) {
            ps.setLong(1, id);
            ps.setString(2, codeRole);
            assertEquals(1, ps.executeUpdate(), "rôle introuvable : " + codeRole);
        }
        return id;
    }

    private Object valeur(String sql) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getObject(1) : null;
        }
    }

    private long compter(String sql) throws SQLException { return ((Number) valeur(sql)).longValue(); }

    private PreparedStatement preparer(String sqlNomme, Map<String, Object> params) throws SQLException {
        RequetesSql.Convertie c = RequetesSql.convertir(sqlNomme, params);
        PreparedStatement ps = cx.prepareStatement(c.getSql());
        for (int i = 0; i < c.getValeurs().size(); i++) ps.setObject(i + 1, c.getValeurs().get(i));
        return ps;
    }

    private Object requete(String sqlNomme, Map<String, Object> params) throws SQLException {
        try (PreparedStatement ps = preparer(sqlNomme, params); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getObject(1) : null;
        }
    }

    private List<Long> requeteListe(String sqlNomme, Map<String, Object> params) throws SQLException {
        List<Long> res = new ArrayList<>();
        try (PreparedStatement ps = preparer(sqlNomme, params); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) res.add(rs.getLong(1));
        }
        return res;
    }

    private List<Long> colonne(String sqlNomme) throws SQLException { return requeteListe(sqlNomme, Map.of()); }

    private void executer(String sqlNomme, Map<String, Object> params) throws SQLException {
        try (PreparedStatement ps = preparer(sqlNomme, params)) { ps.executeUpdate(); }
    }

    private void executerSimple(String sql) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql)) { ps.executeUpdate(); }
    }
}
