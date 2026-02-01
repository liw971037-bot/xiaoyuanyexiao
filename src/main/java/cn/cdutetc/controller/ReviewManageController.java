package cn.cdutetc.controller;

import cn.cdutetc.common.context.BaseContext;
import cn.cdutetc.common.result.Result;
import cn.cdutetc.dto.ReviewReplyDTO;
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
 * 评价管理控制器（商家端）
 */
@Api(tags = "商家评价管理接口")
@RestController
@RequestMapping("/api/merchant/manage/review")
@Slf4j
public class ReviewManageController {

    @Resource
    private ReviewService reviewService;

    @ApiOperation("获取商家的评价列表")
    @GetMapping("/list")
    public Result<Page<ReviewVO>> getReviewList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long merchantId = BaseContext.getCurrentId();
        Page<ReviewVO> result = reviewService.getMerchantReviewList(merchantId, page, size);
        return Result.ok(result);
    }

    @ApiOperation("回复评价")
    @PostMapping("/{reviewId}/reply")
    public Result<Void> replyReview(
            @PathVariable Long reviewId,
            @RequestBody @Validated ReviewReplyDTO dto) {
        Long merchantId = BaseContext.getCurrentId();
        reviewService.replyReview(reviewId, dto, merchantId);
        return Result.ok();
    }

    @ApiOperation("获取评价详情")
    @GetMapping("/{reviewId}")
    public Result<ReviewVO> getReviewDetail(@PathVariable Long reviewId) {
        ReviewVO result = reviewService.getReviewDetail(reviewId);
        return Result.ok(result);
    }
}

