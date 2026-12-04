package com.salon.modules.search.service;

import com.salon.modules.search.document.PortfolioDoc;
import com.salon.modules.search.document.StylistDoc;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.service.StylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 全文检索服务
 */
@Service
public class SearchService {

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private StylistService stylistService;

    /**
     * 综合搜索（发型师 + 作品）
     */
    public Map<String, Object> search(String keyword, int page, int size) {
        Map<String, Object> result = new HashMap<>();
        result.put("stylists", searchStylists(keyword, page, size));
        result.put("portfolios", searchPortfolios(keyword, page, size));
        return result;
    }

    /**
     * 搜索发型师（function_score 文本匹配 × 业务权重）
     */
    public List<Map<String, Object>> searchStylists(String keyword, int page, int size) {
        // 构造 function_score 查询：multi_match + rating/orderCount 加权
        String queryJson = String.format("""
                {
                  "function_score": {
                    "query": {
                      "multi_match": {
                        "query": "%s",
                        "fields": ["realName^3", "title^2", "intro", "tags^2"]
                      }
                    },
                    "functions": [
                      {"field_value_factor": {"field": "rating", "modifier": "log1p", "factor": 0.5}},
                      {"field_value_factor": {"field": "orderCount", "modifier": "log1p", "factor": 0.3}}
                    ],
                    "score_mode": "sum",
                    "boost_mode": "multiply"
                  }
                }
                """, keyword.replace("\"", "\\\""));

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.withJson(new StringReader(queryJson)))
                .withPageable(PageRequest.of(page - 1, size))
                .withHighlightQuery(new HighlightQuery(
                        new Highlight(HighlightParameters.builder()
                                .withPreTags("<em class='hl'>")
                                .withPostTags("</em>")
                                .build(),
                        List.of(new HighlightField("realName"),
                                new HighlightField("title"),
                                new HighlightField("intro"))),
                        StylistDoc.class))
                .build();

        SearchHits<StylistDoc> hits = elasticsearchOperations.search(query, StylistDoc.class);
        List<Map<String, Object>> list = new ArrayList<>();
        hits.forEach(h -> {
            Map<String, Object> item = new HashMap<>();
            item.put("data", h.getContent());
            item.put("highlight", h.getHighlightFields());
            list.add(item);
        });
        return list;
    }

    /**
     * 搜索作品
     */
    public List<Map<String, Object>> searchPortfolios(String keyword, int page, int size) {
        String queryJson = String.format("""
                {
                  "function_score": {
                    "query": {
                      "multi_match": {
                        "query": "%s",
                        "fields": ["title^3", "description", "tags^2"]
                      }
                    },
                    "functions": [
                      {"field_value_factor": {"field": "likes", "modifier": "log1p", "factor": 0.5}}
                    ],
                    "score_mode": "sum",
                    "boost_mode": "multiply"
                  }
                }
                """, keyword.replace("\"", "\\\""));

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.withJson(new StringReader(queryJson)))
                .withPageable(PageRequest.of(page - 1, size))
                .withHighlightQuery(new HighlightQuery(
                        new Highlight(HighlightParameters.builder()
                                .withPreTags("<em class='hl'>")
                                .withPostTags("</em>")
                                .build(),
                        List.of(new HighlightField("title"),
                                new HighlightField("description"))),
                        PortfolioDoc.class))
                .build();

        SearchHits<PortfolioDoc> hits = elasticsearchOperations.search(query, PortfolioDoc.class);
        List<Map<String, Object>> list = new ArrayList<>();
        hits.forEach(h -> {
            Map<String, Object> item = new HashMap<>();
            item.put("data", h.getContent());
            item.put("highlight", h.getHighlightFields());
            list.add(item);
        });
        return list;
    }
}
