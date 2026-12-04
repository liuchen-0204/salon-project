package com.salon.modules.schedule.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.salon.modules.schedule.entity.Schedule;
import com.salon.modules.schedule.mapper.ScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    /**
     * 查询发型师某日的可预约时段
     */
    public List<Schedule> listByStylistAndDate(Long stylistId, LocalDate date) {
        return scheduleMapper.selectList(
                new LambdaQueryWrapper<Schedule>()
                        .eq(Schedule::getStylistId, stylistId)
                        .eq(Schedule::getWorkDate, date)
                        .orderByAsc(Schedule::getTimeSlot));
    }
}
