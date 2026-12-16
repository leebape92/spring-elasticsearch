package com.example.demo.elasticsearch.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import com.example.demo.elasticsearch.document.ProductDocument;
import com.example.demo.elasticsearch.dto.ProductSearchRequest;
import com.example.demo.elasticsearch.dto.ProductSearchResponse;
import com.example.demo.elasticsearch.query.ProductSearchQueryFactory;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final ElasticsearchOperations operations;
    private final ProductSearchQueryFactory queryFactory;

    // ===================== 검색 =====================

    public Page<ProductSearchResponse> search(ProductSearchRequest cond, Pageable pageable) {
        NativeQuery nativeQuery = queryFactory.createNativeQuery(cond, pageable);

        SearchHits<ProductDocument> hits = operations.search(nativeQuery, ProductDocument.class);

        List<ProductSearchResponse> content = hits.getSearchHits().stream()
                .map(this::toResult)
                .toList();

        Page<ProductSearchResponse> page = new PageImpl<>(content, pageable, hits.getTotalHits());
        return page;
    }

    // ===================== 결과 변환 =====================

    private ProductSearchResponse toResult(SearchHit<ProductDocument> hit) {
        ProductDocument doc = hit.getContent();
        String highlightedName = extractHighlightedName(hit, doc);

        ProductSearchResponse result = new ProductSearchResponse(
                doc.getId(),
                doc.getName(),
                doc.getCategory(),
                doc.getBrand(),
                doc.getPrice(),
                highlightedName,
                hit.getScore());
        return result;
    }

    /** 하이라이트 결과가 없으면 원래 이름을 그대로 사용 */
    private String extractHighlightedName(SearchHit<ProductDocument> hit, ProductDocument doc) {
        List<String> highlights = hit.getHighlightField("name");

        String highlightedName;
        if (highlights.isEmpty()) {
            highlightedName = doc.getName();
        } else {
            highlightedName = highlights.get(0);
        }

        return highlightedName;
    }
}
