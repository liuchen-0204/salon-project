package com.salon.modules.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.salon.modules.service.entity.ServiceItem;
import com.salon.modules.service.mapper.ServiceItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceItemService {

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    public List<ServiceItem> list(Long categoryId, String keyword) {
        LambdaQueryWrapper<ServiceItem> qw = new LambdaQueryWrapper<>();
        qw.eq(ServiceItem::getStatus, 1);
        if (categoryId != null) {
            qw.eq(ServiceItem::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            qw.like(ServiceItem::getName, keyword);
        }
        qw.orderByAsc(ServiceItem::getPrice);
        return serviceItemMapper.selectList(qw);
    }

    public ServiceItem getById(Long id) {
        return serviceItemMapper.selectById(id);
    }
}
