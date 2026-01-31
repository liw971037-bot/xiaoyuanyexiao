package cn.cdutetc.service.impl;

import cn.cdutetc.common.context.BaseContext;
import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.common.util.JwtUtil;
import cn.cdutetc.common.util.Md5Util;
import cn.cdutetc.dto.MerchantLoginDTO;
import cn.cdutetc.entity.*;
import cn.cdutetc.mapper.*;
import cn.cdutetc.service.MerchantManageService;
import cn.cdutetc.vo.MerchantLoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
 * 商家管理服务实现类
 */
@Service
public class MerchantManageServiceImpl implements MerchantManageService {
    
    @Autowired
    private MerchantMapper merchantMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private GoodsCategoryMapper goodsCategoryMapper;
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AddressMapper addressMapper;
    
    @Autowired
    private PlatformConfigMapper platformConfigMapper;
    
    @Override
    public MerchantLoginVO login(MerchantLoginDTO dto) {
        // 查询商家 - 使用 account 字段
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getAccount, dto.getAccount());
        Merchant merchant = merchantMapper.selectOne(wrapper);
        
        if (merchant == null) {
            throw new BusinessException("账号或密码错误");
        }
        
        // 验证密码
        String encryptedPassword = Md5Util.encrypt(dto.getPassword());
        if (!encryptedPassword.equals(merchant.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        
        // 检查商家状态
        if (merchant.getStatus() != 1) {
            throw new BusinessException("商家账号未激活或已被禁用");
        }
        
        // 生成token
        String token = jwtUtil.generateToken(merchant.getId(), "merchant");
        
        // 构造返回对象
        MerchantLoginVO vo = new MerchantLoginVO();
        vo.setToken(token);
        
        MerchantLoginVO.MerchantInfo info = new MerchantLoginVO.MerchantInfo();
        info.setId(merchant.getId());
        info.setName(merchant.getName());
        info.setPhone(merchant.getPhone());
        info.setLogo(merchant.getLogo());
        vo.setMerchantInfo(info);
        
        return vo;
    }
    
    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        // 今日订单数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<Order> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(Order::getMerchantId, merchantId);
        todayWrapper.ge(Order::getCreateTime, todayStart);
        Long todayOrders = orderMapper.selectCount(todayWrapper);
        stats.put("todayOrders", todayOrders);
        
        // 今日营收
        List<Order> todayOrderList = orderMapper.selectList(todayWrapper);
        BigDecimal todayRevenue = todayOrderList.stream()
                .filter(o -> o.getStatus() == 5) // 5-已完成
                .map(Order::getGoodsAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("todayRevenue", todayRevenue);
        
        // 商品总数
        LambdaQueryWrapper<Goods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(Goods::getMerchantId, merchantId);
        Long totalGoods = goodsMapper.selectCount(goodsWrapper);
        stats.put("totalGoods", totalGoods);
        
        // 待处理订单数
        LambdaQueryWrapper<Order> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Order::getMerchantId, merchantId);
        pendingWrapper.eq(Order::getStatus, 1); // 待接单
        Long pendingOrders = orderMapper.selectCount(pendingWrapper);
        stats.put("pendingOrders", pendingOrders);
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getPendingOrders() {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        // 查询待接单的订单
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId);
        wrapper.eq(Order::getStatus, 1); // 待接单
        wrapper.orderByDesc(Order::getCreateTime);
        wrapper.last("LIMIT 10");
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(order -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("totalAmount", order.getTotalAmount());
            map.put("remark", order.getRemark());
            map.put("createTime", order.getCreateTime());
            
            // 查询用户信息
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                map.put("userName", user.getNickname());
            }
            
            return map;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void acceptOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不正确");
        }
        
        order.setStatus(2); // 待出餐
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional
    public void rejectOrder(Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不正确");
        }
        
