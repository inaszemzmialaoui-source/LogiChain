package com.logichain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "livraison")
public class Livraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lot_id", nullable = false)
    private Long lotId;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal quantite;

    @Column(name = "date_livraison")
    private OffsetDateTime dateLivraison;

    protected Livraison() { }   // requis par JPA

    public Livraison(Long lotId, Long clientId, BigDecimal quantite, OffsetDateTime dateLivraison) {
        this.lotId = lotId;
        this.clientId = clientId;
        this.quantite = quantite;
        this.dateLivraison = dateLivraison;
    }

    public Long getId() { return id; }
    public Long getLotId() { return lotId; }
    public Long getClientId() { return clientId; }
    public BigDecimal getQuantite() { return quantite; }
    public OffsetDateTime getDateLivraison() { return dateLivraison; }
}