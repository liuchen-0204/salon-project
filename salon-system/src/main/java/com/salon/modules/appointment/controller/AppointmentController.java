package com.salon.modules.appointment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.annotation.RequireRole;
import com.salon.common.result.Result;
import com.salon.common.utils.UserContext;
import com.salon.modules.appointment.dto.AppointmentCreateDTO;
import com.salon.modules.appointment.entity.Appointment;
import com.salon.modules.appointment.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "预约订单接口")
@RestController
@RequestMapping("/appointments")
@RequireRole(roles = {0, 1, 2}) // 任何已登录角色均可访问预约模块
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Operation(summary = "创建预约")
    @PostMapping
    public Result<Appointment> create(@Valid @RequestBody AppointmentCreateDTO dto) {
        return Result.success(appointmentService.create(dto));
    }

    @Operation(summary = "支付预约")
    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        appointmentService.pay(id);
        return Result.success();
    }

    @Operation(summary = "取消预约")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        appointmentService.cancel(id, reason);
        return Result.success();
    }

    @Operation(summary = "发型师确认到店 → 服务中")
    @PutMapping("/{id}/confirm")
    @RequireRole(roles = {1})
    public Result<Void> confirm(@PathVariable Long id) {
        appointmentService.confirm(id);
        return Result.success();
    }

    @Operation(summary = "发型师完成服务")
    @PutMapping("/{id}/complete")
    @RequireRole(roles = {1})
    public Result<Void> complete(@PathVariable Long id) {
        appointmentService.complete(id);
        return Result.success();
    }

    @Operation(summary = "我的预约列表（当前登录用户作为顾客）")
    @GetMapping("/my")
    public Result<Page<Appointment>> my(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.success(appointmentService.myAppointments(page, size));
    }

    @Operation(summary = "发型师工作台：我被预约的订单")
    @GetMapping("/stylist")
    @RequireRole(roles = {1})
    public Result<Page<Appointment>> stylistList(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        return Result.success(appointmentService.stylistAppointments(page, size, status));
    }

    @Operation(summary = "预约详情")
    @GetMapping("/{id}")
    public Result<Appointment> detail(@PathVariable Long id) {
        return Result.success(appointmentService.getById(id));
    }
}
