package com.logichain.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "lot")
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 50)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @Column(name = "quantite", nullable = false)
    private int quantite;

    @Column(name = "date_fabrication", nullable = false)
    private LocalDate dateFabrication;

    @Enumerated(EnumType.STRING)
    @Column(name = "etat_courant", nullable = false, length = 20)
    private EtatLot etatCourant = EtatLot.FABRIQUE;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Lot() {
    }

    public Lot(String numero, Produit produit, int quantite,
               LocalDate dateFabrication) {
        this.numero = numero;
        this.produit = produit;
        this.quantite = quantite;
        this.dateFabrication = dateFabrication;
        this.etatCourant = EtatLot.FABRIQUE;
    }

    public Long getId() { return id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public LocalDate getDateFabrication() { return dateFabrication; }
    public void setDateFabrication(LocalDate dateFabrication) {
        this.dateFabrication = dateFabrication;
    }

    public EtatLot getEtatCourant() { return etatCourant; }
    public void setEtatCourant(EtatLot etatCourant) {
        this.etatCourant = etatCourant;
    }

    public Long getVersion() { return version; }
}