package com.example.demo;

public record ProductSearchCondition(
        String keyword,
        String category,
        String brand,
        Long minPrice,
        Long maxPrice) {
}