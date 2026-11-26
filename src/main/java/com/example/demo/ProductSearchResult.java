package com.example.demo;

public record ProductSearchResult(
        String id,
        String name,
        String category,
        String brand,
        Long price,
        String highlightedName,
        float score) {
}