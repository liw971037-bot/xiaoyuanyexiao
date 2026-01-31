package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 平台配置表
 */
@Data
@TableName("platform_config")
public class PlatformConfig {

    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 配送费最低价格（元）
     */
    private BigDecimal minDeliveryFee;
    
    /**
     * 平台抽成比例（百分比，如10.00表示10%）
     */
    private BigDecimal commissionRate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

