package cn.cdutetc.service.impl;

import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.common.util.JwtUtil;
import cn.cdutetc.common.util.Md5Util;
import cn.cdutetc.dto.AdminLoginDTO;
import cn.cdutetc.entity.*;
import cn.cdutetc.mapper.*;
import cn.cdutetc.service.AdminService;
import cn.cdutetc.vo.AdminLoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员服务实现类
 */
@Slf4j
@Service
public class AdminServiceImpl implements AdminService {
    
    @Autowired
    private AdminMapper adminMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MerchantMapper merchantMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private PlatformConfigMapper platformConfigMapper;
    
    @Autowired
    private WalletMapper walletMapper;
    
    @Autowired
    private WithdrawApplyMapper withdrawApplyMapper;
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @Autowired
    private BannerMapper bannerMapper;
    
    @Autowired
    private AddressMapper addressMapper;
    
    @Override
    public AdminLoginVO login(AdminLoginDTO dto) {
        // 查询管理员
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, dto.getAccount());
        Admin admin = adminMapper.selectOne(wrapper);
        
        if (admin == null) {
            throw new BusinessException("账号或密码错误");
        }
        
        // 验证密码
        String encryptedPassword = Md5Util.encrypt(dto.getPassword());
        if (!encryptedPassword.equals(admin.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        
        // 生成token
        String token = jwtUtil.generateToken(admin.getId(), "admin");
        
        // 构造返回对象
        AdminLoginVO vo = new AdminLoginVO();
        vo.setToken(token);
        
        AdminLoginVO.AdminInfo info = new AdminLoginVO.AdminInfo();
        info.setId(admin.getId());
        info.setName(admin.getUsername());
        vo.setAdminInfo(info);
        
        return vo;
    }
    
    @Override
    public Map<String, Object> getStatisticsOverview() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计用户总数（只统计学生，role=1）
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getRole, 1);
        Long userCount = userMapper.selectCount(userWrapper);
        stats.put("userCount", userCount);
        
        // 统计商家总数
        Long merchantCount = merchantMapper.selectCount(null);
        stats.put("merchantCount", merchantCount);
        
        // 统计骑手总数（从user表统计，role=2表示骑手）
        LambdaQueryWrapper<User> riderWrapper = new LambdaQueryWrapper<>();
        riderWrapper.eq(User::getRole, 2);
        Long riderCount = userMapper.selectCount(riderWrapper);
        stats.put("riderCount", riderCount);
        
        // 统计订单总数
        Long orderCount = orderMapper.selectCount(null);
        stats.put("orderCount", orderCount);
        
        // 今日数据
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();
        
        // 今日订单数
        LambdaQueryWrapper<Order> todayOrderWrapper = new LambdaQueryWrapper<>();
        todayOrderWrapper.ge(Order::getCreateTime, todayStart);
        todayOrderWrapper.lt(Order::getCreateTime, todayEnd);
        Long todayOrders = orderMapper.selectCount(todayOrderWrapper);
        stats.put("todayOrders", todayOrders);
        
