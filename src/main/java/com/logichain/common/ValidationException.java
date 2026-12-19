package com.logichain.common;

/** Donnée saisie invalide ou règle métier violée (message affichable à l'utilisateur). */
public class ValidationException extends LogiChainException {
    public ValidationException(String message) { super(message); }
}
