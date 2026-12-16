package com.example.demo.elasticsearch.dto;


/**
 * 검색조건 
 */
public record ProductSearchRequest(
        String keyword,
        String category,
        String brand,
        Long minPrice,
        Long maxPrice) {
}