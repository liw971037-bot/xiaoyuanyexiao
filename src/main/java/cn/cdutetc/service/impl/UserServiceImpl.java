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
        // 注意：实际项目中需要调用微信接口获取 openid
        // 这里为了演示，使用 code 作为 openid
        String openid = "wx_" + loginDTO.getCode();
        
        // 查询用户是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(wrapper);
        
        // 如果用户不存在，创建新用户
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname(loginDTO.getNickname());
            user.setAvatar(loginDTO.getAvatar());
            user.setRole(1); // 默认角色：学生
            user.setStatus(0); // 默认状态：正常
            userMapper.insert(user);
        } else {
            // 更新用户信息
            user.setNickname(loginDTO.getNickname());
            user.setAvatar(loginDTO.getAvatar());
            userMapper.updateById(user);
        }
        
        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        
        // 构造返回结果
        UserLoginVO loginVO = new UserLoginVO();
        loginVO.setToken(token);
        
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        loginVO.setUserInfo(userInfoVO);
        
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
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 更新昵称
        if (params.containsKey("nickname")) {
            user.setNickname((String) params.get("nickname"));
        }
        
        // 更新头像
        if (params.containsKey("avatar")) {
            user.setAvatar((String) params.get("avatar"));
        }
        
        // 更新手机号
        if (params.containsKey("phone")) {
            user.setPhone((String) params.get("phone"));
        }
        
        userMapper.updateById(user);
        
        // 返回更新后的用户信息
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        return userInfoVO;
    }
}

