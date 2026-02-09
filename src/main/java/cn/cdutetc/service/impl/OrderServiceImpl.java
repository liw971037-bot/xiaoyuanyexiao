package cn.cdutetc.service.impl;

import cn.cdutetc.common.exception.BusinessException;
import cn.cdutetc.common.util.OrderNoUtil;
import cn.cdutetc.dto.OrderCreateDTO;
import cn.cdutetc.entity.*;
import cn.cdutetc.mapper.*;
import cn.cdutetc.service.OrderService;
import cn.cdutetc.vo.OrderDetailVO;
import cn.cdutetc.vo.OrderListVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private MerchantMapper merchantMapper;
    
    @Autowired
    private AddressMapper addressMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CartMapper cartMapper;
    
    @Autowired
    private PlatformConfigMapper platformConfigMapper;
    
    @Autowired
    private WalletMapper walletMapper;
    
    @Autowired
    private WalletFlowMapper walletFlowMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, OrderCreateDTO orderDTO) {
        // 查询地址信息
        Address address = addressMapper.selectById(orderDTO.getAddressId());
        if (address == null) {
            throw new BusinessException("收货地址不存在");
        }
        
        // 查询商家信息
        Merchant merchant = merchantMapper.selectById(orderDTO.getMerchantId());
        if (merchant == null) {
            throw new BusinessException("商家不存在");
        }
        
        // 查询用户信息
        User user = userMapper.selectById(userId);
        
        // 计算商品总额
        BigDecimal goodsAmount = BigDecimal.ZERO;
        for (OrderCreateDTO.OrderItemDTO item : orderDTO.getItems()) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在");
            }
            if (goods.getStock() < item.getQuantity()) {
                throw new BusinessException("商品库存不足：" + goods.getName());
            }
            
            BigDecimal itemAmount = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            goodsAmount = goodsAmount.add(itemAmount);
        }
        
        // 验证是否达到起送价
        if (merchant.getMinPrice() != null && merchant.getMinPrice() > 0) {
            BigDecimal minPrice = new BigDecimal(merchant.getMinPrice());
            if (goodsAmount.compareTo(minPrice) < 0) {
                throw new BusinessException("订单金额未达到起送价，起送价为：¥" + minPrice);
            }
        }
        
        // 计算订单总额
        BigDecimal totalAmount = goodsAmount.add(orderDTO.getDeliveryFee());
        
        // 计算平台抽成
        BigDecimal commissionAmount = BigDecimal.ZERO;
        LambdaQueryWrapper<PlatformConfig> configWrapper = new LambdaQueryWrapper<>();
        configWrapper.last("LIMIT 1");
        PlatformConfig config = platformConfigMapper.selectOne(configWrapper);
        if (config != null && config.getCommissionRate() != null) {
            // 抽成金额 = 商品总额 * 抽成比例 / 100
            commissionAmount = goodsAmount.multiply(config.getCommissionRate())
                    .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        }
        
        // 创建订单（优化说明：移除冗余快照字段，改用JOIN查询）
        Order order = new Order();
        order.setOrderNo(OrderNoUtil.generateOrderNo());
        order.setUserId(userId);
        order.setMerchantId(orderDTO.getMerchantId());
        order.setAddressId(orderDTO.getAddressId());
        order.setGoodsAmount(goodsAmount);
        order.setDeliveryFee(orderDTO.getDeliveryFee());
        order.setTotalAmount(totalAmount);
        order.setCommissionAmount(commissionAmount);  // 设置抽成金额
        order.setStatus(1); // 待接单
        order.setRemark(orderDTO.getRemark());
        
        orderMapper.insert(order);
        
        // 创建订单明细
        for (OrderCreateDTO.OrderItemDTO item : orderDTO.getItems()) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setGoodsId(item.getGoodsId());
            orderItem.setGoodsName(goods.getName());
            orderItem.setGoodsImage(goods.getImage());
            orderItem.setPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setTotalPrice(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
            
            orderItemMapper.insert(orderItem);
            
            // 扣减库存
            goods.setStock(goods.getStock() - item.getQuantity());
            goods.setSales(goods.getSales() + item.getQuantity());
            goodsMapper.updateById(goods);
            
            // 从购物车中删除该商品
            LambdaQueryWrapper<Cart> cartWrapper = new LambdaQueryWrapper<>();
            cartWrapper.eq(Cart::getUserId, userId);
            cartWrapper.eq(Cart::getGoodsId, item.getGoodsId());
            cartMapper.delete(cartWrapper);
        }
        
        return order.getId();
    }
    
    @Override
    public List<OrderListVO> getOrderList(Long userId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        
        wrapper.orderByDesc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(order -> {
            OrderListVO vo = new OrderListVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setStatus(order.getStatus());
            vo.setStatusText(getStatusText(order.getStatus()));
            vo.setCreateTime(order.getCreateTime());
            
            // 优化说明：从商家表查询最新信息，而不是使用订单快照
            Merchant merchant = merchantMapper.selectById(order.getMerchantId());
            if (merchant != null) {
                vo.setMerchantName(merchant.getName());
                vo.setMerchantLogo(merchant.getLogo());
            }
            
            // 查询商品数量
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            Integer goodsCount = orderItemMapper.selectCount(itemWrapper).intValue();
            vo.setGoodsCount(goodsCount);
            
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
        
        // 查询用户信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
        }
        
        // 查询商家信息
        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            vo.setMerchantName(merchant.getName());
            vo.setMerchantLogo(merchant.getLogo());
            vo.setMerchantAddress(merchant.getAddress());
            vo.setMerchantPhone(merchant.getPhone());
        }
        
        // 查询配送地址信息
        Address address = addressMapper.selectById(order.getAddressId());
        if (address != null) {
            vo.setReceiverName(address.getName());
            vo.setReceiverPhone(address.getPhone());
            vo.setReceiverAddress(address.getAddress());
        }
        
        // 查询骑手信息（如果有）
        if (order.getRiderId() != null) {
            User rider = userMapper.selectById(order.getRiderId());
            if (rider != null) {
                vo.setRiderName(rider.getRealName());
                vo.setRiderPhone(rider.getPhone());
            }
        }
        
        // 查询订单明细
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        
        List<OrderDetailVO.OrderItemVO> itemVOList = orderItems.stream().map(item -> {
            OrderDetailVO.OrderItemVO itemVO = new OrderDetailVO.OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            itemVO.setSubtotal(item.getTotalPrice());
            return itemVO;
        }).collect(Collectors.toList());
        
        vo.setItems(itemVOList);
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不允许取消");
        }
        
        // 更新订单状态
        order.setStatus(6); // 已取消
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
    public OrderStatsVO getOrderStats(Long userId) {
        OrderStatsVO stats = new OrderStatsVO();
        
        // 待接单
        LambdaQueryWrapper<Order> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(Order::getUserId, userId);
        wrapper1.eq(Order::getStatus, 1);
        stats.setWaitAccept(orderMapper.selectCount(wrapper1).intValue());
        
        // 待出餐
        LambdaQueryWrapper<Order> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.eq(Order::getUserId, userId);
        wrapper2.eq(Order::getStatus, 2);
        stats.setPreparing(orderMapper.selectCount(wrapper2).intValue());
        
        // 配送中
        LambdaQueryWrapper<Order> wrapper3 = new LambdaQueryWrapper<>();
        wrapper3.eq(Order::getUserId, userId);
        wrapper3.in(Order::getStatus, 3, 4);
        stats.setDelivering(orderMapper.selectCount(wrapper3).intValue());
        
        return stats;
    }
    
    // ========== 骑手订单接口实现 ==========
    
    @Override
    public List<OrderDetailVO> getGrabOrderList() {
        // 查询状态为"待配送"的订单（status=3，且riderId为空）
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 3);
        wrapper.isNull(Order::getRiderId);
        wrapper.orderByDesc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(this::convertToDetailVO).collect(Collectors.toList());
    }
    
    @Override
    public List<OrderDetailVO> getRiderDeliveryOrderList(Long riderId) {
        // 查询骑手配送中的订单（status=4，且riderId匹配）
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getRiderId, riderId);
        wrapper.eq(Order::getStatus, 4);
        wrapper.orderByDesc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(this::convertToDetailVO).collect(Collectors.toList());
    }
    
    @Override
    public List<OrderDetailVO> getRiderCompletedOrderList(Long riderId) {
        // 查询骑手已完成的订单（status=5，且riderId匹配）
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getRiderId, riderId);
        wrapper.eq(Order::getStatus, 5);
        wrapper.orderByDesc(Order::getCompleteTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        return orders.stream().map(this::convertToDetailVO).collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grabOrder(Long riderId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (order.getStatus() != 3) {
            throw new BusinessException("订单状态不允许抢单");
        }
        
        if (order.getRiderId() != null) {
            throw new BusinessException("订单已被其他骑手接单");
        }
        
        // 更新订单状态为配送中，并设置骑手ID
        order.setRiderId(riderId);
        order.setStatus(4); // 配送中
        orderMapper.updateById(order);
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
        
        // 这里可以添加取餐时间字段，暂时不做修改
        // order.setPickupTime(LocalDateTime.now());
        orderMapper.updateById(order);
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
        
        if (order.getRiderId() == null) {
            throw new BusinessException("订单未分配骑手");
        }
        
        // 更新订单状态为已完成
        order.setStatus(5); // 已完成
        order.setCompleteTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        // 骑手收益结算逻辑
        Long riderId = order.getRiderId();
        BigDecimal deliveryFee = order.getDeliveryFee() != null ? order.getDeliveryFee() : BigDecimal.ZERO;
        
        // 查询或创建骑手钱包
        Wallet wallet = walletMapper.selectByUserId(riderId);
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setUserId(riderId);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setTotalIncome(BigDecimal.ZERO);
            walletMapper.insert(wallet);
        }
        
        // 更新钱包余额和累计收入
        wallet.setBalance(wallet.getBalance().add(deliveryFee));
        wallet.setTotalIncome(wallet.getTotalIncome().add(deliveryFee));
        walletMapper.updateById(wallet);
        
        // 创建钱包流水记录
        WalletFlow flow = new WalletFlow();
        flow.setUserId(riderId);
        flow.setOrderId(order.getId());
        flow.setType(1); // 1-收入
        flow.setAmount(deliveryFee);
        flow.setStatus(1); // 1-已结算
        flow.setRemark("订单" + order.getOrderNo() + "配送收入");
        walletFlowMapper.insert(flow);
        
        log.info("订单完成，骑手收益结算成功: orderId={}, riderId={}, deliveryFee={}", orderId, riderId, deliveryFee);
    }
    
    /**
     * 转换为OrderDetailVO
     */
    private OrderDetailVO convertToDetailVO(Order order) {
        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(getStatusText(order.getStatus()));
        
        // 查询用户信息
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
        }
        
        // 查询商家信息
        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            vo.setMerchantName(merchant.getName());
            vo.setMerchantLogo(merchant.getLogo());
            vo.setMerchantAddress(merchant.getAddress());
            vo.setMerchantPhone(merchant.getPhone());
        }
        
        // 查询配送地址信息
        Address address = addressMapper.selectById(order.getAddressId());
        if (address != null) {
            vo.setReceiverName(address.getName());
            vo.setReceiverPhone(address.getPhone());
            vo.setReceiverAddress(address.getAddress());
        }
        
        // 查询骑手信息（如果有）
        if (order.getRiderId() != null) {
            User rider = userMapper.selectById(order.getRiderId());
            if (rider != null) {
                vo.setRiderName(rider.getRealName());
                vo.setRiderPhone(rider.getPhone());
            }
        }
        
        // 查询订单明细
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        
        List<OrderDetailVO.OrderItemVO> itemVOList = orderItems.stream().map(item -> {
            OrderDetailVO.OrderItemVO itemVO = new OrderDetailVO.OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            itemVO.setSubtotal(item.getTotalPrice());
            return itemVO;
        }).collect(Collectors.toList());
        
        vo.setItems(itemVOList);
        
        return vo;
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
}

