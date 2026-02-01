package cn.cdutetc.service.impl;

import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.dto.ReviewCreateDTO;
import cn.cdutetc.dto.ReviewReplyDTO;
import cn.cdutetc.entity.Order;
import cn.cdutetc.entity.OrderItem;
import cn.cdutetc.entity.Review;
import cn.cdutetc.entity.User;
import cn.cdutetc.entity.Merchant;
import cn.cdutetc.mapper.OrderMapper;
import cn.cdutetc.mapper.OrderItemMapper;
import cn.cdutetc.mapper.ReviewMapper;
import cn.cdutetc.mapper.UserMapper;
import cn.cdutetc.mapper.MerchantMapper;
import cn.cdutetc.service.ReviewService;
import cn.cdutetc.vo.ReviewVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评价服务实现类
 */
@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {

    @Resource
    private ReviewMapper reviewMapper;

    @Resource
    private OrderMapper orderMapper;
    
    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private MerchantMapper merchantMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReview(ReviewCreateDTO dto, Long userId) {
        // 1. 检查订单是否存在
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 2. 检查订单是否属于当前用户
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权评价此订单");
        }

        // 3. 检查订单状态（只有已完成的订单才能评价）
        if (order.getStatus() != 5) {
            throw new BusinessException("只有已完成的订单才能评价");
        }

        // 4. 检查是否已评价
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, dto.getOrderId());
        Long count = reviewMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("该订单已评价，不能重复评价");
        }

        // 5. 创建评价
        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setUserId(userId);
        review.setMerchantId(order.getMerchantId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        review.setStatus(1);

        reviewMapper.insert(review);
        log.info("用户{}创建评价成功，订单ID：{}", userId, dto.getOrderId());
    }

    @Override
    public boolean canReview(Long orderId, Long userId) {
        // 检查订单是否存在且属于当前用户
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return false;
        }

        // 检查订单状态（只有已完成的订单才能评价）
        if (order.getStatus() != 5) {
            return false;
        }

        // 检查是否已评价
        return !hasReviewed(orderId);
    }

    @Override
    public boolean hasReviewed(Long orderId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, orderId);
        Long count = reviewMapper.selectCount(wrapper);
        return count > 0;
    }

    @Override
    public Page<ReviewVO> getUserReviewList(Long userId, Integer page, Integer size) {
        Page<Review> reviewPage = new Page<>(page, size);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId)
                .orderByDesc(Review::getCreateTime);

        Page<Review> result = reviewMapper.selectPage(reviewPage, wrapper);
        
        // 转换为VO
        Page<ReviewVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<ReviewVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public Page<ReviewVO> getMerchantReviewList(Long merchantId, Integer page, Integer size) {
        Page<Review> reviewPage = new Page<>(page, size);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getMerchantId, merchantId)
                .eq(Review::getStatus, 1)  // 只显示状态为显示的评价
                .orderByDesc(Review::getCreateTime);

        Page<Review> result = reviewMapper.selectPage(reviewPage, wrapper);
        
        // 转换为VO
        Page<ReviewVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<ReviewVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyReview(Long reviewId, ReviewReplyDTO dto, Long merchantId) {
        // 1. 检查评价是否存在
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        // 2. 检查评价是否属于当前商家
        if (!review.getMerchantId().equals(merchantId)) {
            throw new BusinessException("无权回复此评价");
        }

        // 3. 更新回复内容
        review.setReplyContent(dto.getReplyContent());
        review.setReplyTime(LocalDateTime.now());
        reviewMapper.updateById(review);

        log.info("商家{}回复评价成功，评价ID：{}", merchantId, reviewId);
    }

    @Override
    public ReviewVO getReviewDetail(Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        return convertToVO(review);
    }
    
    @Override
    public ReviewService.ReviewStatisticsVO getGoodsReviewStatistics(Long goodsId) {
        // 通过订单明细查询该商品的所有评价
        // 1. 先查询包含该商品的所有订单ID
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getGoodsId, goodsId);
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        
        if (orderItems.isEmpty()) {
            ReviewService.ReviewStatisticsVO statistics = new ReviewService.ReviewStatisticsVO();
            statistics.setGoodsId(goodsId);
            statistics.setTotalCount(0);
            statistics.setAverageRating(0.0);
            statistics.setFiveStarCount(0);
            statistics.setFourStarCount(0);
            statistics.setThreeStarCount(0);
            statistics.setTwoStarCount(0);
            statistics.setOneStarCount(0);
            return statistics;
        }
        
        // 2. 获取这些订单的评价
        List<Long> orderIds = orderItems.stream()
                .map(OrderItem::getOrderId)
                .distinct()
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<Review> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.in(Review::getOrderId, orderIds);
        reviewWrapper.eq(Review::getStatus, 1); // 只统计显示的评价
        List<Review> reviews = reviewMapper.selectList(reviewWrapper);
        
        // 3. 统计评价数据
        ReviewService.ReviewStatisticsVO statistics = new ReviewService.ReviewStatisticsVO();
        statistics.setGoodsId(goodsId);
        statistics.setTotalCount(reviews.size());
        
        if (reviews.isEmpty()) {
            statistics.setAverageRating(0.0);
            statistics.setFiveStarCount(0);
            statistics.setFourStarCount(0);
            statistics.setThreeStarCount(0);
            statistics.setTwoStarCount(0);
            statistics.setOneStarCount(0);
            return statistics;
        }
        
        // 计算平均评分
        double totalRating = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        statistics.setAverageRating(Math.round(totalRating / reviews.size() * 10.0) / 10.0);
        
        // 统计各星级数量
        statistics.setFiveStarCount((int) reviews.stream().filter(r -> r.getRating() == 5).count());
        statistics.setFourStarCount((int) reviews.stream().filter(r -> r.getRating() == 4).count());
        statistics.setThreeStarCount((int) reviews.stream().filter(r -> r.getRating() == 3).count());
        statistics.setTwoStarCount((int) reviews.stream().filter(r -> r.getRating() == 2).count());
        statistics.setOneStarCount((int) reviews.stream().filter(r -> r.getRating() == 1).count());
        
        return statistics;
    }

    /**
     * 转换为VO
     */
    private ReviewVO convertToVO(Review review) {
        ReviewVO vo = new ReviewVO();
        BeanUtils.copyProperties(review, vo);

        // 获取订单信息
        Order order = orderMapper.selectById(review.getOrderId());
        if (order != null) {
            vo.setOrderNo(order.getOrderNo());
        }

        // 获取用户信息
        User user = userMapper.selectById(review.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
        }

        // 获取商家信息
        Merchant merchant = merchantMapper.selectById(review.getMerchantId());
        if (merchant != null) {
            vo.setMerchantName(merchant.getName());
        }

        // 处理图片列表
        if (review.getImages() != null && !review.getImages().isEmpty()) {
            vo.setImageList(Arrays.asList(review.getImages().split(",")));
        }

        return vo;
    }
}

