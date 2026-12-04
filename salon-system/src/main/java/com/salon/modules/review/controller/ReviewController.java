package com.salon.modules.review.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.annotation.RequireRole;
import com.salon.common.result.Result;
import com.salon.modules.review.entity.Review;
import com.salon.modules.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "评价接口")
@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "提交评价")
    @PostMapping
    public Result<Review> submit(@RequestBody Review review) {
        return Result.success(reviewService.submit(review));
    }

    @Operation(summary = "发型师回复评价")
    @RequireRole(roles = {1})
    @PutMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        reviewService.reply(id, body.get("reply"));
        return Result.success();
    }

    @Operation(summary = "按发型师查询评价列表")
    @GetMapping("/stylist/{stylistId}")
    public Result<Page<Review>> pageByStylist(
            @PathVariable Long stylistId,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.success(reviewService.pageByStylist(stylistId, page, size));
    }

    @Operation(summary = "评价详情")
    @GetMapping("/{id}")
    public Result<Review> detail(@PathVariable Long id) {
        return Result.success(reviewService.getById(id));
    }

    @Operation(summary = "我的评价列表")
    @GetMapping("/my")
    public Result<Page<Review>> my(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.success(reviewService.myReviews(page, size));
    }
}
