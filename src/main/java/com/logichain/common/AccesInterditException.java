package com.logichain.common;

/** L'utilisateur est connecté mais n'a pas le droit d'effectuer l'action (HTTP 403). */
public class AccesInterditException extends LogiChainException {
    public AccesInterditException(String message) { super(message); }
}
