package cn.cdutetc.vo;

import lombok.Data;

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
}

