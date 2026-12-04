package com.salon.modules.stylist.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.exception.BusinessException;
import com.salon.common.result.ResultCode;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.mapper.StylistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StylistService {

    @Autowired
    private StylistMapper stylistMapper;

    /**
     * 分页查询发型师
     */
    public Page<Stylist> page(Long page, Long size, String keyword, String tag, String sort) {
        Page<Stylist> p = new Page<>(page, size);
        LambdaQueryWrapper<Stylist> qw = new LambdaQueryWrapper<>();
        qw.eq(Stylist::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Stylist::getRealName, keyword)
                    .or().like(Stylist::getTitle, keyword)
                    .or().like(Stylist::getIntro, keyword));
        }
        if (tag != null && !tag.isEmpty()) {
            qw.like(Stylist::getTags, tag);
        }
        if ("rating".equals(sort)) {
            qw.orderByDesc(Stylist::getRating);
        } else if ("orders".equals(sort)) {
            qw.orderByDesc(Stylist::getOrderCount);
        } else {
            qw.orderByDesc(Stylist::getRating);
        }
        return stylistMapper.selectPage(p, qw);
    }

    public Stylist getById(Long id) {
        Stylist s = stylistMapper.selectById(id);
        if (s == null || s.getStatus() == 0) {
            throw new BusinessException(ResultCode.STYLIST_NOT_FOUND);
        }
        return s;
    }
}
