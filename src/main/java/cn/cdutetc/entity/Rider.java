package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手表
 */
@Data
@TableName("rider")
public class Rider {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String openid;      // 微信openid
    private String nickname;    // 昵称
    private String name;
    private String phone;
    private String idCard;
    private String avatar;
    private Integer status;     // 0-待审核 1-正常 2-禁用
    private BigDecimal score;   // 评分
    private Integer orderCount; // 配送订单数
    private BigDecimal totalIncome; // 累计收入

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}

