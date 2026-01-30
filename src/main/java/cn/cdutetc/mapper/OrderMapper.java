package cn.cdutetc.mapper;

import cn.cdutetc.entity.Order;
import cn.cdutetc.vo.OrderDetailVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单Mapper
 * 优化说明：添加JOIN查询方法获取关联信息
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 查询订单详情（包含关联信息）
     */
    @Select("SELECT o.*, " +
            "u.nickname as userName, u.phone as userPhone, " +
            "m.name as merchantName, m.logo as merchantLogo, m.address as merchantAddress, m.phone as merchantPhone, " +
            "r.nickname as riderName, r.phone as riderPhone, " +
            "a.name as receiverName, a.phone as receiverPhone, a.address as receiverAddress " +
            "FROM `order` o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN merchant m ON o.merchant_id = m.id " +
            "LEFT JOIN user r ON o.rider_id = r.id AND r.role = 2 " +
            "LEFT JOIN address a ON o.address_id = a.id " +
            "WHERE o.id = #{orderId} AND o.deleted = 0")
    OrderDetailVO getOrderDetailWithRelations(@Param("orderId") Long orderId);
    
    /**
     * 查询用户订单列表（包含关联信息）
     */
    @Select("SELECT o.*, " +
            "u.nickname as userName, " +
            "m.name as merchantName, m.logo as merchantLogo, " +
            "r.nickname as riderName " +
            "FROM `order` o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN merchant m ON o.merchant_id = m.id " +
            "LEFT JOIN user r ON o.rider_id = r.id AND r.role = 2 " +
            "WHERE o.user_id = #{userId} AND o.deleted = 0 " +
            "ORDER BY o.create_time DESC")
    List<OrderDetailVO> getUserOrderList(@Param("userId") Long userId);
    
    /**
     * 查询商家订单列表（包含关联信息）
     */
    @Select("SELECT o.*, " +
            "u.nickname as userName, u.phone as userPhone, " +
            "r.nickname as riderName, " +
            "a.name as receiverName, a.phone as receiverPhone, a.address as receiverAddress " +
            "FROM `order` o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN user r ON o.rider_id = r.id AND r.role = 2 " +
            "LEFT JOIN address a ON o.address_id = a.id " +
            "WHERE o.merchant_id = #{merchantId} AND o.deleted = 0 " +
            "ORDER BY o.create_time DESC")
    List<OrderDetailVO> getMerchantOrderList(@Param("merchantId") Long merchantId);
    
    /**
     * 查询骑手订单列表（包含关联信息）
     */
    @Select("SELECT o.*, " +
            "u.nickname as userName, " +
            "m.name as merchantName, m.address as merchantAddress, m.phone as merchantPhone, " +
            "a.name as receiverName, a.phone as receiverPhone, a.address as receiverAddress " +
            "FROM `order` o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN merchant m ON o.merchant_id = m.id " +
            "LEFT JOIN address a ON o.address_id = a.id " +
            "WHERE o.rider_id = #{riderId} AND o.deleted = 0 " +
            "ORDER BY o.create_time DESC")
    List<OrderDetailVO> getRiderOrderList(@Param("riderId") Long riderId);
    
    /**
     * 查询待配送订单列表（骑手抢单用）
     */
    @Select("SELECT o.*, " +
            "u.nickname as userName, " +
            "m.name as merchantName, m.address as merchantAddress, m.phone as merchantPhone, " +
            "a.name as receiverName, a.phone as receiverPhone, a.address as receiverAddress " +
            "FROM `order` o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "LEFT JOIN merchant m ON o.merchant_id = m.id " +
            "LEFT JOIN address a ON o.address_id = a.id " +
            "WHERE o.status = 3 AND o.rider_id IS NULL AND o.deleted = 0 " +
            "ORDER BY o.create_time DESC")
    List<OrderDetailVO> getAvailableOrderList();
}
