package com.example.demo.elasticsearch.dto;


/**
 * 검색결과 
 */
public record ProductSearchResponse(
        String id,
        String name,
        String category,
        String brand,
        Long price,
        String highlightedName,
        float score) {
}