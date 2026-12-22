package com.cuisinecruise.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class SastojakReceptaId implements Serializable {

    @Column(name = "recept_id")
    private Long receptId;

    @Column(name = "namirnica_id")
    private Long namirnicaId;

    protected SastojakReceptaId() {
    }

    public SastojakReceptaId(Long receptId, Long namirnicaId) {
        this.receptId = receptId;
        this.namirnicaId = namirnicaId;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SastojakReceptaId drugi)) {
            return false;
        }
        return Objects.equals(receptId, drugi.receptId)
                && Objects.equals(namirnicaId, drugi.namirnicaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(receptId, namirnicaId);
    }
}
