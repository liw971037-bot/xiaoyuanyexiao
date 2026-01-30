package cn.cdutetc.service.impl;

import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.common.util.JwtUtil;
import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.entity.User;
import cn.cdutetc.mapper.UserMapper;
import cn.cdutetc.service.UserService;
import cn.cdutetc.vo.UserInfoVO;
import cn.cdutetc.vo.UserLoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.Map;

/**
 * 用户服务实现
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public UserLoginVO login(UserLoginDTO loginDTO) {
        log.info("========== 用户登录请求开始 ==========");
        log.info("接收到的参数 - code: {}, nickname: {}", loginDTO.getCode(), loginDTO.getNickname());
        
        // TODO: 生产环境必须调用微信 API 获取真实 openid
        // API: https://api.weixin.qq.com/sns/jscode2session
        // 参数: appid, secret, js_code, grant_type=authorization_code
        
        String openid;
        
        // 开发阶段的临时方案：
        // 1. 如果传入的是已保存的 openid（以 "openid_" 开头），直接使用
        // 2. 如果是测试账号（以 "test_" 或 "wx_" 开头），直接使用
        // 3. 否则，基于昵称生成固定的 openid（确保同一用户每次登录 openid 相同）
        
        if (loginDTO.getCode().startsWith("openid_")) {
            // 前端传入的是已保存的 openid
            openid = loginDTO.getCode();
            log.info("✓ 识别为已保存的 openid: {}", openid);
        } else if (loginDTO.getCode().startsWith("test_") || loginDTO.getCode().startsWith("wx_")) {
            // 测试账号
            openid = loginDTO.getCode();
            log.info("✓ 识别为测试账号: {}", openid);
        } else {
            // 基于昵称生成固定的 openid（开发阶段临时方案）
            // 注意：这样同一昵称的用户会被识别为同一人
            String md5Hash = getMD5(loginDTO.getNickname());
            openid = "openid_" + md5Hash;
            log.info("✓ 首次登录，基于昵称生成 openid");
            log.info("  - 昵称: {}", loginDTO.getNickname());
            log.info("  - MD5: {}", md5Hash);
            log.info("  - 生成的 openid: {}", openid);
        }
        
        // 查询用户是否存在
        log.info("查询数据库中是否存在该 openid...");
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(wrapper);
        
        // 如果用户不存在，创建新用户
        if (user == null) {
            log.info("✗ 用户不存在，创建新用户");
            user = new User();
            user.setOpenid(openid);
            user.setNickname(loginDTO.getNickname());
            user.setAvatar(loginDTO.getAvatar());
            user.setRole(1); // 默认角色：学生
            user.setStatus(0); // 默认状态：正常
            userMapper.insert(user);
            
            log.info("✓ 新用户创建成功: id={}, openid={}, nickname={}", user.getId(), openid, loginDTO.getNickname());
        } else {
            log.info("✓ 用户已存在，更新用户信息");
            log.info("  - 用户ID: {}", user.getId());
            log.info("  - 原昵称: {} -> 新昵称: {}", user.getNickname(), loginDTO.getNickname());
            log.info("  - openid: {}", openid);
            
            // 更新用户信息
            user.setNickname(loginDTO.getNickname());
            user.setAvatar(loginDTO.getAvatar());
            userMapper.updateById(user);
            
            log.info("✓ 用户信息更新成功");
        }
        
        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        log.info("✓ Token 生成成功");
        
        // 构造返回结果
        UserLoginVO loginVO = new UserLoginVO();
        loginVO.setToken(token);
        
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        loginVO.setUserInfo(userInfoVO);
        
        log.info("========== 登录成功，返回数据 ==========");
        log.info("返回的用户信息 - id: {}, openid: {}, nickname: {}", 
                userInfoVO.getId(), userInfoVO.getOpenid(), userInfoVO.getNickname());
        log.info("==========================================");
        
        return loginVO;
    }
    
    @Override
    public UserInfoVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        return userInfoVO;
    }
    
    @Override
    public UserInfoVO updateUserInfo(Long userId, Map<String, Object> params) {
        log.info("========== 更新用户信息 ==========");
        log.info("用户ID: {}", userId);
        log.info("更新参数: {}", params);
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        log.info("更新前 - 昵称: {}, 头像: {}", user.getNickname(), user.getAvatar());
        
        // 更新昵称
        if (params.containsKey("nickname")) {
            user.setNickname((String) params.get("nickname"));
        }
        
        // 更新头像
        if (params.containsKey("avatar")) {
            String newAvatar = (String) params.get("avatar");
            log.info("更新头像: {} -> {}", user.getAvatar(), newAvatar);
            user.setAvatar(newAvatar);
        }
        
        // 更新手机号
        if (params.containsKey("phone")) {
            user.setPhone((String) params.get("phone"));
        }
        
        // 执行数据库更新
        int updateResult = userMapper.updateById(user);
        log.info("数据库更新结果: {}", updateResult > 0 ? "成功" : "失败");
        
        // 重新从数据库查询，确保返回最新数据
        User updatedUser = userMapper.selectById(userId);
        log.info("更新后 - 昵称: {}, 头像: {}", updatedUser.getNickname(), updatedUser.getAvatar());
        
        // 返回更新后的用户信息
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(updatedUser, userInfoVO);
        
        log.info("返回的用户信息 - ID: {}, 昵称: {}, 头像: {}", 
                userInfoVO.getId(), userInfoVO.getNickname(), userInfoVO.getAvatar());
        log.info("====================================");
        
        return userInfoVO;
    }
    
    /**
     * 计算字符串的 MD5 值
     * 注意：这只是临时方案，生产环境必须调用微信接口获取真实 openid
     */
    private String getMD5(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("MD5 计算失败", e);
            return str;
        }
    }
}

