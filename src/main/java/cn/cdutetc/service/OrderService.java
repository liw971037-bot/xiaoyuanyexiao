package cn.cdutetc.service;

import cn.cdutetc.dto.OrderCreateDTO;
import cn.cdutetc.vo.OrderDetailVO;
import cn.cdutetc.vo.OrderListVO;
import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 创建订单
     * @param userId 用户ID
     * @param orderDTO 订单信息
     * @return 订单ID
     */
    Long createOrder(Long userId, OrderCreateDTO orderDTO);
    
    /**
     * 获取订单列表
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 订单列表
     */
    List<OrderListVO> getOrderList(Long userId, Integer status);
    
    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @return 订单详情
     */
    OrderDetailVO getOrderDetail(Long orderId);
    
    /**
     * 取消订单
     * @param orderId 订单ID
     */
    void cancelOrder(Long orderId);
    
    /**
     * 获取订单统计
     * @param userId 用户ID
     * @return 订单统计
     */
    OrderStatsVO getOrderStats(Long userId);
    
    // ========== 骑手订单接口 ==========
    
    /**
     * 获取待抢订单列表（状态为待配送的订单）
     * @return 订单列表
     */
    List<OrderDetailVO> getGrabOrderList();
    
    /**
     * 获取骑手待配送订单列表（骑手已接单，配送中的订单）
     * @param riderId 骑手ID
     * @return 订单列表
     */
    List<OrderDetailVO> getRiderDeliveryOrderList(Long riderId);
    
    /**
     * 获取骑手已完成订单列表
     * @param riderId 骑手ID
     * @return 订单列表
     */
    List<OrderDetailVO> getRiderCompletedOrderList(Long riderId);
    
    /**
     * 骑手抢单
     * @param riderId 骑手ID
     * @param orderId 订单ID
     */
    void grabOrder(Long riderId, Long orderId);
    
    /**
     * 标记已取餐
     * @param orderId 订单ID
     */
    void markPickedUp(Long orderId);
    
    /**
     * 确认送达
     * @param orderId 订单ID
     */
    void markDelivered(Long orderId);
    
    /**
     * 订单统计 VO
     */
    class OrderStatsVO {
        private Integer waitAccept;  // 待接单
        private Integer preparing;   // 待出餐
        private Integer delivering;  // 配送中
        
        public Integer getWaitAccept() {
            return waitAccept;
        }
        
        public void setWaitAccept(Integer waitAccept) {
            this.waitAccept = waitAccept;
        }
        
        public Integer getPreparing() {
            return preparing;
        }
        
        public void setPreparing(Integer preparing) {
            this.preparing = preparing;
        }
        
        public Integer getDelivering() {
            return delivering;
        }
        
        public void setDelivering(Integer delivering) {
            this.delivering = delivering;
        }
    }
}

