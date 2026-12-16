package com.example.demo.elasticsearch.controller;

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

import com.example.demo.elasticsearch.document.ProductDocument;
import com.example.demo.elasticsearch.dto.ProductIndexRequest;
import com.example.demo.elasticsearch.dto.ProductSearchRequest;
import com.example.demo.elasticsearch.dto.ProductSearchResponse;
import com.example.demo.elasticsearch.service.ProductIndexService;
import com.example.demo.elasticsearch.service.ProductSearchService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductSearchController {

    private final ProductSearchService searchService;
    private final ProductIndexService indexService;

    @GetMapping("/search")
    public Page<ProductSearchResponse> search(
            ProductSearchRequest request,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ProductSearchResponse> result = searchService.search(request, pageable);
        return result;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String index(@RequestBody @Valid ProductIndexRequest request) {
        ProductDocument document = request.toDocument();

        indexService.index(document);

        String id = document.getId();
        return id;
    }
}