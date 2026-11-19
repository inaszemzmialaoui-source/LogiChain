package com.logichain.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "composition_lot")
public class CompositionLot {

    @EmbeddedId
    private CompositionLotId id;

    @Column(name = "quantite_utilisee", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteUtilisee;

    protected CompositionLot() { }   // requis par JPA

    public CompositionLot(Long lotParentId, Long lotComposantId, BigDecimal quantiteUtilisee) {
        this.id = new CompositionLotId(lotParentId, lotComposantId);
        this.quantiteUtilisee = quantiteUtilisee;
    }

    public CompositionLotId getId() { return id; }
    public BigDecimal getQuantiteUtilisee() { return quantiteUtilisee; }
}