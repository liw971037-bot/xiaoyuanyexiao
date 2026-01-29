package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 骑手今日数据统计 VO
 */
@Data
public class RiderTodayStatsVO {
    /**
     * 今日接单数
     */
    private Integer orderCount;
    
    /**
     * 今日收入
     */
    private BigDecimal income;
    
    /**
     * 今日配送距离（公里）
     */
    private BigDecimal distance;
}

