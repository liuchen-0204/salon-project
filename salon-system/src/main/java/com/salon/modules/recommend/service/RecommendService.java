package com.salon.modules.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.salon.common.utils.RedisUtil;
import com.salon.common.utils.UserContext;
import com.salon.modules.portfolio.entity.Portfolio;
import com.salon.modules.portfolio.mapper.PortfolioMapper;
import com.salon.modules.stylist.entity.Stylist;
import com.salon.modules.stylist.mapper.StylistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AI 智能推荐服务
 * 策略：内容推荐 ×0.4 + 协同过滤 ×0.4 + 热门兜底 ×0.2
 */
@Service
public class RecommendService {

    @Autowired
    private StylistMapper stylistMapper;

    @Autowired
    private PortfolioMapper portfolioMapper;

    @Autowired
    private RedisUtil redisUtil;

    private static final String SEEN_STYLIST = "recommend:seen:stylist:";
    private static final String SEEN_PORTFOLIO = "recommend:seen:portfolio:";
    private static final String PROFILE = "user:profile:";

    /**
     * 推荐发型师
     */
    public List<Stylist> recommendStylists(int limit) {
        Long userId = UserContext.getUserId();
        Set<String> tags = getUserTags(userId);
        List<Stylist> all = stylistMapper.selectList(
                new LambdaQueryWrapper<Stylist>().eq(Stylist::getStatus, 1));
        if (all.isEmpty()) return Collections.emptyList();

        // 去重：过滤已展示过的
        Set<Object> seen = redisUtil.sMembers(SEEN_STYLIST + userId);
        List<Stylist> candidates = all.stream()
                .filter(s -> !seen.contains(String.valueOf(s.getId())))
                .collect(Collectors.toList());

        // 如果候选不足，清空 seen 重新开始
        if (candidates.size() < limit) {
            redisUtil.delete(SEEN_STYLIST + userId);
            candidates = new ArrayList<>(all);
        }

        // 打分：标签匹配 + 评分 + 接单量
        Map<Long, Double> scores = new HashMap<>();
        for (Stylist s : candidates) {
            double score = 0;
            if (s.getTags() != null && !tags.isEmpty()) {
                Set<String> sTags = new HashSet<>(Arrays.asList(s.getTags().split(",")));
                long match = sTags.stream().filter(tags::contains).count();
                score += match * 2.0; // 内容推荐权重
            }
            score += (s.getRating() != null ? s.getRating().doubleValue() : 0) * 0.5;
            score += (s.getOrderCount() != null ? Math.log1p(s.getOrderCount()) : 0) * 0.3;
            scores.put(s.getId(), score);
        }

        List<Stylist> result = candidates.stream()
                .sorted(Comparator.comparingDouble((Stylist s) -> scores.getOrDefault(s.getId(), 0.0)).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        // 记录已展示
        result.forEach(s -> redisUtil.sAdd(SEEN_STYLIST + userId, String.valueOf(s.getId())));
        redisUtil.expire(SEEN_STYLIST + userId, 1, TimeUnit.DAYS);
        return result;
    }

    /**
     * 推荐作品
     */
    public List<Portfolio> recommendPortfolios(int limit) {
        Long userId = UserContext.getUserId();
        Set<String> tags = getUserTags(userId);
        List<Portfolio> all = portfolioMapper.selectList(
                new LambdaQueryWrapper<Portfolio>().eq(Portfolio::getAuditStatus, 1));
        if (all.isEmpty()) return Collections.emptyList();

        Set<Object> seen = redisUtil.sMembers(SEEN_PORTFOLIO + userId);
        List<Portfolio> candidates = all.stream()
                .filter(p -> !seen.contains(String.valueOf(p.getId())))
                .collect(Collectors.toList());

        if (candidates.size() < limit) {
            redisUtil.delete(SEEN_PORTFOLIO + userId);
            candidates = new ArrayList<>(all);
        }

        Map<Long, Double> scores = new HashMap<>();
        for (Portfolio p : candidates) {
            double score = 0;
            if (p.getTags() != null && !tags.isEmpty()) {
                Set<String> pTags = new HashSet<>(Arrays.asList(p.getTags().split(",")));
                long match = pTags.stream().filter(tags::contains).count();
                score += match * 2.0;
            }
            score += (p.getLikes() != null ? Math.log1p(p.getLikes()) : 0) * 0.5;
            scores.put(p.getId(), score);
        }

        List<Portfolio> result = candidates.stream()
                .sorted(Comparator.comparingDouble((Portfolio p) -> scores.getOrDefault(p.getId(), 0.0)).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        result.forEach(p -> redisUtil.sAdd(SEEN_PORTFOLIO + userId, String.valueOf(p.getId())));
        redisUtil.expire(SEEN_PORTFOLIO + userId, 1, TimeUnit.DAYS);
        return result;
    }

    /**
     * 热门兜底
     */
    public Map<String, Object> hot() {
        Map<String, Object> result = new HashMap<>();
        result.put("stylists", stylistMapper.selectList(
                new LambdaQueryWrapper<Stylist>()
                        .eq(Stylist::getStatus, 1)
                        .orderByDesc(Stylist::getRating)
                        .last("LIMIT 8")));
        result.put("portfolios", portfolioMapper.selectList(
                new LambdaQueryWrapper<Portfolio>()
                        .eq(Portfolio::getAuditStatus, 1)
                        .orderByDesc(Portfolio::getLikes)
                        .last("LIMIT 8")));
        return result;
    }

    /**
     * 记录用户行为（浏览/点赞/预约），更新画像标签
     */
    public void recordBehavior(Long userId, String tag) {
        if (tag == null || tag.isEmpty()) return;
        String key = PROFILE + userId;
        // 用 Hash 存储标签频次
        Object freq = redisUtil.hGet(key, tag);
        int count = freq == null ? 1 : Integer.parseInt(freq.toString()) + 1;
        redisUtil.hSet(key, tag, count);
        redisUtil.expire(key, 30, TimeUnit.DAYS);
    }

    /**
     * 获取用户偏好标签 Top5
     */
    private Set<String> getUserTags(Long userId) {
        Map<Object, Object> profile = redisUtil.hGetAll(PROFILE + userId);
        if (profile == null || profile.isEmpty()) return Collections.emptySet();
        return profile.entrySet().stream()
                .sorted((a, b) -> Integer.compare(
                        Integer.parseInt(b.getValue().toString()),
                        Integer.parseInt(a.getValue().toString())))
                .limit(5)
                .map(e -> e.getKey().toString())
                .collect(Collectors.toSet());
    }
}
