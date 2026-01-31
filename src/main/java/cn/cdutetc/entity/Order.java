package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表（表名为 MySQL 保留字 order）
 * 优化说明：移除冗余快照字段，通过JOIN查询获取关联信息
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
    private BigDecimal goodsAmount;
    private BigDecimal deliveryFee;
    private BigDecimal totalAmount;
    private BigDecimal commissionAmount;  // 平台抽成金额
    private String remark;
    private Integer status;     // 1-待接单 2-待出餐 3-待配送 4-配送中 5-已完成 6-已取消
    private LocalDateTime payTime;
    private LocalDateTime acceptTime;
    private LocalDateTime deliveryTime;
    private LocalDateTime completeTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
