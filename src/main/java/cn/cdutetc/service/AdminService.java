package cn.cdutetc.service;

import cn.cdutetc.dto.AdminLoginDTO;
import cn.cdutetc.vo.AdminLoginVO;

import java.util.List;
import java.util.Map;

/**
 * 管理员服务接口
 */
public interface AdminService {
    
    /**
     * 管理员登录
     */
    AdminLoginVO login(AdminLoginDTO dto);
    
    /**
     * 获取统计概览
     */
    Map<String, Object> getStatisticsOverview();
    
    /**
     * 获取热门商家
     */
    List<Map<String, Object>> getTopMerchants();
    
    /**
     * 获取订单趋势
     */
    List<Map<String, Object>> getOrderTrend();
    
    /**
     * 获取营收趋势
     */
    List<Map<String, Object>> getRevenueTrend();
    
    /**
     * 获取用户增长
     */
    List<Map<String, Object>> getUserGrowth();
    
    /**
     * 获取订单状态分布
     */
    List<Map<String, Object>> getOrderStatus();
    
    /**
     * 获取用户列表
     */
    Map<String, Object> getUserList(String name, String phone, Integer status, Integer page, Integer size);
    
    /**
     * 获取用户详情
     */
    Map<String, Object> getUserDetail(Long userId);
    
    /**
     * 更新用户状态
     */
    void updateUserStatus(Map<String, Object> params);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 获取商家列表
     */
    Map<String, Object> getMerchantList(String name, String phone, Integer status, Integer page, Integer size);
    
    /**
     * 获取商家详情
     */
    Map<String, Object> getMerchantDetail(Long merchantId);
    
    /**
     * 禁用商家
     */
    void disableMerchant(Long id);
    
    /**
     * 启用商家
     */
    void enableMerchant(Long id);
    
    /**
     * 添加商家
     */
    void addMerchant(Map<String, Object> params);
    
    /**
     * 更新商家
     */
    void updateMerchant(Map<String, Object> params);
    
    /**
     * 删除商家
     */
    void deleteMerchant(Long id);
    
    /**
     * 获取骑手列表
     */
    Map<String, Object> getRiderList(String name, String phone, Integer status, Integer page, Integer size);
    
    /**
     * 获取骑手详情
     */
    Map<String, Object> getRiderDetail(Long riderId);
    
    /**
     * 获取骑手提现记录
     */
    List<Map<String, Object>> getRiderWithdrawList(Long riderId);
    
    /**
     * 更新骑手状态
     */
    void updateRiderStatus(Map<String, Object> params);
    
    /**
     * 审核骑手认证（通过）
     */
    void approveRiderCertification(Long riderId);
    
    /**
     * 审核骑手认证（拒绝）
     */
    void rejectRiderCertification(Long riderId, String remark);
    
    /**
     * 添加骑手
     */
    void addRider(Map<String, Object> params);
    
    /**
     * 更新骑手
     */
    void updateRider(Map<String, Object> params);
    
    /**
     * 删除骑手
     */
    void deleteRider(Long id);
    
    /**
     * 获取提现申请列表
     */
    Map<String, Object> getWithdrawList(Integer status, String riderName, String phone, Integer page, Integer size);
    
    /**
     * 获取待审核提现数量
     */
    Map<String, Object> getPendingWithdrawCount();
    
    /**
     * 通过提现申请
     */
    void approveWithdraw(Long id);
    
    /**
     * 拒绝提现申请
     */
    void rejectWithdraw(Long id, String remark);
    
    /**
     * 获取订单列表
     */
    Map<String, Object> getOrderList(Integer status, String orderNo, String userName, String merchantName, String startDate, String endDate, Integer page, Integer size);
    
    /**
     * 获取订单详情
     */
    Map<String, Object> getOrderDetail(Long orderId);
    
    /**
     * 删除订单
     */
    void deleteOrder(Long id);
    
    /**
     * 获取基础设置（已废弃，system_config表已删除）
     * @deprecated 配置项已迁移到其他位置
     */
    @Deprecated
    Map<String, Object> getBasicSettings();
    
    /**
     * 保存基础设置（已废弃，system_config表已删除）
     * @deprecated 配置项已迁移到其他位置
     */
    @Deprecated
    void saveBasicSettings(Map<String, Object> params);
    
    /**
     * 获取公告列表
     */
    List<Map<String, Object>> getNoticeList();
    
    /**
     * 添加公告
     */
    void addNotice(Map<String, Object> params);
    
    /**
     * 更新公告
     */
    void updateNotice(Map<String, Object> params);
    
    /**
     * 删除公告
     */
    void deleteNotice(Long id);
    
    /**
     * 更新公告状态
     */
    void updateNoticeStatus(Map<String, Object> params);
    
    /**
     * 获取轮播图列表
     */
    List<Map<String, Object>> getBannerList();
    
    /**
     * 添加轮播图
     */
    void addBanner(Map<String, Object> params);
    
    /**
     * 更新轮播图
     */
    void updateBanner(Map<String, Object> params);
    
    /**
     * 删除轮播图
     */
    void deleteBanner(Long id);
    
    /**
     * 更新轮播图状态
     */
    void updateBannerStatus(Map<String, Object> params);
    
    /**
     * 获取平台配置
     */
    Map<String, Object> getPlatformConfig();
    
    /**
     * 更新平台配置
     */
    void updatePlatformConfig(Map<String, Object> params);
}

