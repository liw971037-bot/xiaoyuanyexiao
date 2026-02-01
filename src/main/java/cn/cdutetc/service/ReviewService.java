package cn.cdutetc.service;

import cn.cdutetc.dto.ReviewCreateDTO;
import cn.cdutetc.dto.ReviewReplyDTO;
import cn.cdutetc.vo.ReviewVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 评价服务接口
 */
public interface ReviewService {

    /**
     * 创建评价
     */
    void createReview(ReviewCreateDTO dto, Long userId);

    /**
     * 检查订单是否可以评价
     */
    boolean canReview(Long orderId, Long userId);

    /**
     * 检查订单是否已评价
     */
    boolean hasReviewed(Long orderId);

    /**
     * 获取用户的评价列表
     */
    Page<ReviewVO> getUserReviewList(Long userId, Integer page, Integer size);

    /**
     * 获取商家的评价列表
     */
    Page<ReviewVO> getMerchantReviewList(Long merchantId, Integer page, Integer size);

    /**
     * 商家回复评价
     */
    void replyReview(Long reviewId, ReviewReplyDTO dto, Long merchantId);

    /**
     * 获取评价详情
     */
    ReviewVO getReviewDetail(Long reviewId);
    
    /**
     * 获取商品的评价统计
     */
    ReviewStatisticsVO getGoodsReviewStatistics(Long goodsId);
    
    /**
     * 评价统计VO
     */
    class ReviewStatisticsVO {
        private Long goodsId;
        private Integer totalCount;      // 总评价数
        private Double averageRating;    // 平均评分
        private Integer fiveStarCount;   // 5星数量
        private Integer fourStarCount;   // 4星数量
        private Integer threeStarCount;  // 3星数量
        private Integer twoStarCount;    // 2星数量
        private Integer oneStarCount;    // 1星数量
        
        // Getters and Setters
        public Long getGoodsId() { return goodsId; }
        public void setGoodsId(Long goodsId) { this.goodsId = goodsId; }
        
        public Integer getTotalCount() { return totalCount; }
        public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }
        
        public Double getAverageRating() { return averageRating; }
        public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
        
        public Integer getFiveStarCount() { return fiveStarCount; }
        public void setFiveStarCount(Integer fiveStarCount) { this.fiveStarCount = fiveStarCount; }
        
        public Integer getFourStarCount() { return fourStarCount; }
        public void setFourStarCount(Integer fourStarCount) { this.fourStarCount = fourStarCount; }
        
        public Integer getThreeStarCount() { return threeStarCount; }
        public void setThreeStarCount(Integer threeStarCount) { this.threeStarCount = threeStarCount; }
        
        public Integer getTwoStarCount() { return twoStarCount; }
        public void setTwoStarCount(Integer twoStarCount) { this.twoStarCount = twoStarCount; }
        
        public Integer getOneStarCount() { return oneStarCount; }
        public void setOneStarCount(Integer oneStarCount) { this.oneStarCount = oneStarCount; }
    }
}

