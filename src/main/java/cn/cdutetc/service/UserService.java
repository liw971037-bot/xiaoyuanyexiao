package cn.cdutetc.service;

import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.vo.UserInfoVO;
import cn.cdutetc.vo.UserLoginVO;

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
}

