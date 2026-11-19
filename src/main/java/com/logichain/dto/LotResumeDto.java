package com.logichain.dto;

import java.math.BigDecimal;

public class LotResumeDto {
    private final long id;
    private final String numeroLot;
    private final String produitNom;
    private final BigDecimal quantite;

    public LotResumeDto(long id, String numeroLot, String produitNom, BigDecimal quantite) {
        this.id = id; this.numeroLot = numeroLot; this.produitNom = produitNom; this.quantite = quantite;
    }

    public long getId() { return id; }
    public String getNumeroLot() { return numeroLot; }
    public String getProduitNom() { return produitNom; }
    public BigDecimal getQuantite() { return quantite; }
}