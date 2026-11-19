package com.logichain.dto;

import java.math.BigDecimal;

public class LotEnStockDto {
    private final long id;
    private final String numeroLot;
    private final String produitNom;
    private final BigDecimal quantiteDisponible;

    public LotEnStockDto(long id, String numeroLot, String produitNom, BigDecimal quantiteDisponible) {
        this.id = id; this.numeroLot = numeroLot; this.produitNom = produitNom;
        this.quantiteDisponible = quantiteDisponible;
    }

    public long getId() { return id; }
    public String getNumeroLot() { return numeroLot; }
    public String getProduitNom() { return produitNom; }
    public BigDecimal getQuantiteDisponible() { return quantiteDisponible; }
}