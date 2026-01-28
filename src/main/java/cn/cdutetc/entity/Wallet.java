package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手钱包表
 */
@Data
@TableName("wallet")
public class Wallet {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long riderId;
    private BigDecimal balance;
    private BigDecimal totalIncome;
    private BigDecimal withdrawableAmount;
    private BigDecimal totalAmount;
    private BigDecimal pendingAmount;
    private BigDecimal settledAmount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
