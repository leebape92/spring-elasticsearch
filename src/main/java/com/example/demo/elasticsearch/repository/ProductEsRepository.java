package com.example.demo.elasticsearch.repository;

import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.example.demo.elasticsearch.document.ProductDocument;

public interface ProductEsRepository extends ElasticsearchRepository<ProductDocument, String> {

		List<ProductDocument> findByCategory(String category);
}
