package cn.cdutetc.service;

import cn.cdutetc.dto.MerchantLoginDTO;
import cn.cdutetc.vo.MerchantLoginVO;

import java.util.List;
import java.util.Map;

/**
 * 商家管理服务接口
 */
public interface MerchantManageService {
    
    /**
     * 商家登录
     */
    MerchantLoginVO login(MerchantLoginDTO dto);
    
    /**
     * 获取首页统计数据
     */
    Map<String, Object> getStats();
    
    /**
     * 获取待处理订单
     */
    List<Map<String, Object>> getPendingOrders();
    
    /**
     * 接单
     */
    void acceptOrder(Long orderId);
    
    /**
     * 拒单
     */
    void rejectOrder(Long orderId, String reason);
    
    /**
     * 标记出餐
     */
    void markOrderReady(Long orderId);
    
    /**
     * 获取分类列表
     */
    List<Map<String, Object>> getCategoryList();
    
    /**
     * 添加分类
     */
    void addCategory(Map<String, Object> params);
    
    /**
     * 更新分类
     */
    void updateCategory(Map<String, Object> params);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
    
    /**
     * 更新分类状态
     */
    void updateCategoryStatus(Map<String, Object> params);
    
    /**
     * 获取商品列表
     */
    Map<String, Object> getGoodsList(String name, Long categoryId, Integer status, Integer page, Integer size);
    
    /**
     * 添加商品
     */
    void addGoods(Map<String, Object> params);
    
    /**
     * 更新商品
     */
    void updateGoods(Map<String, Object> params);
    
    /**
     * 删除商品
     */
    void deleteGoods(Long id);
    
    /**
     * 更新商品状态
     */
    void updateGoodsStatus(Map<String, Object> params);
    
    /**
     * 获取订单列表
     */
    Map<String, Object> getOrderList(Integer status, String orderNo, String userName, String startDate, String endDate, Integer page, Integer size);
    
    /**
     * 获取订单详情
     */
    Map<String, Object> getOrderDetail(Long orderId);
    
    /**
     * 获取店铺信息
     */
    Map<String, Object> getShopInfo();
    
    /**
     * 更新店铺信息
     */
    void updateShopInfo(Map<String, Object> params);
    
    /**
     * 获取统计概览
     */
    Map<String, Object> getStatisticsOverview(String dateType, String startDate, String endDate);
    
    /**
     * 获取营收趋势
     */
    List<Map<String, Object>> getRevenueTrend(String dateType, String startDate, String endDate);
    
    /**
     * 获取热销商品
     */
    List<Map<String, Object>> getHotGoods(String dateType, String startDate, String endDate);
}

