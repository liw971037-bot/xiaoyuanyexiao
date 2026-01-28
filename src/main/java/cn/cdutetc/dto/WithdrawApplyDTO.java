package cn.cdutetc.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 提现申请 DTO
 */
@Data
public class WithdrawApplyDTO {
    /**
     * 提现金额
     */
    private BigDecimal amount;
    
    /**
     * 提现账户类型：1-微信 2-支付宝 3-银行卡
     */
    private Integer accountType;
    
    /**
     * 提现账户
     */
    private String account;
    
    /**
     * 真实姓名
     */
    private String realName;
}

