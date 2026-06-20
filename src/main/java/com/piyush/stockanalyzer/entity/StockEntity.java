package com.piyush.stockanalyzer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "stocks")
public class StockEntity {

    @Id
    @Column(name = "symbol", length = 30, nullable = false)
    private String symbol;

    @Column(name = "active")
    private Boolean active;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected StockEntity() {
    }

    public StockEntity(
            String symbol
    ) {
        this.symbol = symbol;
        this.active = true;
    }

    @PrePersist
    void prePersist() {
        if (active == null) {
            active = true;
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public String getSymbol() {
        return symbol;
    }

    public Boolean getActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
