package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手待抢订单 VO
 */
@Data
public class RiderGrabOrderVO {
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
     * 商家地址
     */
    private String merchantAddress;
    
    /**
     * 商家电话
     */
    private String merchantPhone;
    
    /**
     * 收货地址
     */
    private String receiverAddress;
    
    /**
     * 配送费
     */
    private BigDecimal deliveryFee;
    
    /**
     * 订单总额
     */
    private BigDecimal totalAmount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 距离（km）- 可选
     */
    private Double distance;
}

