package cn.cdutetc.service;

import cn.cdutetc.dto.RiderCertificationDTO;
import cn.cdutetc.dto.UserLoginDTO;
import cn.cdutetc.dto.WithdrawApplyDTO;
import cn.cdutetc.vo.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 骑手服务接口
 */
public interface RiderService {
    
    /**
     * 骑手登录
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    UserLoginVO login(UserLoginDTO loginDTO);
    
    /**
     * 获取骑手信息
     * @param riderId 骑手ID
     * @return 骑手信息
     */
    UserInfoVO getRiderInfo(Long riderId);
    
    /**
     * 更新骑手头像
     * @param riderId 骑手ID
     * @param avatar 头像URL
     */
    void updateAvatar(Long riderId, String avatar);
    
    /**
     * 骑手认证（上传身份证）
     * @param riderId 骑手ID
     * @param certificationDTO 认证信息
     */
    void certification(Long riderId, RiderCertificationDTO certificationDTO);
    
    /**
     * 获取待抢订单列表
     * @return 订单列表
     */
    List<RiderGrabOrderVO> getGrabOrderList();
    
    /**
     * 抢单
     * @param riderId 骑手ID
     * @param orderId 订单ID
     */
    void grabOrder(Long riderId, Long orderId);
    
    /**
     * 获取待配送订单列表
     * @param riderId 骑手ID
     * @return 订单列表
     */
    List<OrderListVO> getDeliveryOrderList(Long riderId);
    
    /**
     * 获取已完成订单列表
     * @param riderId 骑手ID
     * @return 订单列表
     */
    List<OrderListVO> getCompletedOrderList(Long riderId);
    
    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @return 订单详情
     */
    OrderDetailVO getOrderDetail(Long orderId);
    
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
     * 获取钱包信息
     * @param riderId 骑手ID
     * @return 钱包信息
     */
    RiderWalletVO getWallet(Long riderId);
    
    /**
     * 获取钱包流水
     * @param riderId 骑手ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 流水列表
     */
    List<WalletFlowVO> getWalletFlow(Long riderId, LocalDate startDate, LocalDate endDate);
    
    /**
     * 申请提现
     * @param riderId 骑手ID
     * @param withdrawDTO 提现信息
     */
    void applyWithdraw(Long riderId, WithdrawApplyDTO withdrawDTO);
    
    /**
     * 获取今日数据统计
     * @param riderId 骑手ID
     * @return 今日数据统计
     */
    RiderTodayStatsVO getTodayStats(Long riderId);
    
    /**
     * 获取提现记录
     * @param riderId 骑手ID
     * @return 提现记录列表
     */
    List<WithdrawRecordVO> getWithdrawList(Long riderId);
}

