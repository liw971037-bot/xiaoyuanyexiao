package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单列表 VO
 */
@Data
public class OrderListVO {
    /**
     * 订单ID
     */
    private Long id;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 商家名称
     */
    private String merchantName;
    
    /**
     * 商家Logo
     */
    private String merchantLogo;
    
    /**
     * 订单总额
     */
    private BigDecimal totalAmount;
    
    /**
     * 订单状态：1-待接单 2-待出餐 3-待配送 4-配送中 5-已完成 6-已取消
     */
    private Integer status;
    
    /**
     * 订单状态文本
     */
    private String statusText;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 商品数量
     */
    private Integer goodsCount;
}

