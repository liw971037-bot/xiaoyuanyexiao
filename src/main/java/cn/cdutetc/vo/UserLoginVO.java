package cn.cdutetc.vo;

import lombok.Data;

/**
 * 用户登录返回 VO
 */
@Data
public class UserLoginVO {
    /**
     * Token
     */
    private String token;
    
    /**
     * 用户信息
     */
    private UserInfoVO userInfo;
}

