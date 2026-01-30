package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import cn.cdutetc.entity.Banner;
import cn.cdutetc.entity.Notice;
import cn.cdutetc.mapper.BannerMapper;
import cn.cdutetc.mapper.NoticeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 公共接口控制器（不需要登录）
 */
@Api(tags = "公共接口")
@RestController
@RequestMapping("/api/public")
@Slf4j
public class PublicController {
    
    @Autowired
    private BannerMapper bannerMapper;
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @ApiOperation("获取首页轮播图")
    @GetMapping("/banners")
    public Result<List<Map<String, Object>>> getBanners() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Banner::getStatus, 1); // 启用状态
        wrapper.eq(Banner::getType, 1); // 首页轮播
        
        // 时间范围过滤
        LocalDateTime now = LocalDateTime.now();
        wrapper.and(w -> w.isNull(Banner::getStartTime).or().le(Banner::getStartTime, now));
        wrapper.and(w -> w.isNull(Banner::getEndTime).or().ge(Banner::getEndTime, now));
        
        wrapper.orderByAsc(Banner::getSort);
        wrapper.orderByDesc(Banner::getCreateTime);
        
        List<Banner> banners = bannerMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = banners.stream().map(banner -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", banner.getId());
            map.put("title", banner.getTitle());
            map.put("image", banner.getImage());
            map.put("link", banner.getLink());
            return map;
        }).collect(Collectors.toList());
        
        log.info("获取首页轮播图，数量: {}", result.size());
        return Result.ok(result);
    }
    
    @ApiOperation("获取启用的公告列表")
    @GetMapping("/notices")
    public Result<List<Map<String, Object>>> getNotices() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1); // 启用状态
        wrapper.le(Notice::getPublishTime, LocalDateTime.now()); // 已发布
        wrapper.orderByAsc(Notice::getSort);
        wrapper.orderByDesc(Notice::getPublishTime);
        wrapper.last("LIMIT 10"); // 最多返回10条
        
        List<Notice> notices = noticeMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = notices.stream().map(notice -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", notice.getId());
            map.put("title", notice.getTitle());
            map.put("content", notice.getContent());
            map.put("type", notice.getType());
            map.put("publishTime", notice.getPublishTime());
            return map;
        }).collect(Collectors.toList());
        
        log.info("获取公告列表，数量: {}", result.size());
        return Result.ok(result);
    }
}

