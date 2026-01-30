package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户表（统一管理学生和骑手）
 * 优化说明：合并了原 user 和 rider 表
 */
@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String openid;
    private String nickname;
    private String avatar;
    private String phone;
    
    // 骑手认证相关字段（role=2时使用）
    private String realName;        // 真实姓名
    private String idCard;          // 身份证号
    private String idCardFront;     // 身份证正面照片
    private String idCardBack;      // 身份证反面照片
    
    private Integer role;           // 1-学生 2-骑手
    private Integer status;         // 0-正常 1-禁用 2-待审核
    private String auditRemark;     // 审核备注（骑手认证）
    private BigDecimal score;       // 评分（骑手）
    private Integer orderCount;     // 配送订单数（骑手）
    private BigDecimal totalIncome; // 累计收入（骑手）

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
