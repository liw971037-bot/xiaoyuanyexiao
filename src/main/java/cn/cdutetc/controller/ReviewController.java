package cn.cdutetc.controller;

import cn.cdutetc.common.context.BaseContext;
import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.ReviewCreateDTO;
import cn.cdutetc.service.ReviewService;
import cn.cdutetc.vo.ReviewVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 评价控制器（用户端）
 */
@Api(tags = "评价接口")
@RestController
@RequestMapping("/api/review")
@Slf4j
public class ReviewController {

    @Resource
    private ReviewService reviewService;

    @ApiOperation("创建评价")
    @PostMapping("/create")
    public Result<Void> createReview(@RequestBody @Validated ReviewCreateDTO dto) {
        Long userId = BaseContext.getCurrentId();
        reviewService.createReview(dto, userId);
        return Result.ok();
    }

    @ApiOperation("检查订单是否可以评价")
    @GetMapping("/can-review/{orderId}")
    public Result<Boolean> canReview(@PathVariable Long orderId) {
        Long userId = BaseContext.getCurrentId();
        boolean canReview = reviewService.canReview(orderId, userId);
        return Result.ok(canReview);
    }

    @ApiOperation("检查订单是否已评价")
    @GetMapping("/has-reviewed/{orderId}")
    public Result<Boolean> hasReviewed(@PathVariable Long orderId) {
        boolean hasReviewed = reviewService.hasReviewed(orderId);
        return Result.ok(hasReviewed);
    }

    @ApiOperation("获取我的评价列表")
    @GetMapping("/my-list")
    public Result<Page<ReviewVO>> getMyReviewList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = BaseContext.getCurrentId();
        Page<ReviewVO> result = reviewService.getUserReviewList(userId, page, size);
        return Result.ok(result);
    }

    @ApiOperation("获取商家的评价列表")
    @GetMapping("/merchant/{merchantId}")
    public Result<Page<ReviewVO>> getMerchantReviewList(
            @PathVariable Long merchantId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ReviewVO> result = reviewService.getMerchantReviewList(merchantId, page, size);
        return Result.ok(result);
    }

    @ApiOperation("获取评价详情")
    @GetMapping("/{reviewId}")
    public Result<ReviewVO> getReviewDetail(@PathVariable Long reviewId) {
        ReviewVO result = reviewService.getReviewDetail(reviewId);
        return Result.ok(result);
    }
    
    @ApiOperation("获取商品的评价统计")
    @GetMapping("/goods/{goodsId}/statistics")
    public Result<ReviewService.ReviewStatisticsVO> getGoodsReviewStatistics(@PathVariable Long goodsId) {
        ReviewService.ReviewStatisticsVO statistics = reviewService.getGoodsReviewStatistics(goodsId);
        return Result.ok(statistics);
    }
}

