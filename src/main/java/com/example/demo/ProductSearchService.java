package com.example.demo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.json.JsonData;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final ElasticsearchOperations operations;
    private final ProductSearchRepository repository;

    // ===================== 검색 =====================

    public Page<ProductSearchResult> search(ProductSearchCondition cond, Pageable pageable) {
        NativeQuery nativeQuery = createNativeQuery(cond, pageable);

        SearchHits<ProductDocument> hits = operations.search(nativeQuery, ProductDocument.class);

        List<ProductSearchResult> content = hits.getSearchHits().stream()
                .map(this::toResult)
                .toList();

        Page<ProductSearchResult> page = new PageImpl<>(content, pageable, hits.getTotalHits());
        return page;
    }

    // ===================== 쿼리 조립 =====================

    private NativeQuery createNativeQuery(ProductSearchCondition cond, Pageable pageable) {
        Query keywordQuery = createKeywordQuery(cond.keyword());
        List<Query> filterQueries = createFilterQueries(cond);
        HighlightQuery highlightQuery = createHighlightQuery();

        BoolQuery boolQuery = BoolQuery.of(b -> b
                .must(keywordQuery)
                .filter(filterQueries));

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(boolQuery._toQuery())
                .withHighlightQuery(highlightQuery)
                .withPageable(pageable)
                .build();
        return nativeQuery;
    }

    /** 검색어가 있으면 name/description 검색, 없으면 전체 조회 */
    private Query createKeywordQuery(String keyword) {
        Query query;

        if (StringUtils.hasText(keyword)) {
            query = MultiMatchQuery.of(m -> m
                    .query(keyword)
                    .fields("name^3", "description")
                    .fuzziness("AUTO"))
                    ._toQuery();
        } else {
            query = MatchAllQuery.of(m -> m)._toQuery();
        }

        return query;
    }

    /** 입력된 조건만 골라서 filter 목록으로 만든다 */
    private List<Query> createFilterQueries(ProductSearchCondition cond) {
        List<Query> filters = new ArrayList<>();

        if (StringUtils.hasText(cond.category())) {
            filters.add(createTermQuery("category", cond.category()));
        }
        if (StringUtils.hasText(cond.brand())) {
            filters.add(createTermQuery("brand", cond.brand()));
        }
        if (cond.minPrice() != null || cond.maxPrice() != null) {
            filters.add(createPriceRangeQuery(cond.minPrice(), cond.maxPrice()));
        }

        return filters;
    }

    private Query createTermQuery(String field, String value) {
        Query query = TermQuery.of(t -> t
                .field(field)
                .value(value))
                ._toQuery();
        return query;
    }

    private Query createPriceRangeQuery(Long minPrice, Long maxPrice) {
        Query query = RangeQuery.of(r -> {
            r.field("price");
            if (minPrice != null) {
                r.gte(JsonData.of(minPrice));
            }
            if (maxPrice != null) {
                r.lte(JsonData.of(maxPrice));
            }
            return r;
        })._toQuery();
        return query;
    }

    private HighlightQuery createHighlightQuery() {
        HighlightParameters parameters = HighlightParameters.builder()
                .withPreTags("<em>")
                .withPostTags("</em>")
                .build();

        Highlight highlight = new Highlight(parameters, List.of(new HighlightField("name")));

        HighlightQuery highlightQuery = new HighlightQuery(highlight, ProductDocument.class);
        return highlightQuery;
    }

    // ===================== 결과 변환 =====================

    private ProductSearchResult toResult(SearchHit<ProductDocument> hit) {
        ProductDocument doc = hit.getContent();
        String highlightedName = extractHighlightedName(hit, doc);

        ProductSearchResult result = new ProductSearchResult(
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

    // ===================== 색인 / 삭제 =====================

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