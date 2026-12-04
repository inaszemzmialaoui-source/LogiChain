
package com.logichain.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "acteur")
public class Acteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false, length = 120)
    private String nom;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "mot_de_passe", nullable = false, length = 255)
    private String motDePasse;

    @Column(name = "organisation", length = 120)
    private String organisation;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "acteur_role",
            joinColumns = @JoinColumn(name = "acteur_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    public Acteur() {
    }

    public Acteur(String nom, String email, String motDePasse,
                  String organisation) {
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.organisation = organisation;
    }

    public Long getId() { return id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getOrganisation() { return organisation; }
    public void setOrganisation(String organisation) {
        this.organisation = organisation;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public boolean possedeRole(String code) {
        return roles.stream()
                .anyMatch(role -> role.getCode().equals(code));
    }
}