        order.setStatus(6); // 已取消
        order.setRemark(reason);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        // 恢复库存
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        
        for (OrderItem item : orderItems) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods != null) {
                goods.setStock(goods.getStock() + item.getQuantity());
                goods.setSales(goods.getSales() - item.getQuantity());
                goodsMapper.updateById(goods);
            }
        }
    }
    
    @Override
    @Transactional
    public void markOrderReady(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("订单状态不正确");
        }
        
        order.setStatus(3); // 配送中
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    @Override
    public List<Map<String, Object>> getCategoryList() {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        // 只查询当前商家的分类
        LambdaQueryWrapper<GoodsCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodsCategory::getMerchantId, merchantId);
        wrapper.orderByAsc(GoodsCategory::getSort);
        List<GoodsCategory> categories = goodsCategoryMapper.selectList(wrapper);
        
        return categories.stream().map(category -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", category.getId());
            map.put("name", category.getName());
            map.put("sort", category.getSort());
            map.put("status", category.getStatus());
            map.put("createTime", category.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void addCategory(Map<String, Object> params) {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        GoodsCategory category = new GoodsCategory();
        category.setMerchantId(merchantId);
        category.setName(params.get("name").toString());
        category.setSort(Integer.valueOf(params.get("sort").toString()));
        category.setStatus(Integer.valueOf(params.get("status").toString()));
        goodsCategoryMapper.insert(category);
    }
    
    @Override
    @Transactional
    public void updateCategory(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        GoodsCategory category = goodsCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        category.setName(params.get("name").toString());
        category.setSort(Integer.valueOf(params.get("sort").toString()));
        category.setStatus(Integer.valueOf(params.get("status").toString()));
        goodsCategoryMapper.updateById(category);
    }
    
    @Override
    @Transactional
    public void deleteCategory(Long id) {
        goodsCategoryMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void updateCategoryStatus(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        GoodsCategory category = goodsCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        category.setStatus(status);
        goodsCategoryMapper.updateById(category);
    }
    
    @Override
    public Map<String, Object> getGoodsList(String name, Long categoryId, Integer status, Integer page, Integer size) {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        Page<Goods> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询当前商家的商品
        wrapper.eq(Goods::getMerchantId, merchantId);
        
        if (name != null && !name.isEmpty()) {
            wrapper.like(Goods::getName, name);
        }
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Goods::getStatus, status);
        }
        
        wrapper.orderByDesc(Goods::getCreateTime);
        
        IPage<Goods> result = goodsMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> records = result.getRecords().stream().map(goods -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", goods.getId());
            map.put("name", goods.getName());
            map.put("image", goods.getImage());
            map.put("price", goods.getPrice());
            map.put("stock", goods.getStock());
            map.put("sales", goods.getSales());
            map.put("status", goods.getStatus());
            map.put("categoryId", goods.getCategoryId());
            
            // 查询分类名称
            GoodsCategory category = goodsCategoryMapper.selectById(goods.getCategoryId());
            if (category != null) {
                map.put("categoryName", category.getName());
            }
            
            return map;
        }).collect(Collectors.toList());
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", result.getTotal());
        resultMap.put("pages", result.getPages());
        resultMap.put("current", result.getCurrent());
        
        return resultMap;
    }
    
    @Override
    @Transactional
    public void addGoods(Map<String, Object> params) {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        Goods goods = new Goods();
        goods.setMerchantId(merchantId);
        goods.setName(params.get("name").toString());
        goods.setCategoryId(Long.valueOf(params.get("categoryId").toString()));
        goods.setImage(params.get("image").toString());
        goods.setPrice(new BigDecimal(params.get("price").toString()));
        goods.setStock(Integer.valueOf(params.get("stock").toString()));
        
        // 处理可能为null的description
        Object description = params.get("description");
        goods.setDescription(description != null ? description.toString() : "");
        
        goods.setStatus(Integer.valueOf(params.get("status").toString()));
        goods.setSales(0);
        goodsMapper.insert(goods);
    }
    
    @Override
    @Transactional
    public void updateGoods(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        
        goods.setName(params.get("name").toString());
        goods.setCategoryId(Long.valueOf(params.get("categoryId").toString()));
        goods.setImage(params.get("image").toString());
        goods.setPrice(new BigDecimal(params.get("price").toString()));
        goods.setStock(Integer.valueOf(params.get("stock").toString()));
        
        // 处理可能为null的description
        Object description = params.get("description");
        goods.setDescription(description != null ? description.toString() : "");
        
        goods.setStatus(Integer.valueOf(params.get("status").toString()));
        goodsMapper.updateById(goods);
    }
    
    @Override
    @Transactional
    public void deleteGoods(Long id) {
        goodsMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void updateGoodsStatus(Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        
        goods.setStatus(status);
        goodsMapper.updateById(goods);
    }
    
    @Override
    public Map<String, Object> getOrderList(Integer status, String orderNo, String userName, String startDate, String endDate, Integer page, Integer size) {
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
            map.put("totalAmount", order.getTotalAmount());
            map.put("status", order.getStatus());
            map.put("statusText", getStatusText(order.getStatus()));
            map.put("remark", order.getRemark());
            map.put("createTime", order.getCreateTime());
            
            // 查询用户信息
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                map.put("userName", user.getNickname());
            }
            
            // 查询订单项
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
            map.put("items", items);
            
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
        map.put("totalAmount", order.getTotalAmount());
        map.put("goodsAmount", order.getGoodsAmount());
        map.put("deliveryFee", order.getDeliveryFee());
        map.put("status", order.getStatus());
        map.put("statusText", getStatusText(order.getStatus()));
        map.put("remark", order.getRemark());
        map.put("createTime", order.getCreateTime());
        
        // 优化说明：从address表查询收货地址信息
        if (order.getAddressId() != null) {
            Address address = addressMapper.selectById(order.getAddressId());
            if (address != null) {
                map.put("address", address.getAddress());
                map.put("receiverName", address.getName());
                map.put("receiverPhone", address.getPhone());
            }
        }
        
        // 查询用户信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            map.put("userName", user.getNickname());
            map.put("userPhone", user.getPhone());
        }
        
        // 查询订单项
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
        map.put("items", items);
        
        return map;
    }
    
    @Override
    public Map<String, Object> getShopInfo() {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        Map<String, Object> shop = new HashMap<>();
        shop.put("id", merchant.getId());
        shop.put("name", merchant.getName());
        shop.put("logo", merchant.getLogo());
        shop.put("cover", merchant.getCover());
        shop.put("phone", merchant.getPhone());
        shop.put("address", merchant.getAddress());
        shop.put("businessHours", merchant.getBusinessHours());
        shop.put("minPrice", merchant.getMinPrice());
        shop.put("deliveryFee", merchant.getDeliveryFee());
        shop.put("notice", merchant.getNotice());
        shop.put("description", merchant.getDescription());
        shop.put("status", merchant.getStatus());
        
        return shop;
    }
    
    @Override
    @Transactional
    public void updateShopInfo(Map<String, Object> params) {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        if (params.containsKey("name")) {
            merchant.setName(params.get("name").toString());
        }
        if (params.containsKey("logo")) {
            merchant.setLogo(params.get("logo").toString());
        }
        if (params.containsKey("cover")) {
            merchant.setCover(params.get("cover").toString());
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
            Integer deliveryFee = Integer.valueOf(params.get("deliveryFee").toString());
            
            // 获取平台配置的最低配送费
            LambdaQueryWrapper<PlatformConfig> wrapper = new LambdaQueryWrapper<>();
            wrapper.last("LIMIT 1");
            PlatformConfig config = platformConfigMapper.selectOne(wrapper);
            
            if (config != null) {
                BigDecimal minDeliveryFee = config.getMinDeliveryFee();
                BigDecimal newDeliveryFee = new BigDecimal(deliveryFee);
                
                // 验证配送费不能低于平台设置的最低价格
                if (newDeliveryFee.compareTo(minDeliveryFee) < 0) {
                    throw new BusinessException("配送费不能低于平台设置的最低价格：" + minDeliveryFee + "元");
                }
            }
            
            merchant.setDeliveryFee(deliveryFee);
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
        
        merchantMapper.updateById(merchant);
    }
    
    @Override
    public Map<String, Object> getStatisticsOverview(String dateType, String startDate, String endDate) {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        // 构建时间范围查询条件
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId);
        
        if (startDate != null && endDate != null) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime end = LocalDate.parse(endDate).atTime(23, 59, 59);
            wrapper.between(Order::getCreateTime, start, end);
        } else if ("today".equals(dateType)) {
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            wrapper.ge(Order::getCreateTime, todayStart);
        } else if ("week".equals(dateType)) {
            LocalDateTime weekStart = LocalDate.now().minusDays(7).atStartOfDay();
            wrapper.ge(Order::getCreateTime, weekStart);
        } else if ("month".equals(dateType)) {
            LocalDateTime monthStart = LocalDate.now().minusDays(30).atStartOfDay();
            wrapper.ge(Order::getCreateTime, monthStart);
        }
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 订单数量
        stats.put("orderCount", orders.size());
        
        // 总营收（已完成订单）
        BigDecimal totalRevenue = orders.stream()
                .filter(o -> o.getStatus() == 5)
                .map(Order::getGoodsAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);
        
        // 商品销量
        int goodsSales = orders.stream()
                .filter(o -> o.getStatus() == 5)
                .mapToInt(order -> {
                    LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
                    itemWrapper.eq(OrderItem::getOrderId, order.getId());
                    List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
                    return items.stream().mapToInt(OrderItem::getQuantity).sum();
                })
                .sum();
        stats.put("goodsSales", goodsSales);
        
        // 客户数量（去重）
        long customerCount = orders.stream()
                .map(Order::getUserId)
                .distinct()
                .count();
        stats.put("customerCount", customerCount);
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getRevenueTrend(String dateType, String startDate, String endDate) {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        List<Map<String, Object>> list = new ArrayList<>();
        
        // 确定查询天数
        int days = 7;
        if ("month".equals(dateType)) {
            days = 30;
        } else if (startDate != null && endDate != null) {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            days = (int) (end.toEpochDay() - start.toEpochDay()) + 1;
        }
        
        // 查询指定时间范围内的订单
        LocalDateTime queryStart = LocalDate.now().minusDays(days - 1).atStartOfDay();
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId);
        wrapper.ge(Order::getCreateTime, queryStart);
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 按日期分组统计
        Map<String, List<Order>> ordersByDate = orders.stream()
                .collect(Collectors.groupingBy(order -> 
                    order.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd"))
                ));
        
        // 生成每一天的数据
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            
            Map<String, Object> map = new HashMap<>();
            map.put("date", dateStr);
            
            List<Order> dayOrders = ordersByDate.getOrDefault(dateStr, new ArrayList<>());
            
            // 营收（已完成订单）
            BigDecimal revenue = dayOrders.stream()
                    .filter(o -> o.getStatus() == 5)
                    .map(Order::getGoodsAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            map.put("revenue", revenue);
            
            // 订单数
            map.put("orderCount", dayOrders.size());
            
            list.add(map);
        }
        
        return list;
    }
    
    @Override
    public List<Map<String, Object>> getHotGoods(String dateType, String startDate, String endDate) {
        // 从上下文获取当前商家ID
        Long merchantId = BaseContext.getCurrentId();
        if (merchantId == null) {
            throw new BusinessException("未获取到商家信息");
        }
        
        // 构建时间范围查询条件
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getMerchantId, merchantId);
        wrapper.eq(Order::getStatus, 5); // 已完成
        
        if (startDate != null && endDate != null) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime end = LocalDate.parse(endDate).atTime(23, 59, 59);
            wrapper.between(Order::getCreateTime, start, end);
        } else if ("today".equals(dateType)) {
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            wrapper.ge(Order::getCreateTime, todayStart);
        } else if ("week".equals(dateType)) {
            LocalDateTime weekStart = LocalDate.now().minusDays(7).atStartOfDay();
            wrapper.ge(Order::getCreateTime, weekStart);
        } else if ("month".equals(dateType)) {
            LocalDateTime monthStart = LocalDate.now().minusDays(30).atStartOfDay();
            wrapper.ge(Order::getCreateTime, monthStart);
        }
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 统计每个商品的销量
        Map<Long, Integer> goodsSalesMap = new HashMap<>();
        Map<Long, String> goodsNameMap = new HashMap<>();
        
        for (Order order : orders) {
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemWrapper);
            
            for (OrderItem item : items) {
                goodsSalesMap.put(item.getGoodsId(), 
                    goodsSalesMap.getOrDefault(item.getGoodsId(), 0) + item.getQuantity());
                goodsNameMap.put(item.getGoodsId(), item.getGoodsName());
            }
        }
        
        // 排序并取TOP10
        List<Map<String, Object>> list = goodsSalesMap.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(10)
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("goodsName", goodsNameMap.get(entry.getKey()));
                    map.put("sales", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
        
        return list;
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
}

