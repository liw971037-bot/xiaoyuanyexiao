package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水 VO
 */
@Data
public class WalletFlowVO {
    /**
     * 流水ID
     */
    private Long id;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 金额
     */
    private BigDecimal amount;
    
    /**
     * 类型：1-收入 2-提现
     */
    private Integer type;
    
    /**
     * 类型文本
     */
    private String typeText;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

