package com.logichain.dto;

import java.util.List;

/** Acteur prêt à afficher (JSP) : ne contient jamais le haché du mot de passe. */
public class ActeurVue {
    private final Long id;
    private final String nom;
    private final String email;
    private final String organisation;
    private final List<RoleVue> roles;
    private final boolean actif;

    public ActeurVue(Long id, String nom, String email, String organisation, List<RoleVue> roles, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.organisation = organisation;
        this.roles = roles;
        this.actif = actif;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getOrganisation() { return organisation; }
    public List<RoleVue> getRoles() { return roles; }
    public boolean isActif() { return actif; }

    public boolean possede(String code) {
        return roles.stream().anyMatch(r -> r.getCode().equals(code));
    }
}
