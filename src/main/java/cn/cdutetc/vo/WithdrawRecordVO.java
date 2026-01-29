package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现记录 VO
 */
@Data
public class WithdrawRecordVO {
    /**
     * 提现申请ID
     */
    private Long id;
    
    /**
     * 提现金额
     */
    private BigDecimal amount;
    
    /**
     * 账户类型
     */
    private String accountType;
    
    /**
     * 账号
     */
    private String account;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 状态：0-待审核，1-已通过，2-已拒绝
     */
    private Integer status;
    
    /**
     * 状态文本
     */
    private String statusText;
    
    /**
     * 申请时间
     */
    private LocalDateTime createTime;
    
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    
    /**
     * 拒绝原因
     */
    private String rejectReason;
}

