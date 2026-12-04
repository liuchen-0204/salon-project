package com.salon.modules.recommend.controller;

import com.salon.common.result.Result;
import com.salon.common.utils.UserContext;
import com.salon.modules.portfolio.entity.Portfolio;
import com.salon.modules.recommend.service.RecommendService;
import com.salon.modules.stylist.entity.Stylist;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "AI 智能推荐接口")
@RestController
@RequestMapping("/recommend")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;

    @Operation(summary = "推荐发型师（个性化）")
    @GetMapping("/stylists")
    public Result<List<Stylist>> recommendStylists(
            @RequestParam(defaultValue = "8") int limit) {
        return Result.success(recommendService.recommendStylists(limit));
    }

    @Operation(summary = "推荐作品（猜你喜欢）")
    @GetMapping("/portfolios")
    public Result<List<Portfolio>> recommendPortfolios(
            @RequestParam(defaultValue = "8") int limit) {
        return Result.success(recommendService.recommendPortfolios(limit));
    }

    @Operation(summary = "热门兜底推荐")
    @GetMapping("/hot")
    public Result<Map<String, Object>> hot() {
        return Result.success(recommendService.hot());
    }
}
