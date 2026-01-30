package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手提现申请表
 * 优化说明：统一使用userId，移除riderId
 */
@Data
@TableName("withdraw_apply")
public class WithdrawApply {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;       // 用户ID（骑手）
    private BigDecimal amount;
    private String account;
    private Integer accountType;
    private String realName;
    private Integer status;    // 0-待审核 1-已通过 2-已拒绝
    private String remark;
    private LocalDateTime auditTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
