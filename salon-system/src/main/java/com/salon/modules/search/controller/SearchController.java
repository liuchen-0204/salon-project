package com.salon.modules.search.controller;

import com.salon.common.result.Result;
import com.salon.modules.search.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "全文检索接口（Elasticsearch）")
@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @Operation(summary = "综合搜索（发型师 + 作品）")
    @GetMapping
    public Result<Map<String, Object>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(searchService.search(keyword, page, size));
    }

    @Operation(summary = "搜索发型师")
    @GetMapping("/stylists")
    public Result<List<Map<String, Object>>> searchStylists(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(searchService.searchStylists(keyword, page, size));
    }

    @Operation(summary = "搜索作品")
    @GetMapping("/portfolios")
    public Result<List<Map<String, Object>>> searchPortfolios(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(searchService.searchPortfolios(keyword, page, size));
    }
}
