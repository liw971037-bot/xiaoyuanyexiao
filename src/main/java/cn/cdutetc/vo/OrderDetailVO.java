package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情 VO
 */
@Data
public class OrderDetailVO {
    /**
     * 订单ID
     */
    private Long id;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户昵称
     */
    private String userName;
    
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 商家名称
     */
    private String merchantName;
    
    /**
     * 商家Logo
     */
    private String merchantLogo;
    
    /**
     * 商家地址
     */
    private String merchantAddress;
    
    /**
     * 商家电话
     */
    private String merchantPhone;
    
    /**
     * 收货人姓名
     */
    private String receiverName;
    
    /**
     * 收货人电话
     */
    private String receiverPhone;
    
    /**
     * 收货地址
     */
    private String receiverAddress;
    
    /**
     * 商品总额
     */
    private BigDecimal goodsAmount;
    
    /**
     * 配送费
     */
    private BigDecimal deliveryFee;
    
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
     * 骑手ID
     */
    private Long riderId;
    
    /**
     * 骑手姓名
     */
    private String riderName;
    
    /**
     * 骑手电话
     */
    private String riderPhone;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 订单商品列表
     */
    private List<OrderItemVO> items;
    
    @Data
    public static class OrderItemVO {
        /**
         * 商品ID
         */
        private Long goodsId;
        
        /**
         * 商品名称
         */
        private String goodsName;
        
        /**
         * 商品图片
         */
        private String goodsImage;
        
        /**
         * 价格
         */
        private BigDecimal price;
        
        /**
         * 数量
         */
        private Integer quantity;
        
        /**
         * 小计
         */
        private BigDecimal subtotal;
    }
}

