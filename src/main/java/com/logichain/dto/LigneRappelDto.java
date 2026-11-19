package com.logichain.dto;

import java.math.BigDecimal;

public class LigneRappelDto {
    private final long clientId;
    private final String nomClient;
    private final String emailClient;
    private final long lotId;
    private final String numeroLot;
    private final String produitNom;
    private final BigDecimal quantite;
    private final String dateLivraison;   // déjà formatée par la requête

    public LigneRappelDto(long clientId, String nomClient, String emailClient, long lotId,
                          String numeroLot, String produitNom, BigDecimal quantite, String dateLivraison) {
        this.clientId = clientId; this.nomClient = nomClient; this.emailClient = emailClient;
        this.lotId = lotId; this.numeroLot = numeroLot; this.produitNom = produitNom;
        this.quantite = quantite; this.dateLivraison = dateLivraison;
    }

    public long getClientId() { return clientId; }
    public String getNomClient() { return nomClient; }
    public String getEmailClient() { return emailClient; }
    public long getLotId() { return lotId; }
    public String getNumeroLot() { return numeroLot; }
    public String getProduitNom() { return produitNom; }
    public BigDecimal getQuantite() { return quantite; }
    public String getDateLivraison() { return dateLivraison; }
}