package com.salon.modules.schedule.controller;

import com.salon.common.result.Result;
import com.salon.modules.schedule.entity.Schedule;
import com.salon.modules.schedule.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "排期接口")
@RestController
@RequestMapping("/schedules")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Operation(summary = "查询发型师某日可预约时段")
    @GetMapping
    public Result<List<Schedule>> list(
            @RequestParam Long stylistId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(scheduleService.listByStylistAndDate(stylistId, date));
    }
}
