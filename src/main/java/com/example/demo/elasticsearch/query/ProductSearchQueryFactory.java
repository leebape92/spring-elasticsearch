package com.example.demo.elasticsearch.query;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.example.demo.elasticsearch.document.ProductDocument;
import com.example.demo.elasticsearch.dto.ProductSearchRequest;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.json.JsonData;

/**
 * 상품 검색 쿼리 조립
 */
@Component
public class ProductSearchQueryFactory {

    public NativeQuery createNativeQuery(ProductSearchRequest cond, Pageable pageable) {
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
    private List<Query> createFilterQueries(ProductSearchRequest cond) {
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
}
