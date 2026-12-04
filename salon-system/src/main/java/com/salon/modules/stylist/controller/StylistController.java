package com.salon.modules.stylist.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.result.Result;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.service.StylistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "发型师接口")
@RestController
@RequestMapping("/stylists")
public class StylistController {

    @Autowired
    private StylistService stylistService;

    @Operation(summary = "发型师分页列表")
    @GetMapping
    public Result<Page<Stylist>> page(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false, defaultValue = "rating") String sort) {
        return Result.success(stylistService.page(page, size, keyword, tag, sort));
    }

    @Operation(summary = "发型师详情")
    @GetMapping("/{id}")
    public Result<Stylist> detail(@PathVariable Long id) {
        return Result.success(stylistService.getById(id));
    }
}
