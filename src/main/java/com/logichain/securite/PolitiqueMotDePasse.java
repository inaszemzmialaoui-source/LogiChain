package com.logichain.securite;

import com.logichain.common.ValidationException;

/** Règles de qualité appliquées aux mots de passe créés ou réinitialisés depuis l'application. */
public final class PolitiqueMotDePasse {

    public static final int LONGUEUR_MIN = 8;
    public static final int LONGUEUR_MAX = 128;

    private PolitiqueMotDePasse() { }

    public static void valider(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN) {
            throw new ValidationException("Le mot de passe doit contenir au moins " + LONGUEUR_MIN + " caractères.");
        }
        if (motDePasse.length() > LONGUEUR_MAX) {
            throw new ValidationException("Le mot de passe ne doit pas dépasser " + LONGUEUR_MAX + " caractères.");
        }
        boolean lettre = motDePasse.chars().anyMatch(Character::isLetter);
        boolean chiffre = motDePasse.chars().anyMatch(Character::isDigit);
        if (!lettre || !chiffre) {
            throw new ValidationException("Le mot de passe doit contenir au moins une lettre et un chiffre.");
        }
    }
}
