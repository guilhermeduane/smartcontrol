package com.sc.smartcontrol.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column; // Importante
import java.time.Instant;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    private String id;

    @Column(nullable = false)
    private boolean active;

    private Instant lastUpdated;

    public Device() {}

    public Device(String id, boolean active) {
        this.id = id;
        this.active = active;
        this.lastUpdated = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}