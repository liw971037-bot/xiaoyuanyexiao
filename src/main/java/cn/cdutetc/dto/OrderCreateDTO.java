package cn.cdutetc.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单 DTO
 */
@Data
public class OrderCreateDTO {
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 收货地址ID
     */
    private Long addressId;
    
    /**
     * 订单商品列表
     */
    private List<OrderItemDTO> items;
    
    /**
     * 配送费
     */
    private BigDecimal deliveryFee;
    
    /**
     * 备注
     */
    private String remark;
    
    @Data
    public static class OrderItemDTO {
        /**
         * 商品ID
         */
        private Long goodsId;
        
        /**
         * 数量
         */
        private Integer quantity;
        
        /**
         * 价格
         */
        private BigDecimal price;
    }
}

