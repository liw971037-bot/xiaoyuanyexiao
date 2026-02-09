package cn.cdutetc.service;

import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.vo.UserInfoVO;
import cn.cdutetc.vo.UserLoginVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Map;

/**
 * 用户服务接口
 * 优化说明：合并骑手相关方法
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
    
    // ========== 骑手相关方法 ==========
    
    /**
     * 骑手认证申请
     * @param userId 用户ID
     * @param params 认证信息
     */
    void applyRiderCertification(Long userId, Map<String, Object> params);
    
    /**
     * 获取骑手信息
     * @param userId 用户ID
     * @return 骑手信息
     */
    UserInfoVO getRiderInfo(Long userId);
    
    /**
     * 查询骑手列表
     * @param status 状态筛选
     * @param page 页码
     * @param size 每页数量
     * @return 骑手列表
     */
    IPage<UserInfoVO> getRiderList(Integer status, Integer page, Integer size);
    
    /**
     * 审核骑手认证
     * @param userId 用户ID
     * @param status 审核状态：1-通过 2-拒绝
     * @param remark 审核备注
     */
    void auditRiderCertification(Long userId, Integer status, String remark);
    
    /**
     * 更新骑手状态
     * @param userId 用户ID
     * @param status 状态
     */
    void updateRiderStatus(Long userId, Integer status);
    
    /**
     * 获取骑手今日统计
     * @param userId 用户ID
     * @return 今日统计数据
     */
    Map<String, Object> getRiderTodayStats(Long userId);
}

