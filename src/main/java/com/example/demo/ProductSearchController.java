package com.example.demo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductSearchController {

    private final ProductSearchService service;

    @GetMapping("/search")
    public Page<ProductSearchResult> search(
            ProductSearchCondition condition,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ProductSearchResult> result = service.search(condition, pageable);
        return result;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String index(@RequestBody @Valid ProductIndexRequest request) {
        ProductDocument document = request.toDocument();

        service.index(document);

        String id = document.getId();
        return id;
    }
}