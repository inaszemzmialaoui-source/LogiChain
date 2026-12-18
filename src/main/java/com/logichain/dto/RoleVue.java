package com.logichain.dto;

/** Rôle prêt à afficher (JSP). */
public class RoleVue {
    private final String code;
    private final String libelle;

    public RoleVue(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public String getCode() { return code; }
    public String getLibelle() { return libelle; }
}
