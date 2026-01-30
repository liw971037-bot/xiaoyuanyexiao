package cn.cdutetc.service.impl;

import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.common.util.JwtUtil;
import cn.cdutetc.dto.RiderCertificationDTO;
import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.dto.WithdrawApplyDTO;
import cn.cdutetc.entity.*;
import cn.cdutetc.mapper.*;
import cn.cdutetc.service.RiderService;
import cn.cdutetc.vo.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 骑手服务实现
 */
@Slf4j
@Service
public class RiderServiceImpl implements RiderService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private WalletMapper walletMapper;
    
    @Autowired
    private WalletFlowMapper walletFlowMapper;
    
    @Autowired
    private WithdrawApplyMapper withdrawApplyMapper;
    
    @Autowired
    private RiderMapper riderMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public UserLoginVO login(UserLoginDTO loginDTO) {
        // TODO: 生产环境必须调用微信 API 获取真实 openid
        // API: https://api.weixin.qq.com/sns/jscode2session
        // 参数: appid, secret, js_code, grant_type=authorization_code
        
        String openid;
        
        // 开发阶段的临时方案：
        // 1. 如果传入的是已保存的 openid（以 "openid_" 开头），直接使用
        // 2. 如果是测试账号（以 "test_" 或 "rider_" 开头），直接使用
        // 3. 否则，基于昵称生成固定的 openid（确保同一用户每次登录 openid 相同）
        
        if (loginDTO.getCode().startsWith("openid_")) {
            // 前端传入的是已保存的 openid
            openid = loginDTO.getCode();
            log.info("使用已保存的 openid: {}", openid);
        } else if (loginDTO.getCode().startsWith("test_") || loginDTO.getCode().startsWith("rider_")) {
            // 测试账号
            openid = loginDTO.getCode();
            log.info("使用测试账号: {}", openid);
        } else {
            // 基于昵称生成固定的 openid（开发阶段临时方案）
            // 注意：这样同一昵称的用户会被识别为同一人
            openid = "openid_" + getMD5(loginDTO.getNickname());
            log.info("基于昵称生成 openid: nickname={}, openid={}", loginDTO.getNickname(), openid);
        }
        
        // 查询骑手是否存在
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getOpenid, openid);
        Rider rider = riderMapper.selectOne(wrapper);
        
        // 如果骑手不存在，创建新骑手（未认证状态）
        if (rider == null) {
            rider = new Rider();
            rider.setOpenid(openid);
            rider.setNickname(loginDTO.getNickname());
            rider.setAvatar(loginDTO.getAvatar());
            rider.setStatus(3); // 状态：3-未认证（需要上传身份证）
            rider.setScore(new BigDecimal("5.00")); // 默认评分
            rider.setOrderCount(0);
            rider.setTotalIncome(BigDecimal.ZERO);
            riderMapper.insert(rider);
            
            log.info("创建新骑手: id={}, openid={}, nickname={}", rider.getId(), openid, loginDTO.getNickname());
            
            // 创建钱包
            Wallet wallet = new Wallet();
            wallet.setRiderId(rider.getId());
            wallet.setUserId(rider.getId());
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setTotalIncome(BigDecimal.ZERO);
            wallet.setPendingAmount(BigDecimal.ZERO);
            wallet.setSettledAmount(BigDecimal.ZERO);
            wallet.setWithdrawableAmount(BigDecimal.ZERO);
            wallet.setTotalAmount(BigDecimal.ZERO);
            walletMapper.insert(wallet);
        } else {
            // 只更新昵称和头像，不改变认证状态
            rider.setNickname(loginDTO.getNickname());
            rider.setAvatar(loginDTO.getAvatar());
            riderMapper.updateById(rider);
            
            log.info("骑手已存在，更新信息: id={}, openid={}, status={}", rider.getId(), openid, rider.getStatus());
        }
        
        // 生成 Token
        String token = jwtUtil.generateToken(rider.getId(), 2); // role=2表示骑手
        
        // 构造返回结果
        UserLoginVO loginVO = new UserLoginVO();
        loginVO.setToken(token);
        
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(rider.getId());
        userInfoVO.setOpenid(rider.getOpenid());
        userInfoVO.setNickname(rider.getNickname());
        userInfoVO.setAvatar(rider.getAvatar());
        userInfoVO.setPhone(rider.getPhone());
        userInfoVO.setRole(2); // 骑手
        userInfoVO.setStatus(rider.getStatus());
        userInfoVO.setScore(rider.getScore());
        userInfoVO.setDeliveryCount(rider.getOrderCount());
        loginVO.setUserInfo(userInfoVO);
        
        return loginVO;
    }
    
    @Override
    public UserInfoVO getRiderInfo(Long riderId) {
        // 查询骑手信息
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException("骑手不存在");
        }
        
        // 构造返回结果
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(rider.getId());
        userInfoVO.setOpenid(rider.getOpenid());
        userInfoVO.setNickname(rider.getNickname());
        userInfoVO.setAvatar(rider.getAvatar());
        userInfoVO.setPhone(rider.getPhone());
        userInfoVO.setRole(2); // 骑手
        userInfoVO.setStatus(rider.getStatus());
        userInfoVO.setScore(rider.getScore());
        userInfoVO.setDeliveryCount(rider.getOrderCount());
        
        // 添加审核备注（如果有）
        if (rider.getAuditRemark() != null) {
            userInfoVO.setAuditRemark(rider.getAuditRemark());
        }
        
        log.info("获取骑手信息: riderId={}, status={}", riderId, rider.getStatus());
        
        return userInfoVO;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAvatar(Long riderId, String avatar) {
        // 查询骑手
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException("骑手不存在");
        }
        
        // 更新头像
        rider.setAvatar(avatar);
        riderMapper.updateById(rider);
        
        log.info("骑手{}更新头像: {}", riderId, avatar);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void certification(Long riderId, RiderCertificationDTO certificationDTO) {
        // 查询骑手
        Rider rider = riderMapper.selectById(riderId);
        if (rider == null) {
            throw new BusinessException("骑手不存在");
        }
        
        // 检查是否已经认证过
        if (rider.getStatus() != null && rider.getStatus() != 3) {
            throw new BusinessException("您已提交认证，请勿重复提交");
        }
        
        // 更新骑手认证信息
        rider.setName(certificationDTO.getName());
        rider.setPhone(certificationDTO.getPhone());
        rider.setIdCard(certificationDTO.getIdCard());
        rider.setIdCardFront(certificationDTO.getIdCardFront());
        rider.setIdCardBack(certificationDTO.getIdCardBack());
        rider.setStatus(0); // 状态改为待审核
        rider.setAuditRemark(null); // 清空之前的审核备注
        
        riderMapper.updateById(rider);
        
        log.info("骑手{}提交认证信息", riderId);
    }
    
    @Override
    public List<RiderGrabOrderVO> getGrabOrderList() {
        // 查询待配送的订单（状态为3：待配送）
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 3);
        wrapper.isNull(Order::getRiderId);
        wrapper.orderByAsc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(order -> {
            RiderGrabOrderVO vo = new RiderGrabOrderVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setMerchantName(order.getMerchantName());
            vo.setMerchantAddress(order.getMerchantAddress());
            vo.setMerchantPhone(order.getMerchantPhone());
            vo.setReceiverAddress(order.getReceiverAddress());
            vo.setDeliveryFee(order.getDeliveryFee());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setCreateTime(order.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grabOrder(Long riderId, Long orderId) {
        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 3) {
            throw new BusinessException("订单状态不允许抢单");
        }
        
        if (order.getRiderId() != null) {
            throw new BusinessException("订单已被抢");
        }
        
        // 更新订单
        order.setRiderId(riderId);
        order.setStatus(4); // 配送中
        
        // 查询骑手信息
        Rider rider = riderMapper.selectById(riderId);
        if (rider != null) {
            order.setRiderName(rider.getNickname());
            order.setRiderPhone(rider.getPhone());
        }
        
        int result = orderMapper.updateById(order);
        if (result == 0) {
            throw new BusinessException("抢单失败，订单可能已被抢");
        }
        
        // 更新骑手配送单量
        if (rider != null) {
            Integer currentCount = rider.getOrderCount() != null ? rider.getOrderCount() : 0;
            rider.setOrderCount(currentCount + 1);
            riderMapper.updateById(rider);
        }
    }
    
    @Override
    public List<OrderListVO> getDeliveryOrderList(Long riderId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getRiderId, riderId);
        wrapper.eq(Order::getStatus, 4); // 配送中
        wrapper.orderByDesc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(order -> {
            OrderListVO vo = new OrderListVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setMerchantName(order.getMerchantName());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setStatus(order.getStatus());
            vo.setStatusText("配送中");
            vo.setCreateTime(order.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<OrderListVO> getCompletedOrderList(Long riderId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getRiderId, riderId);
        wrapper.eq(Order::getStatus, 5); // 已完成
        wrapper.orderByDesc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(order -> {
            OrderListVO vo = new OrderListVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setMerchantName(order.getMerchantName());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setStatus(order.getStatus());
            vo.setStatusText("已完成");
            vo.setCreateTime(order.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public OrderDetailVO getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return null;
        }
        
        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(getStatusText(order.getStatus()));
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markPickedUp(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 4) {
            throw new BusinessException("订单状态不正确");
        }
        
        // 这里可以添加更多状态，比如"已取餐"状态
        // 暂时保持配送中状态
        log.info("订单{}已取餐", orderId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markDelivered(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 4) {
            throw new BusinessException("订单状态不正确");
        }
        
        // 更新订单状态为已完成
        order.setStatus(5);
        orderMapper.updateById(order);
        
        // 更新骑手钱包
        LambdaQueryWrapper<Wallet> walletWrapper = new LambdaQueryWrapper<>();
        walletWrapper.eq(Wallet::getUserId, order.getRiderId());
        Wallet wallet = walletMapper.selectOne(walletWrapper);
        
        if (wallet != null) {
            BigDecimal deliveryFee = order.getDeliveryFee();
            BigDecimal currentTotalIncome = wallet.getTotalIncome() != null ? wallet.getTotalIncome() : BigDecimal.ZERO;
            BigDecimal currentWithdrawableAmount = wallet.getWithdrawableAmount() != null ? wallet.getWithdrawableAmount() : BigDecimal.ZERO;
            wallet.setTotalIncome(currentTotalIncome.add(deliveryFee));
            wallet.setWithdrawableAmount(currentWithdrawableAmount.add(deliveryFee));
            walletMapper.updateById(wallet);
            
            // 添加流水记录
            WalletFlow flow = new WalletFlow();
            flow.setWalletId(wallet.getId());
            flow.setOrderId(order.getId());
            flow.setOrderNo(order.getOrderNo());
            flow.setAmount(deliveryFee);
            flow.setType(1); // 收入
            flow.setRemark("配送收入");
            walletFlowMapper.insert(flow);
        }
    }
    
    @Override
    public RiderWalletVO getWallet(Long riderId) {
        LambdaQueryWrapper<Wallet> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wallet::getUserId, riderId);
        Wallet wallet = walletMapper.selectOne(wrapper);
        
        if (wallet == null) {
            return null;
        }
        
        RiderWalletVO vo = new RiderWalletVO();
        BeanUtils.copyProperties(wallet, vo);
        return vo;
    }
    
    @Override
    public List<WalletFlowVO> getWalletFlow(Long riderId, LocalDate startDate, LocalDate endDate) {
        // 查询钱包
        LambdaQueryWrapper<Wallet> walletWrapper = new LambdaQueryWrapper<>();
        walletWrapper.eq(Wallet::getUserId, riderId);
        Wallet wallet = walletMapper.selectOne(walletWrapper);
        
        if (wallet == null) {
            return Collections.emptyList();
        }
        
        // 查询流水
        LambdaQueryWrapper<WalletFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WalletFlow::getWalletId, wallet.getId());
        
        if (startDate != null) {
            wrapper.ge(WalletFlow::getCreateTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(WalletFlow::getCreateTime, endDate.plusDays(1).atStartOfDay());
        }
        
        wrapper.orderByDesc(WalletFlow::getCreateTime);
        
        List<WalletFlow> flows = walletFlowMapper.selectList(wrapper);
        
        return flows.stream().map(flow -> {
            WalletFlowVO vo = new WalletFlowVO();
            BeanUtils.copyProperties(flow, vo);
            vo.setTypeText(flow.getType() == 1 ? "收入" : "提现");
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyWithdraw(Long riderId, WithdrawApplyDTO withdrawDTO) {
        // 查询钱包
        LambdaQueryWrapper<Wallet> walletWrapper = new LambdaQueryWrapper<>();
        walletWrapper.eq(Wallet::getUserId, riderId);
        Wallet wallet = walletMapper.selectOne(walletWrapper);
        
        if (wallet == null) {
            throw new BusinessException("钱包不存在");
        }
        
        if (wallet.getWithdrawableAmount() == null || wallet.getWithdrawableAmount().compareTo(withdrawDTO.getAmount()) < 0) {
            throw new BusinessException("可提现金额不足");
        }
        
        // 创建提现申请
        WithdrawApply apply = new WithdrawApply();
        apply.setRiderId(riderId);
        apply.setUserId(riderId);
        apply.setAmount(withdrawDTO.getAmount());
        apply.setAccountType(withdrawDTO.getAccountType());
        apply.setAccount(withdrawDTO.getAccount());
        apply.setRealName(withdrawDTO.getRealName());
        apply.setStatus(0); // 待审核
        withdrawApplyMapper.insert(apply);
        
        // 扣减可提现金额
        BigDecimal currentWithdrawable = wallet.getWithdrawableAmount() != null ? wallet.getWithdrawableAmount() : BigDecimal.ZERO;
        wallet.setWithdrawableAmount(currentWithdrawable.subtract(withdrawDTO.getAmount()));
        walletMapper.updateById(wallet);
        
        // 添加流水记录
        WalletFlow flow = new WalletFlow();
        flow.setWalletId(wallet.getId());
        flow.setAmount(withdrawDTO.getAmount());
        flow.setType(2); // 提现
        flow.setRemark("提现申请");
        walletFlowMapper.insert(flow);
    }
    
    @Override
    public RiderTodayStatsVO getTodayStats(Long riderId) {
        RiderTodayStatsVO stats = new RiderTodayStatsVO();
        
        // 获取今天的开始和结束时间
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().plusDays(1).atStartOfDay();
        
        // 查询今日已完成订单
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getRiderId, riderId);
        orderWrapper.eq(Order::getStatus, 5); // 已完成
        orderWrapper.ge(Order::getUpdateTime, startOfDay);
        orderWrapper.lt(Order::getUpdateTime, endOfDay);
        
        List<Order> todayOrders = orderMapper.selectList(orderWrapper);
        
        // 统计订单数
        stats.setOrderCount(todayOrders.size());
        
        // 统计收入
        BigDecimal totalIncome = todayOrders.stream()
                .map(Order::getDeliveryFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.setIncome(totalIncome);
        
        // 统计配送距离（这里简化处理，每单按2公里计算，实际应该根据真实距离）
        BigDecimal totalDistance = BigDecimal.valueOf(todayOrders.size() * 2.0);
        stats.setDistance(totalDistance);
        
        return stats;
    }
    
    @Override
    public List<WithdrawRecordVO> getWithdrawList(Long riderId) {
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawApply::getRiderId, riderId);
        wrapper.orderByDesc(WithdrawApply::getCreateTime);
        
        List<WithdrawApply> applies = withdrawApplyMapper.selectList(wrapper);
        
        return applies.stream().map(apply -> {
            WithdrawRecordVO vo = new WithdrawRecordVO();
            BeanUtils.copyProperties(apply, vo);
            
            // 设置状态文本
            switch (apply.getStatus()) {
                case 0:
                    vo.setStatusText("待审核");
                    break;
                case 1:
                    vo.setStatusText("已通过");
                    break;
                case 2:
                    vo.setStatusText("已拒绝");
                    break;
                default:
                    vo.setStatusText("未知");
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取订单状态文本
     */
    private String getStatusText(Integer status) {
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(1, "待接单");
        statusMap.put(2, "待出餐");
        statusMap.put(3, "待配送");
        statusMap.put(4, "配送中");
        statusMap.put(5, "已完成");
        statusMap.put(6, "已取消");
        return statusMap.getOrDefault(status, "未知");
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

