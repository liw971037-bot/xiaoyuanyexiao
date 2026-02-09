package cn.cdutetc.service.impl;

import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.common.util.JwtUtil;
import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.entity.Order;
import cn.cdutetc.entity.User;
import cn.cdutetc.entity.Wallet;
import cn.cdutetc.mapper.OrderMapper;
import cn.cdutetc.mapper.UserMapper;
import cn.cdutetc.mapper.WalletMapper;
import cn.cdutetc.service.UserService;
import cn.cdutetc.vo.UserInfoVO;
import cn.cdutetc.vo.UserLoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务实现
 * 优化说明：合并骑手相关逻辑
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WalletMapper walletMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public UserLoginVO login(UserLoginDTO loginDTO) {
        log.info("========== 用户登录请求开始 ==========");
        log.info("接收到的参数 - code: {}, nickname: {}", loginDTO.getCode(), loginDTO.getNickname());
        
        String openid;
        
        if (loginDTO.getCode().startsWith("openid_")) {
            openid = loginDTO.getCode();
            log.info("✓ 识别为已保存的 openid: {}", openid);
        } else if (loginDTO.getCode().startsWith("test_") || loginDTO.getCode().startsWith("wx_")) {
            openid = loginDTO.getCode();
            log.info("✓ 识别为测试账号: {}", openid);
        } else {
            String md5Hash = getMD5(loginDTO.getNickname());
            openid = "openid_" + md5Hash;
            log.info("✓ 首次登录，基于昵称生成 openid: {}", openid);
        }
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            log.info("✗ 用户不存在，创建新用户");
            try {
                user = new User();
                user.setOpenid(openid);
                user.setNickname(loginDTO.getNickname());
                user.setAvatar(loginDTO.getAvatar());
                user.setRole(1);
                user.setStatus(0);
                userMapper.insert(user);
                log.info("✓ 新用户创建成功: id={}", user.getId());
            } catch (Exception e) {
                // 处理并发插入或已删除用户导致的重复键异常
                if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                    log.warn("⚠ 检测到重复键异常，可能是并发插入或用户已被逻辑删除");
                    
                    // 尝试恢复已删除的用户
                    int restoreCount = userMapper.restoreUserByOpenid(openid, loginDTO.getNickname(), loginDTO.getAvatar());
                    
                    if (restoreCount > 0) {
                        log.info("✓ 用户恢复成功，重新查询用户信息");
                        user = userMapper.selectOne(wrapper);
                    } else {
                        // 如果恢复失败，可能是并发插入，再次查询
                        log.warn("⚠ 恢复失败，尝试重新查询（可能是并发插入）");
                        user = userMapper.selectOne(wrapper);
                        if (user != null) {
                            log.info("✓ 重新查询成功，更新用户信息");
                            user.setNickname(loginDTO.getNickname());
                            user.setAvatar(loginDTO.getAvatar());
                            userMapper.updateById(user);
                        } else {
                            log.error("✗ 无法找到或恢复用户");
                            throw e;
                        }
                    }
                } else {
                    throw e;
                }
            }
        } else {
            log.info("✓ 用户已存在，更新用户信息");
            user.setNickname(loginDTO.getNickname());
            user.setAvatar(loginDTO.getAvatar());
            userMapper.updateById(user);
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        
        UserLoginVO loginVO = new UserLoginVO();
        loginVO.setToken(token);
        
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        loginVO.setUserInfo(userInfoVO);
        
        log.info("========== 登录成功 ==========");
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
        log.info("用户ID: {}, 更新参数: {}", userId, params);
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (params.containsKey("nickname")) {
            user.setNickname((String) params.get("nickname"));
        }
        if (params.containsKey("avatar")) {
            user.setAvatar((String) params.get("avatar"));
        }
        if (params.containsKey("phone")) {
            user.setPhone((String) params.get("phone"));
        }
        
        userMapper.updateById(user);
        
        User updatedUser = userMapper.selectById(userId);
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(updatedUser, userInfoVO);
        
        log.info("====================================");
        return userInfoVO;
    }
    
    // ========== 骑手相关方法实现 ==========
    
    @Override
    @Transactional
    public void applyRiderCertification(Long userId, Map<String, Object> params) {
        log.info("========== 骑手认证申请 ==========");
        log.info("用户ID: {}, 认证信息: {}", userId, params);
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 更新骑手认证信息
        user.setRealName((String) params.get("realName"));
        user.setPhone((String) params.get("phone"));
        user.setIdCard((String) params.get("idCard"));
        user.setIdCardFront((String) params.get("idCardFront"));
        user.setIdCardBack((String) params.get("idCardBack"));
        user.setRole(2); // 设置为骑手角色
        user.setStatus(0); // 设置为待审核状态（0=待审核）
        
        userMapper.updateById(user);
        
        // 创建钱包
        Wallet existWallet = walletMapper.selectByUserId(userId);
        if (existWallet == null) {
            Wallet wallet = new Wallet();
            wallet.setUserId(userId);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setTotalIncome(BigDecimal.ZERO);
            walletMapper.insert(wallet);
            log.info("✓ 已创建骑手钱包");
        }
        
        log.info("✓ 骑手认证申请提交成功，状态设置为待审核(0)");
    }
    
    @Override
    public UserInfoVO getRiderInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 如果用户还不是骑手角色，返回基本信息（状态为3-未认证）
        if (user.getRole() != 2) {
            UserInfoVO userInfoVO = new UserInfoVO();
            BeanUtils.copyProperties(user, userInfoVO);
            userInfoVO.setStatus(3); // 未认证状态
            userInfoVO.setOrderCount(0);
            return userInfoVO;
        }
        
        UserInfoVO userInfoVO = new UserInfoVO();
        BeanUtils.copyProperties(user, userInfoVO);
        
        // 统计骑手已完成的订单数量
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getRiderId, userId);
        orderWrapper.eq(Order::getStatus, 5); // 已完成
        Long deliveryCount = orderMapper.selectCount(orderWrapper);
        userInfoVO.setOrderCount(deliveryCount.intValue());
        
        log.info("骑手信息: userId={}, deliveryCount={}", userId, deliveryCount);
        
        return userInfoVO;
    }
    
    @Override
    public IPage<UserInfoVO> getRiderList(Integer status, Integer page, Integer size) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, 2); // 只查询骑手
        
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        
        IPage<User> userPage = userMapper.selectPage(pageParam, wrapper);
        
        // 转换为VO
        IPage<UserInfoVO> voPage = userPage.convert(user -> {
            UserInfoVO vo = new UserInfoVO();
            BeanUtils.copyProperties(user, vo);
            return vo;
        });
        
        return voPage;
    }
    
    @Override
    @Transactional
    public void auditRiderCertification(Long userId, Integer status, String remark) {
        log.info("========== 审核骑手认证 ==========");
        log.info("用户ID: {}, 审核状态: {}, 备注: {}", userId, status, remark);
        
        User user = userMapper.selectById(userId);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        
        if (status == 1) {
            // 审核通过
            user.setStatus(1); // 已认证状态
            user.setAuditRemark("审核通过");
        } else {
            // 审核拒绝
            user.setStatus(3); // 未认证状态（允许重新提交）
            user.setAuditRemark(remark);
        }
        
        userMapper.updateById(user);
        log.info("✓ 骑手认证审核完成");
    }
    
    @Override
    public void updateRiderStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    @Override
    public Map<String, Object> getRiderTodayStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 今日日期范围
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();
        
        // 统计今日已完成订单数量
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getRiderId, userId);
        orderWrapper.eq(Order::getStatus, 5); // 已完成
        orderWrapper.ge(Order::getCompleteTime, todayStart);
        orderWrapper.lt(Order::getCompleteTime, todayEnd);
        
        List<Order> todayOrders = orderMapper.selectList(orderWrapper);
        
        // 订单数量
        stats.put("orderCount", todayOrders.size());
        
        // 今日收入（配送费总和）
        BigDecimal todayIncome = todayOrders.stream()
                .map(order -> order.getDeliveryFee() != null ? order.getDeliveryFee() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("income", todayIncome.toString());
        
        // 配送距离（暂时返回0，需要实际计算）
        stats.put("distance", "0.0");
        
        log.info("骑手今日统计: userId={}, orderCount={}, income={}", userId, todayOrders.size(), todayIncome);
        
        return stats;
    }
    
    /**
     * 计算字符串的 MD5 值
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

