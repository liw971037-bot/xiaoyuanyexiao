package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水表
 * 优化说明：统一使用userId，移除walletId和orderNo
 */
@Data
@TableName("wallet_flow")
public class WalletFlow {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;       // 用户ID（骑手）
    private Long orderId;      // 订单ID
    private Integer type;      // 1-收入 2-提现
    private BigDecimal amount;
    private Integer status;    // 0-待结算 1-已结算
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
