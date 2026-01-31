package cn.cdutetc.service.impl;

import cn.cdutetc.entity.PlatformConfig;
import cn.cdutetc.mapper.PlatformConfigMapper;
import cn.cdutetc.service.PlatformConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 平台配置服务实现
 */
@Service
public class PlatformConfigServiceImpl implements PlatformConfigService {
    
    @Autowired
    private PlatformConfigMapper platformConfigMapper;
    
    @Override
    public PlatformConfig getPlatformConfig() {
        LambdaQueryWrapper<PlatformConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.last("LIMIT 1");
        PlatformConfig config = platformConfigMapper.selectOne(wrapper);
        
        // 如果没有配置，创建默认配置
        if (config == null) {
            config = new PlatformConfig();
            config.setMinDeliveryFee(new BigDecimal("2.00"));
            config.setCommissionRate(new BigDecimal("5.00"));
            platformConfigMapper.insert(config);
        }
        
        return config;
    }
    
    @Override
    public void updatePlatformConfig(PlatformConfig config) {
        PlatformConfig existingConfig = getPlatformConfig();
        config.setId(existingConfig.getId());
        platformConfigMapper.updateById(config);
    }
    
    @Override
    public BigDecimal getMinDeliveryFee() {
        return getPlatformConfig().getMinDeliveryFee();
    }
    
    @Override
    public BigDecimal getCommissionRate() {
        return getPlatformConfig().getCommissionRate();
    }
}