        // 今日营收（已完成订单的商品金额总和）
        LambdaQueryWrapper<Order> todayRevenueWrapper = new LambdaQueryWrapper<>();
        todayRevenueWrapper.eq(Order::getStatus, 5); // 已完成
        todayRevenueWrapper.ge(Order::getCreateTime, todayStart);
        todayRevenueWrapper.lt(Order::getCreateTime, todayEnd);
        List<Order> todayCompletedOrders = orderMapper.selectList(todayRevenueWrapper);
        BigDecimal todayRevenue = todayCompletedOrders.stream()
                .map(order -> order.getGoodsAmount() != null ? order.getGoodsAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("todayRevenue", todayRevenue);
        
        // 今日平台抽成收入（已完成订单的抽成金额总和）
        BigDecimal todayCommission = todayCompletedOrders.stream()
                .map(order -> order.getCommissionAmount() != null ? order.getCommissionAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("todayCommission", todayCommission);
        
        // 累计平台抽成收入（所有已完成订单的抽成金额总和）
        LambdaQueryWrapper<Order> totalCommissionWrapper = new LambdaQueryWrapper<>();
        totalCommissionWrapper.eq(Order::getStatus, 5); // 已完成
        List<Order> allCompletedOrders = orderMapper.selectList(totalCommissionWrapper);
        BigDecimal totalCommission = allCompletedOrders.stream()
                .map(order -> order.getCommissionAmount() != null ? order.getCommissionAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalCommission", totalCommission);
        
        // 今日新增用户
        LambdaQueryWrapper<User> todayUserWrapper = new LambdaQueryWrapper<>();
        todayUserWrapper.eq(User::getRole, 1); // 只统计学生
        todayUserWrapper.ge(User::getCreateTime, todayStart);
        todayUserWrapper.lt(User::getCreateTime, todayEnd);
        Long todayNewUsers = userMapper.selectCount(todayUserWrapper);
        stats.put("todayNewUsers", todayNewUsers);
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getTopMerchants() {
        // 查询所有已完成订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 5); // 已完成
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 按商家分组统计
        Map<Long, BigDecimal> merchantRevenueMap = new HashMap<>();
        Map<Long, Integer> merchantOrderCountMap = new HashMap<>();
        
        for (Order order : orders) {
            Long merchantId = order.getMerchantId();
            BigDecimal goodsAmount = order.getGoodsAmount() != null ? order.getGoodsAmount() : BigDecimal.ZERO;
            merchantRevenueMap.put(merchantId, 
                merchantRevenueMap.getOrDefault(merchantId, BigDecimal.ZERO).add(goodsAmount));
            merchantOrderCountMap.put(merchantId, 
                merchantOrderCountMap.getOrDefault(merchantId, 0) + 1);
        }
        
        // 排序并取TOP10
        List<Map<String, Object>> list = merchantRevenueMap.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(10)
                .map(entry -> {
                    Long merchantId = entry.getKey();
                    Merchant merchant = merchantMapper.selectById(merchantId);
                    
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", merchant != null ? merchant.getName() : "未知商家");
                    map.put("orderCount", merchantOrderCountMap.getOrDefault(merchantId, 0));
                    map.put("revenue", entry.getValue());
                    map.put("rating", 4.5 + Math.random() * 0.5); // 评分暂时模拟
                    return map;
                })
                .collect(Collectors.toList());
        
        return list;
    }
    
    @Override
    public List<Map<String, Object>> getOrderTrend() {
        List<Map<String, Object>> list = new ArrayList<>();
        
        // 查询最近7天的订单
        LocalDateTime weekStart = LocalDate.now().minusDays(6).atStartOfDay();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Order::getCreateTime, weekStart);
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 按日期分组
        Map<String, Long> ordersByDate = orders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd")),
                    Collectors.counting()
                ));
        
        // 生成7天数据
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            
            Map<String, Object> map = new HashMap<>();
            map.put("date", dateStr);
            map.put("count", ordersByDate.getOrDefault(dateStr, 0L));
            list.add(map);
        }
        
