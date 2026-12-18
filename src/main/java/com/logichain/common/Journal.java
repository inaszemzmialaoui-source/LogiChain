package com.logichain.common;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Journalisation commune (java.util.logging, intégré à WildFly).
 * Les valeurs fournies par l'utilisateur sont neutralisées contre l'injection de lignes de log.
 */
public final class Journal {

    private static final Logger AUDIT = Logger.getLogger("com.logichain.audit");
    private final Logger logger;

    private Journal(Logger logger) { this.logger = logger; }

    public static Journal de(Class<?> classe) { return new Journal(Logger.getLogger(classe.getName())); }

    public void info(String message) { logger.log(Level.INFO, nettoyer(message)); }

    public void avertissement(String message) { logger.log(Level.WARNING, nettoyer(message)); }

    public void erreur(String message, Throwable cause) { logger.log(Level.SEVERE, nettoyer(message), cause); }

    /** Trace d'audit de sécurité : événement, acteur (email ou id) et détails. */
    public static void audit(String evenement, String acteur, String details) {
        AUDIT.log(Level.INFO, "AUDIT evenement=" + nettoyer(evenement)
                + " acteur=" + nettoyer(acteur) + " details=" + nettoyer(details));
    }

    static String nettoyer(String valeur) {
        if (valeur == null) return "-";
        StringBuilder sb = new StringBuilder(valeur.length());
        for (int i = 0; i < valeur.length() && i < 300; i++) {
            char c = valeur.charAt(i);
            sb.append(Character.isISOControl(c) ? '_' : c);
        }
        return sb.toString();
    }

    /** Nom du logger d'audit (pour brancher un handler dédié ou dans les tests). */
    public static Logger loggerAudit() { return AUDIT; }
}
