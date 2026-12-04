package com.salon.modules.appointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.exception.BusinessException;
import com.salon.common.result.ResultCode;
import com.salon.common.utils.RedisUtil;
import com.salon.common.utils.UserContext;
import com.salon.modules.appointment.dto.AppointmentCreateDTO;
import com.salon.modules.appointment.entity.Appointment;
import com.salon.modules.appointment.mapper.AppointmentMapper;
import com.salon.modules.service.entity.ServiceItem;
import com.salon.modules.service.service.ServiceItemService;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.mapper.StylistMapper;
import com.salon.modules.stylist.service.StylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private StylistService stylistService;

    @Autowired
    private ServiceItemService serviceItemService;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private StylistMapper stylistMapper;

    private static final String LOCK_PREFIX = "lock:appointment:";

    /**
     * 创建预约（分布式锁防超卖）
     */
    @Transactional(rollbackFor = Exception.class)
    public Appointment create(AppointmentCreateDTO dto) {
        Long userId = UserContext.getUserId();
        // 校验发型师与服务
        Stylist stylist = stylistService.getById(dto.getStylistId());
        ServiceItem service = serviceItemService.getById(dto.getServiceId());
        if (service == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "服务不存在");
        }

        // 分布式锁 key = 发型师 + 预约时段
        String slotKey = dto.getStylistId() + ":" +
                dto.getAppointTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        String lockKey = LOCK_PREFIX + slotKey;
        String lockValue = UUID.randomUUID().toString();

        boolean locked = redisUtil.setIfAbsent(lockKey, lockValue, 10, TimeUnit.SECONDS);
        if (!locked) {
            throw new BusinessException(ResultCode.SCHEDULE_OCCUPIED.getCode(), "系统繁忙，请重试");
        }
        try {
            // 再次检查该时段是否已有预约
            Long exist = appointmentMapper.selectCount(
                    new LambdaQueryWrapper<Appointment>()
                            .eq(Appointment::getStylistId, dto.getStylistId())
                            .eq(Appointment::getAppointTime, dto.getAppointTime())
                            .in(Appointment::getStatus, 0, 1, 2));
            if (exist > 0) {
                throw new BusinessException(ResultCode.SCHEDULE_OCCUPIED);
            }
            // 创建订单
            Appointment appt = new Appointment();
            appt.setOrderNo("AP" + System.currentTimeMillis());
            appt.setUserId(userId);
            appt.setStylistId(dto.getStylistId());
            appt.setServiceId(dto.getServiceId());
            appt.setAppointTime(dto.getAppointTime());
            appt.setEndTime(dto.getAppointTime().plusMinutes(service.getDurationMin()));
            appt.setAmount(service.getPrice());
            appt.setStatus(0); // 待支付
            appt.setRemark(dto.getRemark());
            appt.setCreateTime(LocalDateTime.now());
            appt.setUpdateTime(LocalDateTime.now());
            appointmentMapper.insert(appt);

            // 缓存档期占用
            redisUtil.set("schedule:occupied:" + slotKey, appt.getId(), 30, TimeUnit.MINUTES);
            return appt;
        } finally {
            redisUtil.delete(lockKey);
        }
    }

    /**
     * 支付（模拟）
     */
    public void pay(Long id) {
        Appointment appt = appointmentMapper.selectById(id);
        if (appt == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }
        if (appt.getStatus() != 0) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR);
        }
        appt.setStatus(1);
        appt.setPayNo("PAY" + System.currentTimeMillis());
        appt.setPayTime(LocalDateTime.now());
        appt.setUpdateTime(LocalDateTime.now());
        appointmentMapper.updateById(appt);
    }

    /**
     * 取消预约
     */
    public void cancel(Long id, String reason) {
        Appointment appt = appointmentMapper.selectById(id);
        if (appt == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }
        if (appt.getStatus() >= 3) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR);
        }
        appt.setStatus(4);
        appt.setCancelReason(reason);
        appt.setCancelTime(LocalDateTime.now());
        appt.setUpdateTime(LocalDateTime.now());
        appointmentMapper.updateById(appt);
    }

    /**
     * 发型师确认到店 -> 服务中
     */
    public void confirm(Long id) {
        Appointment appt = appointmentMapper.selectById(id);
        if (appt == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }
        if (appt.getStatus() != 1) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR);
        }
        appt.setStatus(2);
        appt.setUpdateTime(LocalDateTime.now());
        appointmentMapper.updateById(appt);
    }

    /**
     * 完成服务
     */
    public void complete(Long id) {
        Appointment appt = appointmentMapper.selectById(id);
        if (appt == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }
        if (appt.getStatus() != 2) {
            throw new BusinessException(ResultCode.APPOINTMENT_STATUS_ERROR);
        }
        appt.setStatus(3);
        appt.setCompleteTime(LocalDateTime.now());
        appt.setUpdateTime(LocalDateTime.now());
        appointmentMapper.updateById(appt);
    }

    /**
     * 我的预约列表
     */
    public Page<Appointment> myAppointments(Long page, Long size) {
        Long userId = UserContext.getUserId();
        Page<Appointment> p = new Page<>(page, size);
        return appointmentMapper.selectPage(p,
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getUserId, userId)
                        .orderByDesc(Appointment::getCreateTime));
    }

    public Appointment getById(Long id) {
        Appointment appt = appointmentMapper.selectById(id);
        if (appt == null) {
            throw new BusinessException(ResultCode.APPOINTMENT_NOT_FOUND);
        }
        return appt;
    }

    /**
     * 发型师工作台：查询"当前发型师"被预约的订单
     * 通过 sys_user.id -> sys_stylist.user_id 找到 stylistId
     */
    public Page<Appointment> stylistAppointments(Long page, Long size, Integer status) {
        Long userId = UserContext.getUserId();
        Stylist stylist = stylistMapper.selectOne(
                new LambdaQueryWrapper<Stylist>().eq(Stylist::getUserId, userId));
        if (stylist == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "您尚未关联发型师档案");
        }
        Page<Appointment> p = new Page<>(page, size);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getStylistId, stylist.getId())
                .orderByDesc(Appointment::getAppointTime);
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }
        return appointmentMapper.selectPage(p, wrapper);
    }
}
