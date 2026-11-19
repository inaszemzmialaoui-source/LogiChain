package com.logichain.dto;

import java.math.BigDecimal;

public class LivraisonClientDto {
    private final String numeroLot;
    private final String produitNom;
    private final BigDecimal quantite;
    private final String dateLivraison;   // déjà formatée par la requête, peut être null
    private final boolean enRappel;

    public LivraisonClientDto(String numeroLot, String produitNom, BigDecimal quantite,
                              String dateLivraison, boolean enRappel) {
        this.numeroLot = numeroLot; this.produitNom = produitNom; this.quantite = quantite;
        this.dateLivraison = dateLivraison; this.enRappel = enRappel;
    }

    public String getNumeroLot() { return numeroLot; }
    public String getProduitNom() { return produitNom; }
    public BigDecimal getQuantite() { return quantite; }
    public String getDateLivraison() { return dateLivraison; }
    public boolean isEnRappel() { return enRappel; }
}