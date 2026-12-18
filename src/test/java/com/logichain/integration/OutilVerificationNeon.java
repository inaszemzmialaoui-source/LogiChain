package com.logichain.integration;

import com.logichain.common.ConfigurationBase;
import com.logichain.service.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Outil de diagnostic de la connexion à Neon, à lancer depuis IntelliJ IDEA (clic droit sur la méthode main &gt; Run)
 * ou avec Maven. Lit DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD, DB_SSL_MODE dans l'environnement.
 * N'écrit rien de durable : l'essai d'écriture est annulé (rollback). Le mot de passe n'est jamais affiché.
 * Code de sortie : 0 = tout est conforme, 1 = au moins un contrôle en échec, 2 = configuration invalide.
 */
public final class OutilVerificationNeon {

    private static int echecs = 0;

    private OutilVerificationNeon() { }

    public static void main(String[] args) {
        ConfigurationBase config;
        try {
            config = ConfigurationBase.depuisEnvironnement();
        } catch (RuntimeException e) {
            System.err.println("[CONFIGURATION] " + e.getMessage());
            System.exit(2);
            return;
        }
        System.out.println("Cible : " + config);
        long debut = System.currentTimeMillis();
        try (Connection cx = config.connecter()) {
            System.out.println("[OK] Connexion établie en " + (System.currentTimeMillis() - debut) + " ms"
                    + " (le premier appel peut être lent : réveil du calcul Neon)");
            cx.setAutoCommit(false);
            System.out.println("[OK] " + texte(cx, "SELECT version()"));
            System.out.println("[OK] Base : " + texte(cx, "SELECT current_database()") + " / rôle : " + texte(cx, "SELECT current_user"));
            controle("TLS actif", "true".equals(texte(cx, "SELECT ssl FROM pg_stat_ssl WHERE pid = pg_backend_pid()")));
            for (String t : new String[]{"acteur", "role", "acteur_role", "produit", "lot", "evenement_trace",
                    "composition_lot", "incident", "livraison"}) {
                controle("table " + t, texte(cx, "SELECT to_regclass('public." + t + "')") != null);
            }
            controle("colonne acteur.actif (migration V002)", compter(cx, "SELECT COUNT(*) FROM information_schema.columns WHERE table_name='acteur' AND column_name='actif'") == 1);
            controle("colonne lot.numero (schéma de A) et pas de lot.numero_lot", compter(cx, "SELECT COUNT(*) FROM information_schema.columns WHERE table_name='lot' AND column_name='numero'") == 1
                    && compter(cx, "SELECT COUNT(*) FROM information_schema.columns WHERE table_name='lot' AND column_name='numero_lot'") == 0);
            controle("six rôles LogiChain", compter(cx, "SELECT COUNT(*) FROM role WHERE code IN ('FOURNISSEUR','TRANSPORTEUR','ENTREPOT','CLIENT','GESTIONNAIRE','ADMIN')") == 6);
            controle("aucun mot de passe en clair", compter(cx, "SELECT COUNT(*) FROM acteur WHERE mot_de_passe NOT LIKE 'pbkdf2_sha256$%'") == 0);
            System.out.println("[INFO] acteurs : " + compter(cx, "SELECT COUNT(*) FROM acteur") + " | lots : "
                    + (texte(cx, "SELECT to_regclass('public.lot')") != null ? compter(cx, "SELECT COUNT(*) FROM lot") : 0));
            // essai d'écriture / lecture annulé
            try (PreparedStatement ps = cx.prepareStatement(
                    "INSERT INTO acteur(nom, email, mot_de_passe, organisation) VALUES ('Diagnostic', ?, ?, 'Test') RETURNING id")) {
                ps.setString(1, "diagnostic-" + System.nanoTime() + "@test.ma");
                ps.setString(2, PasswordUtil.hash("Diagnostic1".toCharArray()));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    long id = rs.getLong(1);
                    controle("écriture puis relecture d'un acteur", compter(cx, "SELECT COUNT(*) FROM acteur WHERE id = " + id) == 1);
                }
            }
            cx.rollback();
            controle("annulation (rollback) : l'acteur de diagnostic n'existe plus", compter(cx, "SELECT COUNT(*) FROM acteur WHERE nom = 'Diagnostic'") == 0);
        } catch (SQLException e) {
            System.err.println("[ECHEC] Connexion ou requête impossible : " + e.getMessage().split("\n")[0]);
            System.err.println("        SQLState=" + e.getSQLState() + " (vérifiez DB_HOST, identifiants, DB_SSL_MODE, accès réseau, pilote org.postgresql)");
            System.exit(1);
            return;
        }
        System.out.println(echecs == 0 ? "\nRESULTAT : tous les contrôles sont conformes." : "\nRESULTAT : " + echecs + " contrôle(s) en échec.");
        System.exit(echecs == 0 ? 0 : 1);
    }

    private static void controle(String libelle, boolean ok) {
        System.out.println((ok ? "[OK] " : "[ECHEC] ") + libelle);
        if (!ok) echecs++;
    }

    private static String texte(Connection cx, String sql) throws SQLException {
        try (PreparedStatement ps = cx.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            Object o = rs.getObject(1);
            return o == null ? null : o.toString();
        }
    }

    private static long compter(Connection cx, String sql) throws SQLException {
        String t = texte(cx, sql);
        return t == null ? 0 : Long.parseLong(t);
    }

}
