package com.salon.modules.portfolio.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.salon.common.exception.BusinessException;
import com.salon.common.result.ResultCode;
import com.salon.common.utils.UserContext;
import com.salon.modules.portfolio.entity.Portfolio;
import com.salon.modules.portfolio.mapper.PortfolioMapper;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.mapper.StylistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PortfolioService {

    @Autowired
    private PortfolioMapper portfolioMapper;

    @Autowired
    private StylistMapper stylistMapper;

    /**
     * 分页查询作品
     */
    public Page<Portfolio> page(Long page, Long size, Long stylistId, String tag, String keyword) {
        Page<Portfolio> p = new Page<>(page, size);
        LambdaQueryWrapper<Portfolio> qw = new LambdaQueryWrapper<>();
        qw.eq(Portfolio::getAuditStatus, 1);
        if (stylistId != null) {
            qw.eq(Portfolio::getStylistId, stylistId);
        }
        if (tag != null && !tag.isEmpty()) {
            qw.like(Portfolio::getTags, tag);
        }
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like(Portfolio::getTitle, keyword)
                    .or().like(Portfolio::getDescription, keyword));
        }
        qw.orderByDesc(Portfolio::getCreateTime);
        return portfolioMapper.selectPage(p, qw);
    }

    public Portfolio getById(Long id) {
        Portfolio p = portfolioMapper.selectById(id);
        if (p == null) {
            throw new BusinessException(ResultCode.PORTFOLIO_NOT_FOUND);
        }
        // 浏览数 +1
        p.setViews(p.getViews() == null ? 1 : p.getViews() + 1);
        portfolioMapper.updateById(p);
        return p;
    }

    /**
     * 点赞
     */
    public void like(Long id) {
        Portfolio p = portfolioMapper.selectById(id);
        if (p == null) {
            throw new BusinessException(ResultCode.PORTFOLIO_NOT_FOUND);
        }
        p.setLikes(p.getLikes() == null ? 1 : p.getLikes() + 1);
        portfolioMapper.updateById(p);
    }

    /**
     * 发型师上传作品
     */
    public void save(Portfolio portfolio) {
        Long userId = UserContext.getUserId();
        Stylist stylist = stylistMapper.selectOne(
                new LambdaQueryWrapper<Stylist>().eq(Stylist::getUserId, userId));
        if (stylist == null) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅发型师可发布作品");
        }
        portfolio.setStylistId(stylist.getId());
        portfolio.setLikes(0);
        portfolio.setViews(0);
        portfolio.setAuditStatus(1); // 简化：直接通过
        portfolio.setCreateTime(LocalDateTime.now());
        portfolio.setUpdateTime(LocalDateTime.now());
        portfolioMapper.insert(portfolio);
    }

    /**
     * 发型师查看自己的作品（不区分审核状态）
     */
    public Page<Portfolio> myPage(Long page, Long size) {
        Long userId = UserContext.getUserId();
        Stylist stylist = stylistMapper.selectOne(
                new LambdaQueryWrapper<Stylist>().eq(Stylist::getUserId, userId));
        if (stylist == null) {
            Page<Portfolio> empty = new Page<>(page, size);
            empty.setRecords(java.util.Collections.emptyList());
            return empty;
        }
        Page<Portfolio> p = new Page<>(page, size);
        LambdaQueryWrapper<Portfolio> qw = new LambdaQueryWrapper<>();
        qw.eq(Portfolio::getStylistId, stylist.getId());
        qw.orderByDesc(Portfolio::getCreateTime);
        return portfolioMapper.selectPage(p, qw);
    }

    /**
     * 发型师编辑自己的作品（仅标题/描述/标签/图片可改，点赞与浏览数保留）
     */
    public void update(Long id, Portfolio portfolio) {
        Portfolio p = portfolioMapper.selectById(id);
        if (p == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "作品不存在");
        }
        Long userId = UserContext.getUserId();
        Stylist stylist = stylistMapper.selectOne(
                new LambdaQueryWrapper<Stylist>().eq(Stylist::getUserId, userId));
        if (stylist == null || !stylist.getId().equals(p.getStylistId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能编辑自己的作品");
        }
        p.setTitle(portfolio.getTitle());
        p.setDescription(portfolio.getDescription());
        p.setTags(portfolio.getTags());
        p.setImageUrl(portfolio.getImageUrl());
        p.setUpdateTime(LocalDateTime.now());
        portfolioMapper.updateById(p);
    }

    /**
     * 发型师删除自己的作品
     */
    public void delete(Long id) {
        Portfolio p = portfolioMapper.selectById(id);
        if (p == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "作品不存在");
        }
        Long userId = UserContext.getUserId();
        Stylist stylist = stylistMapper.selectOne(
                new LambdaQueryWrapper<Stylist>().eq(Stylist::getUserId, userId));
        if (stylist == null || !stylist.getId().equals(p.getStylistId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能删除自己的作品");
        }
        portfolioMapper.deleteById(id);
    }
}
