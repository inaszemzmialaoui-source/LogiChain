package com.logichain.dto;

public class LotChoixDto {
    private final long id;
    private final String numeroLot;
    private final String produitNom;

    public LotChoixDto(long id, String numeroLot, String produitNom) {
        this.id = id; this.numeroLot = numeroLot; this.produitNom = produitNom;
    }

    public long getId() { return id; }
    public String getNumeroLot() { return numeroLot; }
    public String getProduitNom() { return produitNom; }
}