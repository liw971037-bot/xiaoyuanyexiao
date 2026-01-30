package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 用户信息 VO
 * 优化说明：添加骑手相关字段
 */
@Data
public class UserInfoVO {
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 微信openid
     */
    private String openid;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像
     */
    private String avatar;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 真实姓名（骑手认证用）
     */
    private String realName;
    
    /**
     * 身份证号（骑手认证用）
     */
    private String idCard;
    
    /**
     * 身份证正面照片
     */
    private String idCardFront;
    
    /**
     * 身份证反面照片
     */
    private String idCardBack;
    
    /**
     * 角色：1-学生 2-骑手
     */
    private Integer role;
    
    /**
     * 状态：0-正常 1-禁用 2-待审核
     */
    private Integer status;
    
    /**
     * 审核备注（骑手认证）
     */
    private String auditRemark;
    
    /**
     * 评分（骑手）
     */
    private BigDecimal score;
    
    /**
     * 配送订单数（骑手）
     */
    private Integer orderCount;
    
    /**
     * 累计收入（骑手）
     */
    private BigDecimal totalIncome;
}

