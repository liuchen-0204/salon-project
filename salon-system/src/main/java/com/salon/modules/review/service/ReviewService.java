package com.salon.modules.review.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.exception.BusinessException;
import com.salon.common.result.ResultCode;
import com.salon.common.utils.UserContext;
import com.salon.modules.appointment.entity.Appointment;
import com.salon.modules.appointment.mapper.AppointmentMapper;
import com.salon.modules.appointment.service.AppointmentService;
import com.salon.modules.review.entity.Review;
import com.salon.modules.review.mapper.ReviewMapper;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.mapper.StylistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private StylistMapper stylistMapper;

    /**
     * 提交评价
     * 仅允许对已完成（status=3）且属于自己的预约评价，且每个预约仅能评价一次
     */
    public Review submit(Review review) {
        Long userId = UserContext.getUserId();
        Appointment appt = appointmentService.getById(review.getAppointmentId());

        // 校验预约归属
        if (!appt.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能评价自己的预约");
        }
        // 校验预约状态
        if (appt.getStatus() == null || appt.getStatus() != 3) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR.getCode(), "仅已完成的预约可评价");
        }
        // 校验是否已评价
        Long exist = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>().eq(Review::getAppointmentId, review.getAppointmentId()));
        if (exist > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该预约已评价，请勿重复提交");
        }
        // 评分范围
        if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "评分需在 1-5 星之间");
        }

        review.setUserId(userId);
        review.setStylistId(appt.getStylistId());
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        reviewMapper.insert(review);
        return review;
    }

    /**
     * 发型师回复评价（仅该评价所属发型师本人可回复）
     */
    public void reply(Long id, String reply) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评价不存在");
        }

        Long userId = UserContext.getUserId();
        Stylist stylist = stylistMapper.selectOne(
                new LambdaQueryWrapper<Stylist>().eq(Stylist::getUserId, userId));
        if (stylist == null || !stylist.getId().equals(review.getStylistId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能回复自己的顾客评价");
        }
        if (reply == null || reply.trim().isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "回复内容不能为空");
        }

        review.setReply(reply.trim());
        review.setUpdateTime(LocalDateTime.now());
        reviewMapper.updateById(review);
    }

    /**
     * 按发型师分页查询评价（回填关联订单号）
     */
    public Page<Review> pageByStylist(Long stylistId, Long page, Long size) {
        Page<Review> p = new Page<>(page, size);
        LambdaQueryWrapper<Review> qw = new LambdaQueryWrapper<>();
        if (stylistId != null) {
            qw.eq(Review::getStylistId, stylistId);
        }
        qw.orderByDesc(Review::getCreateTime);
        Page<Review> result = reviewMapper.selectPage(p, qw);
        fillOrderNo(result.getRecords());
        return result;
    }

    /**
     * 批量回填评价的订单号
     */
    private void fillOrderNo(java.util.List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return;
        }
        java.util.Set<Long> apptIds = reviews.stream()
                .map(Review::getAppointmentId)
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());
        if (apptIds.isEmpty()) {
            return;
        }
        java.util.Map<Long, String> orderNoMap = appointmentMapper.selectBatchIds(apptIds).stream()
                .collect(java.util.stream.Collectors.toMap(Appointment::getId, a -> a.getOrderNo() == null ? "" : a.getOrderNo()));
        reviews.forEach(r -> r.setOrderNo(orderNoMap.get(r.getAppointmentId())));
    }

    /**
     * 评价详情
     */
    public Review getById(Long id) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评价不存在");
        }
        return review;
    }

    /**
     * 我的评价列表（顾客查看自己的评价）
     */
    public Page<Review> myReviews(Long page, Long size) {
        Long userId = UserContext.getUserId();
        Page<Review> p = new Page<>(page, size);
        return reviewMapper.selectPage(p,
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getUserId, userId)
                        .orderByDesc(Review::getCreateTime));
    }
}
