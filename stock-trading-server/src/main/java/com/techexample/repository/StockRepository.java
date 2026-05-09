package com.techexample.repository;

import com.techexample.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {
    public Stock findByStockSymbol(String stockSymbol);
}
