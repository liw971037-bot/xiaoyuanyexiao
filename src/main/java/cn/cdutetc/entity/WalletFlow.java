package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水表
 */
@Data
@TableName("wallet_flow")
public class WalletFlow {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long walletId;
    private Long orderId;
    private String orderNo;
    private Integer type;      // 1-收入 2-提现
    private BigDecimal amount;
    private Integer status;    // 0-待结算 1-已结算 2-已提现
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
