package com.logichain.securite;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Codes de rôles de LogiChain (identiques à la colonne role.code). */
public final class Roles {

    public static final String FOURNISSEUR = "FOURNISSEUR";
    public static final String TRANSPORTEUR = "TRANSPORTEUR";
    public static final String ENTREPOT = "ENTREPOT";
    public static final String CLIENT = "CLIENT";
    public static final String GESTIONNAIRE = "GESTIONNAIRE";
    public static final String ADMIN = "ADMIN";

    public static final List<String> TOUS =
            List.of(FOURNISSEUR, TRANSPORTEUR, ENTREPOT, CLIENT, GESTIONNAIRE, ADMIN);

    /** Ordre servant à choisir le rôle « principal » d'un acteur qui en possède plusieurs. */
    public static final List<String> PRIORITE =
            List.of(ADMIN, GESTIONNAIRE, FOURNISSEUR, TRANSPORTEUR, ENTREPOT, CLIENT);

    private static final Map<String, String> LIBELLES = Map.of(
            FOURNISSEUR, "Fournisseur", TRANSPORTEUR, "Transporteur", ENTREPOT, "Entrepôt",
            CLIENT, "Client", GESTIONNAIRE, "Gestionnaire", ADMIN, "Administrateur");

    private Roles() { }

    public static String normaliser(String code) {
        return code == null ? null : code.trim().toUpperCase(Locale.ROOT);
    }

    public static boolean estValide(String code) { return TOUS.contains(normaliser(code)); }

    public static String libelle(String code) {
        return LIBELLES.getOrDefault(normaliser(code), code == null ? "" : code);
    }

    /** Rôle de plus haute priorité parmi ceux fournis, ou null s'il n'y en a aucun. */
    public static String principal(Collection<String> codes) {
        if (codes == null) return null;
        for (String p : PRIORITE) {
            if (codes.contains(p)) return p;
        }
        return null;
    }
}
