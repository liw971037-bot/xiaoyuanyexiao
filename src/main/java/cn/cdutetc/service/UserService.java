package cn.cdutetc.service;

import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.vo.UserInfoVO;
import cn.cdutetc.vo.UserLoginVO;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户登录（微信授权）
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    UserLoginVO login(UserLoginDTO loginDTO);
    
    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoVO getUserInfo(Long userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param params 更新参数
     * @return 更新后的用户信息
     */
    UserInfoVO updateUserInfo(Long userId, Map<String, Object> params);
}

