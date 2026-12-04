package com.salon.modules.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.annotation.RequireRole;
import com.salon.common.exception.BusinessException;
import com.salon.common.result.Result;
import com.salon.common.result.ResultCode;
import com.salon.common.utils.UserContext;
import com.salon.modules.appointment.entity.Appointment;
import com.salon.modules.appointment.mapper.AppointmentMapper;
import com.salon.modules.portfolio.entity.Portfolio;
import com.salon.modules.portfolio.mapper.PortfolioMapper;
import com.salon.modules.review.entity.Review;
import com.salon.modules.review.mapper.ReviewMapper;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.mapper.StylistMapper;
import com.salon.modules.user.entity.User;
import com.salon.modules.user.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 管理员后台接口 —— 仅 role=2 可访问
 */
@Tag(name = "管理员后台接口")
@RestController
@RequestMapping("/admin")
@RequireRole(roles = {2})
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StylistMapper stylistMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private PortfolioMapper portfolioMapper;

    @Operation(summary = "仪表盘统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();

        // 总量
        long customerCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getRole, 0));
        long stylistUserCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getRole, 1));
        long stylistProfileCount = stylistMapper.selectCount(null);
        long totalAppointments = appointmentMapper.selectCount(null);

        // 今日营业额（已预约/服务中/已完成）
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        List<Appointment> todayAppts = appointmentMapper.selectList(
                new LambdaQueryWrapper<Appointment>()
                        .between(Appointment::getCreateTime, start, end)
                        .in(Appointment::getStatus, 1, 2, 3));
        BigDecimal todayRevenue = todayAppts.stream()
                .map(Appointment::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 各状态预约数量
        Map<String, Long> statusCount = new LinkedHashMap<>();
        for (int s = 0; s <= 5; s++) {
            Long c = appointmentMapper.selectCount(
                    new LambdaQueryWrapper<Appointment>().eq(Appointment::getStatus, s));
            statusCount.put(statusLabel(s), c);
        }

        data.put("customerCount", customerCount);
        data.put("stylistUserCount", stylistUserCount);
        data.put("stylistProfileCount", stylistProfileCount);
        data.put("totalAppointments", totalAppointments);
        data.put("todayRevenue", todayRevenue);
        data.put("todayAppointmentCount", todayAppts.size());
        data.put("statusCount", statusCount);

        return Result.success(data);
    }

    @Operation(summary = "发型师接单排行（Top N）")
    @GetMapping("/stylist-rank")
    public Result<List<Map<String, Object>>> stylistRank(
            @RequestParam(defaultValue = "10") Integer topN) {
        List<Stylist> all = stylistMapper.selectList(null);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Stylist s : all) {
            long cnt = appointmentMapper.selectCount(
                    new LambdaQueryWrapper<Appointment>()
                            .eq(Appointment::getStylistId, s.getId())
                            .in(Appointment::getStatus, 1, 2, 3));
            BigDecimal revenue = appointmentMapper.selectList(
                    new LambdaQueryWrapper<Appointment>()
                            .eq(Appointment::getStylistId, s.getId())
                            .in(Appointment::getStatus, 1, 2, 3))
                    .stream()
                    .map(Appointment::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("stylistId", s.getId());
            row.put("name", s.getRealName());
            row.put("title", s.getTitle());
            row.put("orderCount", cnt);
            row.put("revenue", revenue);
            rows.add(row);
        }
        rows.sort((a, b) -> Long.compare((Long) b.get("orderCount"), (Long) a.get("orderCount")));
        if (rows.size() > topN) rows = rows.subList(0, topN);
        return Result.success(rows);
    }

    @Operation(summary = "全量预约列表（管理员可查所有）")
    @GetMapping("/appointments")
    public Result<List<Appointment>> allAppointments(
            @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<Appointment>()
                .orderByDesc(Appointment::getCreateTime);
        if (status != null) wrapper.eq(Appointment::getStatus, status);
        return Result.success(appointmentMapper.selectList(wrapper));
    }

    @Operation(summary = "全量用户列表")
    @GetMapping("/users")
    public Result<List<User>> allUsers() {
        return Result.success(userMapper.selectList(
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime)));
    }

    @Operation(summary = "全量评价列表")
    @GetMapping("/reviews")
    public Result<List<Review>> allReviews() {
        return Result.success(reviewMapper.selectList(
                new LambdaQueryWrapper<Review>().orderByDesc(Review::getCreateTime)));
    }

    @Operation(summary = "删除评价")
    @DeleteMapping("/reviews/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评价不存在或已删除");
        }
        reviewMapper.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "全量作品列表（含发型师姓名）")
    @GetMapping("/portfolios")
    public Result<Page<Portfolio>> allPortfolios(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword) {
        Page<Portfolio> p = new Page<>(page, size);
        LambdaQueryWrapper<Portfolio> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            qw.like(Portfolio::getTitle, keyword)
                    .or().like(Portfolio::getTags, keyword);
        }
        qw.orderByDesc(Portfolio::getCreateTime);
        Page<Portfolio> result = portfolioMapper.selectPage(p, qw);

        // 回填发型师姓名
        List<Long> stylistIds = result.getRecords().stream()
                .map(Portfolio::getStylistId).filter(Objects::nonNull).distinct().toList();
        if (!stylistIds.isEmpty()) {
            Map<Long, String> nameMap = stylistMapper.selectBatchIds(stylistIds).stream()
                    .collect(java.util.stream.Collectors.toMap(Stylist::getId,
                            s -> s.getRealName() == null ? "" : s.getRealName()));
            result.getRecords().forEach(pf -> pf.setStylistName(nameMap.get(pf.getStylistId())));
        }
        return Result.success(result);
    }

    @Operation(summary = "下架作品（逻辑删除，顾客端不再展示）")
    @DeleteMapping("/portfolios/{id}")
    public Result<Void> deletePortfolio(@PathVariable Long id) {
        Portfolio portfolio = portfolioMapper.selectById(id);
        if (portfolio == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "作品不存在或已下架");
        }
        portfolioMapper.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "删除用户（逻辑删除，不可删除管理员与本人）")
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在或已删除");
        }
        if (user.getRole() != null && user.getRole() == 2) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "不允许删除管理员账号");
        }
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "不允许删除当前登录账号");
        }
        userMapper.deleteById(id);
        return Result.success();
    }

    private String statusLabel(int s) {
        return switch (s) {
            case 0 -> "待支付";
            case 1 -> "已预约";
            case 2 -> "服务中";
            case 3 -> "已完成";
            case 4 -> "已取消";
            case 5 -> "已退款";
            default -> "未知";
        };
    }
}
