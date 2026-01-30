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
    private String name;        // 真实姓名
    private String phone;       // 手机号
    private String idCard;      // 身份证号
    private String idCardFront; // 身份证正面照片
    private String idCardBack;  // 身份证反面照片
    private String avatar;      // 头像
    private Integer status;     // 0-待审核 1-正常 2-禁用 3-未认证
    private String auditRemark; // 审核备注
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

