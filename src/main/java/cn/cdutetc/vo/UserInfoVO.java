package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 用户信息 VO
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
     * 角色：1-学生 2-骑手 3-商家 4-管理员
     */
    private Integer role;
    
    /**
     * 状态：0-正常 1-禁用
     */
    private Integer status;
    
    /**
     * 评分（骑手）
     */
    private BigDecimal score;
    
    /**
     * 配送单数（骑手）
     */
    private Integer deliveryCount;
    
    /**
     * 审核备注（骑手）
     */
    private String auditRemark;
}

