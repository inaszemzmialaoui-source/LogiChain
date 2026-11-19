package com.logichain.dto;

import java.util.ArrayList;
import java.util.List;

public class ClientImpacteDto {
    private final long clientId;
    private final String nom;
    private final String email;
    private final List<LigneRappelDto> livraisons = new ArrayList<>();

    public ClientImpacteDto(long clientId, String nom, String email) {
        this.clientId = clientId; this.nom = nom; this.email = email;
    }

    public void ajouter(LigneRappelDto ligne) { livraisons.add(ligne); }

    public long getClientId() { return clientId; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public List<LigneRappelDto> getLivraisons() { return livraisons; }
}