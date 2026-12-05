
package com.logichain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "evenement_trace")
public class EvenementTrace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_etat", length = 20)
    private EtatLot ancienEtat;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouvel_etat", nullable = false, length = 20)
    private EtatLot nouvelEtat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acteur_id", nullable = false)
    private Acteur acteur;

    @Column(name = "date_evenement", nullable = false)
    private LocalDateTime dateEvenement;

    @Column(name = "evenement_corrige")
    private Long evenementCorrige;

    // Mapping PostgreSQL JSONB
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "details", columnDefinition = "jsonb")
    private String details;

    public EvenementTrace() {
    }

    public Long getId() {
        return id;
    }

    public Lot getLot() {
        return lot;
    }

    public void setLot(Lot lot) {
        this.lot = lot;
    }

    public EtatLot getAncienEtat() {
        return ancienEtat;
    }

    public void setAncienEtat(EtatLot ancienEtat) {
        this.ancienEtat = ancienEtat;
    }

    public EtatLot getNouvelEtat() {
        return nouvelEtat;
    }

    public void setNouvelEtat(EtatLot nouvelEtat) {
        this.nouvelEtat = nouvelEtat;
    }

    public Acteur getActeur() {
        return acteur;
    }

    public void setActeur(Acteur acteur) {
        this.acteur = acteur;
    }

    public LocalDateTime getDateEvenement() {
        return dateEvenement;
    }

    public void setDateEvenement(LocalDateTime dateEvenement) {
        this.dateEvenement = dateEvenement;
    }

    public Long getEvenementCorrige() {
        return evenementCorrige;
    }

    public void setEvenementCorrige(Long evenementCorrige) {
        this.evenementCorrige = evenementCorrige;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
