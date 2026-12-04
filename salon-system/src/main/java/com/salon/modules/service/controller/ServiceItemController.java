package com.salon.modules.service.controller;

import com.salon.common.result.Result;
import com.salon.modules.service.entity.Category;
import com.salon.modules.service.entity.ServiceItem;
import com.salon.modules.service.service.CategoryService;
import com.salon.modules.service.service.ServiceItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "服务项目接口")
@RestController
@RequestMapping("/services")
public class ServiceItemController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ServiceItemService serviceItemService;

    @Operation(summary = "服务分类列表")
    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.success(categoryService.list());
    }

    @Operation(summary = "服务项目列表")
    @GetMapping
    public Result<List<ServiceItem>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return Result.success(serviceItemService.list(categoryId, keyword));
    }

    @Operation(summary = "服务详情")
    @GetMapping("/{id}")
    public Result<ServiceItem> detail(@PathVariable Long id) {
        return Result.success(serviceItemService.getById(id));
    }
}
