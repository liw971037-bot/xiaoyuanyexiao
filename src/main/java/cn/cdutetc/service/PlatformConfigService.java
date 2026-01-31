package cn.cdutetc.service;

import cn.cdutetc.entity.PlatformConfig;

/**
 * 平台配置服务接口
 */
public interface PlatformConfigService {
    
    /**
     * 获取平台配置
     */
    PlatformConfig getPlatformConfig();
    
    /**
     * 更新平台配置
     */
    void updatePlatformConfig(PlatformConfig config);
    
    /**
     * 获取配送费最低价格
     */
    java.math.BigDecimal getMinDeliveryFee();
    
    /**
     * 获取平台抽成比例
     */
    java.math.BigDecimal getCommissionRate();
}

