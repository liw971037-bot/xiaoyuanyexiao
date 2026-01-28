package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表（表名为 MySQL 保留字 order）
 */
@Data
@TableName("`order`")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long merchantId;
    private Long riderId;
    private Long addressId;
    private BigDecimal totalAmount;
    private BigDecimal goodsAmount;
    private BigDecimal deliveryFee;
    private BigDecimal payAmount;
    private String address;
    private String remark;
    private Integer status;     // 1-待接单 2-待出餐 3-待配送 4-配送中 5-已完成 6-已取消
    private LocalDateTime payTime;
    private LocalDateTime acceptTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime completeTime;
    
    // 冗余字段，用于订单详情展示
    private String userName;
    private String merchantName;
    private String merchantAddress;
    private String merchantPhone;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String riderName;
    private String riderPhone;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
