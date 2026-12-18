package com.logichain.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Requêtes SQL natives des acteurs et de la portée des lots, définies en un seul endroit : elles sont utilisées par les dépôts JPA
 * ET exécutées telles quelles, via JDBC, par les tests de base de données (Neon). Paramètres nommés : {@code :nom}.
 */
public final class RequetesSql {

    private RequetesSql() { }

    // ---- acteurs (table acteur, acteur_role, role ; evenement_trace de la partie A) ----
    public static final String ACTEUR_EST_ACTIF = "SELECT COALESCE(actif, TRUE) FROM acteur WHERE id = :id";
    public static final String ACTEUR_DEFINIR_ACTIF = "UPDATE acteur SET actif = :actif WHERE id = :id";
    public static final String ACTEURS_INACTIFS = "SELECT id FROM acteur WHERE actif = FALSE";
    public static final String ADMINS_ACTIFS =
            "SELECT COUNT(DISTINCT a.id) FROM acteur a "
                    + "JOIN acteur_role ar ON ar.acteur_id = a.id "
                    + "JOIN role r ON r.id = ar.role_id "
                    + "WHERE r.code = 'ADMIN' AND COALESCE(a.actif, TRUE)";
    public static final String EVENEMENTS_DE_L_ACTEUR = "SELECT COUNT(*) FROM evenement_trace WHERE acteur_id = :id";

    // ---- portée des lots (lot, evenement_trace : partie A ; livraison : partie B) ----
    public static final String LOTS_TRANSPORTEUR =
            "SELECT DISTINCT l.id FROM lot l JOIN evenement_trace e ON e.lot_id = l.id WHERE e.acteur_id = :id";
    public static final String LOTS_TRANSPORTEUR_AVEC_FABRIQUES =
            "SELECT DISTINCT l.id FROM lot l LEFT JOIN evenement_trace e ON e.lot_id = l.id "
                    + "WHERE e.acteur_id = :id OR l.etat_courant = 'FABRIQUE'";
    public static final String LOTS_CLIENT = "SELECT DISTINCT lot_id FROM livraison WHERE client_id = :id";
    public static final String LOTS_PAR_ETAT =
            "SELECT etat_courant, COUNT(*) FROM lot WHERE id IN (:ids) GROUP BY etat_courant";

    /** Requête JDBC (paramètres positionnels ?) et valeurs dans l'ordre. */
    public static final class Convertie {
        private final String sql;
        private final List<Object> valeurs;

        Convertie(String sql, List<Object> valeurs) {
            this.sql = sql;
            this.valeurs = valeurs;
        }

        public String getSql() { return sql; }
        public List<Object> getValeurs() { return valeurs; }
    }

    private static final Pattern PARAMETRE = Pattern.compile(":([A-Za-z_][A-Za-z0-9_]*)");

    /**
     * Convertit une requête à paramètres nommés en requête JDBC : {@code :id} devient {@code ?} ; un paramètre
     * de type collection ({@code IN (:ids)}) devient autant de {@code ?} que d'éléments.
     *
     * @throws IllegalArgumentException paramètre non fourni ou collection vide
     */
    public static Convertie convertir(String sqlNomme, Map<String, Object> parametres) {
        Matcher m = PARAMETRE.matcher(sqlNomme);
        StringBuilder sql = new StringBuilder();
        List<Object> valeurs = new ArrayList<>();
        while (m.find()) {
            String nom = m.group(1);
            if (!parametres.containsKey(nom)) throw new IllegalArgumentException("Paramètre non fourni : " + nom);
            Object v = parametres.get(nom);
            if (v instanceof Collection<?> c) {
                if (c.isEmpty()) throw new IllegalArgumentException("Collection vide pour le paramètre : " + nom);
                m.appendReplacement(sql, Matcher.quoteReplacement(String.join(", ", java.util.Collections.nCopies(c.size(), "?"))));
                valeurs.addAll(c);
            } else {
                m.appendReplacement(sql, "?");
                valeurs.add(v);
            }
        }
        m.appendTail(sql);
        return new Convertie(sql.toString(), valeurs);
    }
}
