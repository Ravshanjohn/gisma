package com.app.backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;

/**
 * Abstract base entity — all domain objects share id, createdAt, updatedAt.
 * Demonstrates INHERITANCE: User, Exercise, and Token all extend this class.
 */
public abstract class BaseEntity {

    private String id;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    protected BaseEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    /** Subclasses describe themselves for logging. */
    public abstract String describe();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + "}";
    }
}
