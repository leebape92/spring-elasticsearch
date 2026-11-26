package com.example.demo;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductIndexRequest(
        @NotBlank String name,
        String description,
        @NotBlank String category,
        @NotBlank String brand,
        @NotNull @PositiveOrZero Long price) {

    public ProductDocument toDocument() {
        String id = UUID.randomUUID().toString();

        ProductDocument document = new ProductDocument(
                id, name, description, category, brand, price);
        return document;
    }
}