        return list;
    }
    
    @Override
    public List<Map<String, Object>> getRevenueTrend() {
        List<Map<String, Object>> list = new ArrayList<>();
        
        // 查询最近7天的已完成订单
        LocalDateTime weekStart = LocalDate.now().minusDays(6).atStartOfDay();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 5); // 已完成
        wrapper.ge(Order::getCreateTime, weekStart);
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 按日期分组统计营收（商品金额）
        Map<String, BigDecimal> revenueByDate = orders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd")),
                    Collectors.reducing(BigDecimal.ZERO, 
                        order -> order.getGoodsAmount() != null ? order.getGoodsAmount() : BigDecimal.ZERO, 
                        BigDecimal::add)
                ));
        
        // 按日期分组统计平台抽成
        Map<String, BigDecimal> commissionByDate = orders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd")),
                    Collectors.reducing(BigDecimal.ZERO, 
                        order -> order.getCommissionAmount() != null ? order.getCommissionAmount() : BigDecimal.ZERO, 
                        BigDecimal::add)
                ));
        
        // 生成7天数据
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            
            Map<String, Object> map = new HashMap<>();
            map.put("date", dateStr);
            map.put("revenue", revenueByDate.getOrDefault(dateStr, BigDecimal.ZERO));
            map.put("commission", commissionByDate.getOrDefault(dateStr, BigDecimal.ZERO));
            list.add(map);
        }
        
        return list;
    }
    
    @Override
    public List<Map<String, Object>> getUserGrowth() {
        List<Map<String, Object>> list = new ArrayList<>();
        
        // 查询最近30天的用户
        LocalDateTime monthStart = LocalDate.now().minusDays(29).atStartOfDay();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(User::getCreateTime, monthStart);
        List<User> users = userMapper.selectList(wrapper);
        
        // 按日期分组
        Map<String, Long> usersByDate = users.stream()
                .collect(Collectors.groupingBy(
                    user -> user.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd")),
                    Collectors.counting()
                ));
        
        // 生成30天数据
        for (int i = 29; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            
            Map<String, Object> map = new HashMap<>();
            map.put("date", dateStr);
            map.put("count", usersByDate.getOrDefault(dateStr, 0L));
            list.add(map);
        }
        
        return list;
    }
    
    @Override
    public List<Map<String, Object>> getOrderStatus() {
        List<Map<String, Object>> list = new ArrayList<>();
        
        // 统计各状态订单数量
        for (int status = 1; status <= 6; status++) {
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getStatus, status);
            Long count = orderMapper.selectCount(wrapper);
            
            Map<String, Object> map = new HashMap<>();
            map.put("name", getStatusText(status));
            map.put("value", count);
            list.add(map);
        }
        
        return list;
    }
    
    @Override
    public Map<String, Object> getUserList(String name, String phone, Integer status, Integer page, Integer size) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (name != null && !name.isEmpty()) {
            wrapper.like(User::getNickname, name);
        }
        if (phone != null && !phone.isEmpty()) {
            wrapper.like(User::getPhone, phone);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        
        IPage<User> result = userMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("avatar", user.getAvatar());
            map.put("name", user.getNickname());
            map.put("phone", user.getPhone());
            map.put("status", user.getStatus());
            map.put("createTime", user.getCreateTime());
            map.put("orderCount", 0);
            map.put("totalAmount", 0);
            return map;
        }).collect(Collectors.toList());
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", result.getTotal());
        
        return resultMap;
    }
    
    @Override
    public Map<String, Object> getUserDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("avatar", user.getAvatar());
        map.put("name", user.getNickname());
        map.put("phone", user.getPhone());
        map.put("status", user.getStatus());
        map.put("createTime", user.getCreateTime());
        map.put("orderCount", 0);
        map.put("totalAmount", 0);
        
        return map;
    }
    
    @Override
    @Transactional
    public void updateUserStatus(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        userMapper.deleteById(id);
    }
    
    @Override
    public Map<String, Object> getMerchantList(String name, String phone, Integer status, Integer page, Integer size) {
        Page<Merchant> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        
        if (name != null && !name.isEmpty()) {
            wrapper.like(Merchant::getName, name);
        }
        if (phone != null && !phone.isEmpty()) {
            wrapper.like(Merchant::getPhone, phone);
        }
        if (status != null) {
            wrapper.eq(Merchant::getStatus, status);
        }
        
        wrapper.orderByDesc(Merchant::getCreateTime);
        
        IPage<Merchant> result = merchantMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream().map(merchant -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", merchant.getId());
            map.put("logo", merchant.getLogo());
            map.put("name", merchant.getName());
            map.put("phone", merchant.getPhone());
            map.put("address", merchant.getAddress());
            map.put("status", merchant.getStatus());
            map.put("orderCount", 0);
            map.put("revenue", 0);
            return map;
        }).collect(Collectors.toList());
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", result.getTotal());
        
        return resultMap;
    }
    
    @Override
    public Map<String, Object> getMerchantDetail(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", merchant.getId());
        map.put("logo", merchant.getLogo());
        map.put("name", merchant.getName());
        map.put("phone", merchant.getPhone());
        map.put("address", merchant.getAddress());
        map.put("businessHours", merchant.getBusinessHours());
        map.put("minPrice", merchant.getMinPrice());
        map.put("deliveryFee", merchant.getDeliveryFee());
        map.put("notice", merchant.getNotice());
        map.put("description", merchant.getDescription());
        map.put("status", merchant.getStatus());
        map.put("createTime", merchant.getCreateTime());
        map.put("orderCount", 0);
        map.put("revenue", 0);
        
        return map;
    }
    
    @Override
    @Transactional
    public void disableMerchant(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        merchant.setStatus(-1);
        merchantMapper.updateById(merchant);
    }
    
    @Override
    @Transactional
    public void enableMerchant(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        merchant.setStatus(1);
        merchantMapper.updateById(merchant);
    }
    
    @Override
    @Transactional
    public void addMerchant(Map<String, Object> params) {
        Merchant merchant = new Merchant();
        merchant.setAccount(params.get("account").toString());
        merchant.setPassword(Md5Util.encrypt(params.get("password").toString()));
        merchant.setName(params.get("name").toString());
        merchant.setPhone(params.get("phone").toString());
        merchant.setAddress(params.getOrDefault("address", "").toString());
        merchant.setBusinessHours(params.getOrDefault("businessHours", "").toString());
        merchant.setMinPrice(Integer.valueOf(params.getOrDefault("minPrice", 0).toString()));
        merchant.setDeliveryFee(Integer.valueOf(params.getOrDefault("deliveryFee", 0).toString()));
        merchant.setNotice(params.getOrDefault("notice", "").toString());
        merchant.setDescription(params.getOrDefault("description", "").toString());
        merchant.setStatus(Integer.valueOf(params.getOrDefault("status", 0).toString()));
        
        if (params.containsKey("logo")) {
            merchant.setLogo(params.get("logo").toString());
        }
        if (params.containsKey("cover")) {
            merchant.setCover(params.get("cover").toString());
        }
        
        merchantMapper.insert(merchant);
    }
    
    @Override
    @Transactional
    public void updateMerchant(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        if (params.containsKey("name")) {
            merchant.setName(params.get("name").toString());
        }
        if (params.containsKey("phone")) {
            merchant.setPhone(params.get("phone").toString());
        }
        if (params.containsKey("address")) {
            merchant.setAddress(params.get("address").toString());
        }
        if (params.containsKey("businessHours")) {
            merchant.setBusinessHours(params.get("businessHours").toString());
        }
        if (params.containsKey("minPrice")) {
            merchant.setMinPrice(Integer.valueOf(params.get("minPrice").toString()));
        }
        if (params.containsKey("deliveryFee")) {
            merchant.setDeliveryFee(Integer.valueOf(params.get("deliveryFee").toString()));
        }
        if (params.containsKey("notice")) {
            merchant.setNotice(params.get("notice").toString());
        }
        if (params.containsKey("description")) {
            merchant.setDescription(params.get("description").toString());
        }
        if (params.containsKey("status")) {
            merchant.setStatus(Integer.valueOf(params.get("status").toString()));
        }
        if (params.containsKey("logo")) {
            merchant.setLogo(params.get("logo").toString());
        }
        if (params.containsKey("cover")) {
            merchant.setCover(params.get("cover").toString());
        }
        if (params.containsKey("password") && !params.get("password").toString().isEmpty()) {
            merchant.setPassword(Md5Util.encrypt(params.get("password").toString()));
        }
        
        merchantMapper.updateById(merchant);
    }
    
    @Override
    @Transactional
    public void deleteMerchant(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        merchantMapper.deleteById(id);
    }
    
    @Override
    public Map<String, Object> getRiderList(String name, String phone, Integer status, Integer page, Integer size) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询骑手角色的用户（role=2）
        wrapper.eq(User::getRole, 2);
        
        if (name != null && !name.isEmpty()) {
            wrapper.like(User::getRealName, name);
        }
        if (phone != null && !phone.isEmpty()) {
            wrapper.like(User::getPhone, phone);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        
        IPage<User> result = userMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("avatar", user.getAvatar());
            map.put("nickname", user.getNickname());
            map.put("name", user.getRealName());
            map.put("phone", user.getPhone());
            map.put("status", user.getStatus());
            map.put("score", user.getScore() != null ? user.getScore() : new BigDecimal("5.00"));
            map.put("orderCount", user.getOrderCount() != null ? user.getOrderCount() : 0);
            map.put("totalIncome", user.getTotalIncome() != null ? user.getTotalIncome() : BigDecimal.ZERO);
            map.put("createTime", user.getCreateTime());
            return map;
        }).collect(Collectors.toList());
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", result.getTotal());
        
        return resultMap;
    }
    
    @Override
    public Map<String, Object> getRiderDetail(Long riderId) {
        User user = userMapper.selectById(riderId);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("avatar", user.getAvatar());
        map.put("nickname", user.getNickname());
        map.put("name", user.getRealName());
        map.put("phone", user.getPhone());
        map.put("idCard", user.getIdCard());
        map.put("idCardFront", user.getIdCardFront());
        map.put("idCardBack", user.getIdCardBack());
        map.put("status", user.getStatus());
        map.put("auditRemark", user.getAuditRemark());
        map.put("score", user.getScore() != null ? user.getScore() : new BigDecimal("5.00"));
        map.put("orderCount", user.getOrderCount() != null ? user.getOrderCount() : 0);
        map.put("totalIncome", user.getTotalIncome() != null ? user.getTotalIncome() : BigDecimal.ZERO);
        map.put("createTime", user.getCreateTime());
        
        // 查询钱包信息
        LambdaQueryWrapper<Wallet> walletWrapper = new LambdaQueryWrapper<>();
        walletWrapper.eq(Wallet::getUserId, riderId);
        Wallet wallet = walletMapper.selectOne(walletWrapper);
        if (wallet != null) {
            BigDecimal balance = wallet.getBalance() != null ? wallet.getBalance() : BigDecimal.ZERO;
            BigDecimal totalIncome = wallet.getTotalIncome() != null ? wallet.getTotalIncome() : BigDecimal.ZERO;
            map.put("pendingAmount", balance);
            map.put("settledAmount", totalIncome.subtract(balance));
        } else {
            map.put("pendingAmount", BigDecimal.ZERO);
            map.put("settledAmount", BigDecimal.ZERO);
        }
        
        log.info("获取骑手详情: riderId={}, avatar={}, idCardFront={}, idCardBack={}", 
                riderId, user.getAvatar(), user.getIdCardFront(), user.getIdCardBack());
        
        return map;
    }
    
    @Override
    public List<Map<String, Object>> getRiderWithdrawList(Long riderId) {
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawApply::getUserId, riderId);
        wrapper.orderByDesc(WithdrawApply::getCreateTime);
        
        List<WithdrawApply> withdraws = withdrawApplyMapper.selectList(wrapper);
        
        return withdraws.stream().map(withdraw -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", withdraw.getId());
            map.put("amount", withdraw.getAmount());
            map.put("status", withdraw.getStatus());
            map.put("createTime", withdraw.getCreateTime());
            map.put("auditTime", withdraw.getAuditTime());
            map.put("remark", withdraw.getRemark());
            return map;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void updateRiderStatus(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        User user = userMapper.selectById(id);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    @Override
    @Transactional
    public void addRider(Map<String, Object> params) {
        User user = new User();
        user.setRole(2); // 骑手角色
        user.setRealName(params.get("name").toString());
        user.setPhone(params.get("phone").toString());
        user.setNickname(params.getOrDefault("nickname", params.get("name")).toString());
        
        if (params.containsKey("idCard")) {
            user.setIdCard(params.get("idCard").toString());
        }
        if (params.containsKey("avatar")) {
            user.setAvatar(params.get("avatar").toString());
        }
        
        user.setStatus(Integer.valueOf(params.getOrDefault("status", 0).toString()));
        user.setScore(new BigDecimal(params.getOrDefault("score", "5.00").toString()));
        user.setOrderCount(0);
        user.setTotalIncome(BigDecimal.ZERO);
        
        userMapper.insert(user);
        
        // 创建钱包
        Wallet wallet = new Wallet();
        wallet.setUserId(user.getId());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setTotalIncome(BigDecimal.ZERO);
        walletMapper.insert(wallet);
    }
    
    @Override
    @Transactional
    public void updateRider(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        User user = userMapper.selectById(id);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        
        if (params.containsKey("name")) {
            user.setRealName(params.get("name").toString());
        }
        if (params.containsKey("nickname")) {
            user.setNickname(params.get("nickname").toString());
        }
        if (params.containsKey("phone")) {
            user.setPhone(params.get("phone").toString());
        }
        if (params.containsKey("idCard")) {
            user.setIdCard(params.get("idCard").toString());
        }
        if (params.containsKey("avatar")) {
            user.setAvatar(params.get("avatar").toString());
        }
        if (params.containsKey("status")) {
            user.setStatus(Integer.valueOf(params.get("status").toString()));
        }
        if (params.containsKey("score")) {
            user.setScore(new BigDecimal(params.get("score").toString()));
        }
        
        userMapper.updateById(user);
    }
    
    @Override
    @Transactional
    public void deleteRider(Long id) {
        User user = userMapper.selectById(id);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        userMapper.deleteById(id);
    }
    
    @Override
    public Map<String, Object> getWithdrawList(Integer status, String riderName, String phone, Integer page, Integer size) {
        Page<WithdrawApply> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        
        // 状态筛选
        if (status != null) {
            wrapper.eq(WithdrawApply::getStatus, status);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(WithdrawApply::getCreateTime);
        
        IPage<WithdrawApply> result = withdrawApplyMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream().map(withdraw -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", withdraw.getId());
            map.put("userId", withdraw.getUserId());
            map.put("amount", withdraw.getAmount());
            map.put("accountType", withdraw.getAccountType());
            map.put("account", withdraw.getAccount());
            map.put("realName", withdraw.getRealName());
            map.put("status", withdraw.getStatus());
            map.put("remark", withdraw.getRemark());
            map.put("createTime", withdraw.getCreateTime());
            map.put("auditTime", withdraw.getAuditTime());
            
            // 查询骑手信息
            User rider = userMapper.selectById(withdraw.getUserId());
            if (rider != null) {
                map.put("riderName", rider.getRealName());
                map.put("phone", rider.getPhone());
                
                // 如果有姓名或手机号筛选，在这里过滤
                if (riderName != null && !riderName.isEmpty()) {
                    if (rider.getRealName() == null || !rider.getRealName().contains(riderName)) {
                        return null;
                    }
                }
                if (phone != null && !phone.isEmpty()) {
                    if (rider.getPhone() == null || !rider.getPhone().contains(phone)) {
                        return null;
                    }
                }
            } else {
                map.put("riderName", "未知");
                map.put("phone", "");
            }
            
            // 状态文本
            String statusText = "";
            switch (withdraw.getStatus()) {
                case 0:
                    statusText = "待审核";
                    break;
                case 1:
                    statusText = "已通过";
                    break;
                case 2:
                    statusText = "已拒绝";
                    break;
            }
            map.put("statusText", statusText);
            
            return map;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", result.getTotal());
        resultMap.put("records", records);
        
        return resultMap;
    }
    
    @Override
    public Map<String, Object> getPendingWithdrawCount() {
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawApply::getStatus, 0);
        Long count = withdrawApplyMapper.selectCount(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        
        return result;
    }
    
    @Override
    @Transactional
    public void approveWithdraw(Long id) {
        WithdrawApply withdraw = withdrawApplyMapper.selectById(id);
        if (withdraw == null) {
            throw new BusinessException("提现申请不存在");
        }
        
        if (withdraw.getStatus() != 0) {
            throw new BusinessException("该提现申请已处理");
        }
        
        withdraw.setStatus(1);
        withdraw.setAuditTime(LocalDateTime.now());
        withdrawApplyMapper.updateById(withdraw);
    }
    
    @Override
    @Transactional
    public void rejectWithdraw(Long id, String remark) {
        WithdrawApply withdraw = withdrawApplyMapper.selectById(id);
        if (withdraw == null) {
            throw new BusinessException("提现申请不存在");
        }
        
        if (withdraw.getStatus() != 0) {
            throw new BusinessException("该提现申请已处理");
        }
        
        // 拒绝提现，需要退回金额到钱包
        Wallet wallet = walletMapper.selectOne(new LambdaQueryWrapper<Wallet>()
                .eq(Wallet::getUserId, withdraw.getUserId()));
        
        if (wallet != null) {
            // 退回冻结金额
            wallet.setBalance(wallet.getBalance().add(withdraw.getAmount()));
            walletMapper.updateById(wallet);
        }
        
        withdraw.setStatus(2);
        withdraw.setRemark(remark);
        withdraw.setAuditTime(LocalDateTime.now());
        withdrawApplyMapper.updateById(withdraw);
    }
    
    @Override
    public Map<String, Object> getOrderList(Integer status, String orderNo, String userName, String merchantName, String startDate, String endDate, Integer page, Integer size) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(Order::getOrderNo, orderNo);
        }
        
        wrapper.orderByDesc(Order::getCreateTime);
        
        IPage<Order> result = orderMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream().map(order -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("goodsAmount", order.getGoodsAmount());
            map.put("deliveryFee", order.getDeliveryFee());
            map.put("totalAmount", order.getTotalAmount());
            map.put("commissionAmount", order.getCommissionAmount() != null ? order.getCommissionAmount() : BigDecimal.ZERO);
            map.put("status", order.getStatus());
            map.put("statusText", getStatusText(order.getStatus()));
            map.put("createTime", order.getCreateTime());
            
            // 查询用户信息
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                map.put("userName", user.getNickname());
            } else {
                map.put("userName", "未知用户");
            }
            
            // 查询商家信息
            Merchant merchant = merchantMapper.selectById(order.getMerchantId());
            if (merchant != null) {
                map.put("merchantName", merchant.getName());
            } else {
                map.put("merchantName", "未知商家");
            }
            
            // 查询骑手信息
            if (order.getRiderId() != null) {
                User rider = userMapper.selectById(order.getRiderId());
                if (rider != null) {
                    map.put("riderName", rider.getRealName() != null ? rider.getRealName() : rider.getNickname());
                } else {
                    map.put("riderName", "未知骑手");
                }
            } else {
                map.put("riderName", "未分配");
            }
            
            return map;
        }).collect(Collectors.toList());
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", result.getTotal());
        
        return resultMap;
    }
    
    @Override
    public Map<String, Object> getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", order.getId());
        map.put("orderNo", order.getOrderNo());
        map.put("goodsAmount", order.getGoodsAmount());
        map.put("deliveryFee", order.getDeliveryFee());
        map.put("totalAmount", order.getTotalAmount());
        map.put("commissionAmount", order.getCommissionAmount() != null ? order.getCommissionAmount() : BigDecimal.ZERO);
        map.put("status", order.getStatus());
        map.put("statusText", getStatusText(order.getStatus()));
        map.put("remark", order.getRemark());
        map.put("createTime", order.getCreateTime());
        map.put("finishTime", order.getCompleteTime());
        
        // 优化说明：从address表查询收货地址信息
        if (order.getAddressId() != null) {
            Address address = addressMapper.selectById(order.getAddressId());
            if (address != null) {
                map.put("address", address.getAddress());
                map.put("receiverName", address.getName());
                map.put("receiverPhone", address.getPhone());
            } else {
                map.put("address", "地址已删除");
                map.put("receiverName", "-");
                map.put("receiverPhone", "-");
            }
        } else {
            map.put("address", "无地址信息");
            map.put("receiverName", "-");
            map.put("receiverPhone", "-");
        }
        
        // 查询用户信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            map.put("userName", user.getNickname());
            map.put("userPhone", user.getPhone());
        } else {
            map.put("userName", "未知用户");
            map.put("userPhone", "-");
        }
        
        // 查询商家信息
        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            map.put("merchantName", merchant.getName());
            map.put("merchantPhone", merchant.getPhone());
        } else {
            map.put("merchantName", "未知商家");
            map.put("merchantPhone", "-");
        }
        
        // 查询骑手信息
        if (order.getRiderId() != null) {
            User rider = userMapper.selectById(order.getRiderId());
            if (rider != null) {
                map.put("riderName", rider.getRealName() != null ? rider.getRealName() : rider.getNickname());
                map.put("riderPhone", rider.getPhone());
            } else {
                map.put("riderName", "未知骑手");
                map.put("riderPhone", "-");
            }
        } else {
            map.put("riderName", "未分配");
            map.put("riderPhone", "-");
        }
        
        // 查询订单项
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        
        List<Map<String, Object>> itemList = items.stream().map(item -> {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("id", item.getId());
            itemMap.put("goodsId", item.getGoodsId());
            itemMap.put("goodsName", item.getGoodsName());
            itemMap.put("goodsImage", item.getGoodsImage());
            itemMap.put("price", item.getPrice());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("totalPrice", item.getTotalPrice());
            return itemMap;
        }).collect(Collectors.toList());
        
        map.put("items", itemList);
        
        // 订单流转记录
        List<Map<String, Object>> timeline = new ArrayList<>();
        
        Map<String, Object> t1 = new HashMap<>();
        t1.put("time", order.getCreateTime());
        t1.put("content", "用户下单");
        timeline.add(t1);
        
        if (order.getAcceptTime() != null) {
            Map<String, Object> t2 = new HashMap<>();
            t2.put("time", order.getAcceptTime());
            t2.put("content", "商家接单");
            timeline.add(t2);
        }
        
        if (order.getDeliveryTime() != null) {
            Map<String, Object> t3 = new HashMap<>();
            t3.put("time", order.getDeliveryTime());
            t3.put("content", "开始配送");
            timeline.add(t3);
        }
        
        if (order.getCompleteTime() != null) {
            Map<String, Object> t4 = new HashMap<>();
            t4.put("time", order.getCompleteTime());
            t4.put("content", "订单完成");
            timeline.add(t4);
        }
        
        map.put("timeline", timeline);
        
        return map;
    }
    
    @Override
    @Transactional
    public void deleteOrder(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        // 删除订单项
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, id);
        orderItemMapper.delete(itemWrapper);
        
        // 删除订单
        orderMapper.deleteById(id);
    }
    
    // 基础设置功能已删除（system_config表已删除）
    // 配置项说明：
    // - 配送费：由各商家在merchant表中单独设置
    // - 平台信息：可在配置文件或前端中设置
    // - 骑手配送费：使用商家设置的配送费
    
    @Override
    @SuppressWarnings("deprecation")
    public Map<String, Object> getBasicSettings() {
        // 返回空配置，避免前端报错
        Map<String, Object> settings = new HashMap<>();
        settings.put("message", "基础设置功能已移除，配置项已迁移到其他位置");
        return settings;
    }
    
    @Override
    @Transactional
    @SuppressWarnings("deprecation")
    public void saveBasicSettings(Map<String, Object> params) {
        // 功能已移除，不做任何操作
        log.warn("基础设置功能已移除，保存操作被忽略");
    }
    
    @Override
    public List<Map<String, Object>> getNoticeList() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Notice::getSort);
        wrapper.orderByDesc(Notice::getCreateTime);
        
        List<Notice> notices = noticeMapper.selectList(wrapper);
        
        return notices.stream().map(notice -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", notice.getId());
            map.put("title", notice.getTitle());
            map.put("content", notice.getContent());
            map.put("type", notice.getType());
            map.put("status", notice.getStatus());
            map.put("sort", notice.getSort());
            map.put("publishTime", notice.getPublishTime());
            map.put("createTime", notice.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void addNotice(Map<String, Object> params) {
        Notice notice = new Notice();
        notice.setTitle(params.get("title").toString());
        notice.setContent(params.get("content").toString());
        notice.setType(Integer.valueOf(params.get("type").toString()));
        notice.setStatus(Integer.valueOf(params.get("status").toString()));
        notice.setSort(Integer.valueOf(params.getOrDefault("sort", 0).toString()));
        
        if (params.containsKey("publishTime")) {
            notice.setPublishTime(LocalDateTime.parse(params.get("publishTime").toString()));
        } else {
            notice.setPublishTime(LocalDateTime.now());
        }
        
        noticeMapper.insert(notice);
    }
    
    @Override
    @Transactional
    public void updateNotice(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        
        if (params.containsKey("title")) {
            notice.setTitle(params.get("title").toString());
        }
        if (params.containsKey("content")) {
            notice.setContent(params.get("content").toString());
        }
        if (params.containsKey("type")) {
            notice.setType(Integer.valueOf(params.get("type").toString()));
        }
        if (params.containsKey("status")) {
            notice.setStatus(Integer.valueOf(params.get("status").toString()));
        }
        if (params.containsKey("sort")) {
            notice.setSort(Integer.valueOf(params.get("sort").toString()));
        }
        if (params.containsKey("publishTime")) {
            notice.setPublishTime(LocalDateTime.parse(params.get("publishTime").toString()));
        }
        
        noticeMapper.updateById(notice);
    }
    
    @Override
    @Transactional
    public void deleteNotice(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        noticeMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void updateNoticeStatus(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        
        notice.setStatus(status);
        noticeMapper.updateById(notice);
    }
    
    @Override
    public List<Map<String, Object>> getBannerList() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Banner::getSort);
        wrapper.orderByDesc(Banner::getCreateTime);
        
        List<Banner> banners = bannerMapper.selectList(wrapper);
        
        return banners.stream().map(banner -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", banner.getId());
            map.put("title", banner.getTitle());
            map.put("image", banner.getImage());
            map.put("link", banner.getLink());
            map.put("type", banner.getType());
            map.put("status", banner.getStatus());
            map.put("sort", banner.getSort());
            map.put("startTime", banner.getStartTime());
            map.put("endTime", banner.getEndTime());
            map.put("createTime", banner.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void addBanner(Map<String, Object> params) {
        Banner banner = new Banner();
        banner.setTitle(params.get("title").toString());
        banner.setImage(params.get("image").toString());
        banner.setLink(params.getOrDefault("link", "").toString());
        banner.setType(Integer.valueOf(params.get("type").toString()));
        banner.setStatus(Integer.valueOf(params.get("status").toString()));
        banner.setSort(Integer.valueOf(params.getOrDefault("sort", 0).toString()));
        
        if (params.containsKey("startTime")) {
            banner.setStartTime(LocalDateTime.parse(params.get("startTime").toString()));
        }
        if (params.containsKey("endTime")) {
            banner.setEndTime(LocalDateTime.parse(params.get("endTime").toString()));
        }
        
        bannerMapper.insert(banner);
    }
    
    @Override
    @Transactional
    public void updateBanner(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        
        if (params.containsKey("title")) {
            banner.setTitle(params.get("title").toString());
        }
        if (params.containsKey("image")) {
            banner.setImage(params.get("image").toString());
        }
        if (params.containsKey("link")) {
            banner.setLink(params.get("link").toString());
        }
        if (params.containsKey("type")) {
            banner.setType(Integer.valueOf(params.get("type").toString()));
        }
        if (params.containsKey("status")) {
            banner.setStatus(Integer.valueOf(params.get("status").toString()));
        }
        if (params.containsKey("sort")) {
            banner.setSort(Integer.valueOf(params.get("sort").toString()));
        }
        if (params.containsKey("startTime")) {
            banner.setStartTime(LocalDateTime.parse(params.get("startTime").toString()));
        }
        if (params.containsKey("endTime")) {
            banner.setEndTime(LocalDateTime.parse(params.get("endTime").toString()));
        }
        
        bannerMapper.updateById(banner);
    }
    
    @Override
    @Transactional
    public void deleteBanner(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        bannerMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void updateBannerStatus(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        
        banner.setStatus(status);
        bannerMapper.updateById(banner);
    }
    
    private String getStatusText(Integer status) {
        switch (status) {
            case 1: return "待接单";
            case 2: return "待出餐";
            case 3: return "待配送";
            case 4: return "配送中";
            case 5: return "已完成";
            case 6: return "已取消";
            default: return "未知";
        }
    }
    
    @Override
    @Transactional
    public void approveRiderCertification(Long riderId) {
        User user = userMapper.selectById(riderId);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        
        if (user.getStatus() != 0) {
            throw new BusinessException("骑手状态不是待审核");
        }
        
        // 更新状态为正常
        user.setStatus(1);
        user.setAuditRemark("审核通过");
        userMapper.updateById(user);
        
        log.info("骑手{}认证审核通过", riderId);
    }
    
    @Override
    @Transactional
    public void rejectRiderCertification(Long riderId, String remark) {
        User user = userMapper.selectById(riderId);
        if (user == null || user.getRole() != 2) {
            throw new BusinessException("骑手不存在");
        }
        
        if (user.getStatus() != 0) {
            throw new BusinessException("骑手状态不是待审核");
        }
        
        // 更新状态为未认证，允许重新提交
        user.setStatus(3);
        user.setAuditRemark(remark);
        userMapper.updateById(user);
        
        log.info("骑手{}认证审核拒绝，原因：{}", riderId, remark);
    }
    
    @Override
    public Map<String, Object> getPlatformConfig() {
        LambdaQueryWrapper<PlatformConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.last("LIMIT 1");
        PlatformConfig config = platformConfigMapper.selectOne(wrapper);
        
        // 如果没有配置，返回默认值
        if (config == null) {
            config = new PlatformConfig();
            config.setMinDeliveryFee(new BigDecimal("2.00"));
            config.setCommissionRate(new BigDecimal("5.00"));
            platformConfigMapper.insert(config);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("minDeliveryFee", config.getMinDeliveryFee());
        result.put("commissionRate", config.getCommissionRate());
        return result;
    }
    
    @Override
    @Transactional
    public void updatePlatformConfig(Map<String, Object> params) {
        LambdaQueryWrapper<PlatformConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.last("LIMIT 1");
        PlatformConfig config = platformConfigMapper.selectOne(wrapper);
        
        if (config == null) {
            config = new PlatformConfig();
        }
        
        if (params.containsKey("minDeliveryFee")) {
            BigDecimal minDeliveryFee = new BigDecimal(params.get("minDeliveryFee").toString());
            if (minDeliveryFee.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("配送费最低价格不能为负数");
            }
            config.setMinDeliveryFee(minDeliveryFee);
        }
        
        if (params.containsKey("commissionRate")) {
            BigDecimal commissionRate = new BigDecimal(params.get("commissionRate").toString());
            if (commissionRate.compareTo(BigDecimal.ZERO) < 0 || commissionRate.compareTo(new BigDecimal("100")) > 0) {
                throw new BusinessException("抽成比例必须在0-100之间");
            }
            config.setCommissionRate(commissionRate);
        }
        
        if (config.getId() == null) {
            platformConfigMapper.insert(config);
        } else {
            platformConfigMapper.updateById(config);
        }
        
        log.info("平台配置更新成功：{}", params);
    }
}

