package com.piyush.stockanalyzer.repository;

import com.piyush.stockanalyzer.entity.StockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockRepository
        extends JpaRepository<StockEntity, String> {
}
