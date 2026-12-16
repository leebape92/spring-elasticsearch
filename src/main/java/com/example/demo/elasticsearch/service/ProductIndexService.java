package com.example.demo.elasticsearch.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.elasticsearch.document.ProductDocument;
import com.example.demo.elasticsearch.repository.ProductEsRepository;

import lombok.RequiredArgsConstructor;

/**
 * 상품 문서 색인 / 삭제
 */
@Service
@RequiredArgsConstructor
public class ProductIndexService {

    private final ProductEsRepository repository;

    public void index(ProductDocument doc) {
        repository.save(doc);
    }

    /** 대량 색인: 건건이 save()하지 말고 묶어서 */
    public void bulkIndex(List<ProductDocument> docs) {
        repository.saveAll(docs);
    }

    public void delete(String id) {
        repository.deleteById(id);
    }
}
