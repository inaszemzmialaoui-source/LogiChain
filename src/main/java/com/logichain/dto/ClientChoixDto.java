package com.logichain.dto;

public class ClientChoixDto {
    private final long id;
    private final String nom;
    private final String email;

    public ClientChoixDto(long id, String nom, String email) {
        this.id = id; this.nom = nom; this.email = email;
    }

    public long getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
}