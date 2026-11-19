package com.logichain.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "incident")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lot_id", nullable = false)
    private Long lotId;

    @Column(name = "declarant_id", nullable = false)
    private Long declarantId;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutIncident statut;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private OffsetDateTime dateCreation;

    protected Incident() { }   // requis par JPA

    public Incident(Long lotId, Long declarantId, String description) {
        this.lotId = lotId;
        this.declarantId = declarantId;
        this.description = description;
        this.statut = StatutIncident.OUVERT;
    }

    @PrePersist
    void avantInsertion() {
        if (dateCreation == null) dateCreation = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Long getLotId() { return lotId; }
    public Long getDeclarantId() { return declarantId; }
    public String getDescription() { return description; }
    public StatutIncident getStatut() { return statut; }
    public OffsetDateTime getDateCreation() { return dateCreation; }
}