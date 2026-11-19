package com.logichain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CompositionLotId implements Serializable {

    @Column(name = "lot_parent_id")
    private Long lotParentId;

    @Column(name = "lot_composant_id")
    private Long lotComposantId;

    protected CompositionLotId() { }   // requis par JPA

    public CompositionLotId(Long lotParentId, Long lotComposantId) {
        this.lotParentId = lotParentId;
        this.lotComposantId = lotComposantId;
    }

    public Long getLotParentId() { return lotParentId; }
    public Long getLotComposantId() { return lotComposantId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompositionLotId autre)) return false;
        return Objects.equals(lotParentId, autre.lotParentId)
                && Objects.equals(lotComposantId, autre.lotComposantId);
    }

    @Override
    public int hashCode() { return Objects.hash(lotParentId, lotComposantId); }
}