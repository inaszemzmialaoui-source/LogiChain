package com.logichain.dto;

import java.math.BigDecimal;

public class ComposantDto {
    private final long lotComposantId;
    private final String numeroLot;
    private final String produitNom;
    private final BigDecimal quantiteUtilisee;

    public ComposantDto(long lotComposantId, String numeroLot, String produitNom, BigDecimal quantiteUtilisee) {
        this.lotComposantId = lotComposantId; this.numeroLot = numeroLot;
        this.produitNom = produitNom; this.quantiteUtilisee = quantiteUtilisee;
    }

    public long getLotComposantId() { return lotComposantId; }
    public String getNumeroLot() { return numeroLot; }
    public String getProduitNom() { return produitNom; }
    public BigDecimal getQuantiteUtilisee() { return quantiteUtilisee; }
}