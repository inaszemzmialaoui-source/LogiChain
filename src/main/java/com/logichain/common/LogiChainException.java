package com.logichain.common;

/** Exception de base des erreurs métier de l'application (non vérifiée : provoque un rollback JTA). */
public class LogiChainException extends RuntimeException {
    public LogiChainException(String message) { super(message); }
    public LogiChainException(String message, Throwable cause) { super(message, cause); }
}
