package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 骑手钱包 VO
 */
@Data
public class RiderWalletVO {
    /**
     * 钱包ID
     */
    private Long id;
    
    /**
     * 累计收入
     */
    private BigDecimal totalIncome;
    
    /**
     * 待结算金额
     */
    private BigDecimal pendingAmount;
    
    /**
     * 已结算金额
     */
    private BigDecimal settledAmount;
    
    /**
     * 可提现金额
     */
    private BigDecimal withdrawableAmount;
}

