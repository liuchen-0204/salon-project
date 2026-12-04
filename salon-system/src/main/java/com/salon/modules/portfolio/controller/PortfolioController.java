package com.salon.modules.portfolio.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.annotation.RequireRole;
import com.salon.common.result.Result;
import com.salon.modules.portfolio.entity.Portfolio;
import com.salon.modules.portfolio.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "作品接口")
@RestController
public class PortfolioController {

    @Autowired
    private PortfolioService portfolioService;

    // ===================== 公开接口（顾客端可访问） =====================

    @Operation(summary = "作品分页列表")
    @GetMapping("/portfolios")
    public Result<Page<Portfolio>> page(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long stylistId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String keyword) {
        return Result.success(portfolioService.page(page, size, stylistId, tag, keyword));
    }

    @Operation(summary = "作品详情")
    @GetMapping("/portfolios/{id}")
    public Result<Portfolio> detail(@PathVariable Long id) {
        return Result.success(portfolioService.getById(id));
    }

    @Operation(summary = "点赞作品")
    @PostMapping("/portfolios/{id}/like")
    public Result<Void> like(@PathVariable Long id) {
        portfolioService.like(id);
        return Result.success();
    }

    // ===================== 发型师私有接口（需登录+发型师角色） =====================

    @Operation(summary = "发型师上传作品")
    @RequireRole(roles = {1})
    @PostMapping("/my/portfolios")
    public Result<Void> save(@RequestBody Portfolio portfolio) {
        portfolioService.save(portfolio);
        return Result.success();
    }

    @Operation(summary = "发型师查看自己的作品")
    @RequireRole(roles = {1})
    @GetMapping("/my/portfolios")
    public Result<Page<Portfolio>> mine(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "20") Long size) {
        return Result.success(portfolioService.myPage(page, size));
    }

    @Operation(summary = "发型师编辑自己的作品")
    @RequireRole(roles = {1})
    @PutMapping("/my/portfolios/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Portfolio portfolio) {
        portfolioService.update(id, portfolio);
        return Result.success();
    }

    @Operation(summary = "发型师删除自己的作品")
    @RequireRole(roles = {1})
    @DeleteMapping("/my/portfolios/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        portfolioService.delete(id);
        return Result.success();
    }
}
