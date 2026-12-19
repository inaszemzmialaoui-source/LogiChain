package com.logichain.securite;

import java.util.Set;

/** Entrée du menu d'accueil / de navigation (POJO : lisible par EL dans les JSP). */
public class ItemMenu {

    private final String libelle;
    private final String url;
    private final Set<String> roles;   // vide = tout acteur connecté
    private final String icone;

    public ItemMenu(String libelle, String url, Set<String> roles, String icone) {
        this.libelle = libelle;
        this.url = url;
        this.roles = roles;
        this.icone = icone;
    }

    public String getLibelle() { return libelle; }
    public String getUrl() { return url; }
    public Set<String> getRoles() { return roles; }
    public String getIcone() { return icone; }
}
