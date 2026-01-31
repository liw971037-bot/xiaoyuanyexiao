package cn.cdutetc.service.impl;

import cn.cdutetc.entity.GoodsCategory;
import cn.cdutetc.entity.Merchant;
import cn.cdutetc.mapper.GoodsCategoryMapper;
import cn.cdutetc.mapper.MerchantMapper;
import cn.cdutetc.service.MerchantService;
import cn.cdutetc.vo.GoodsCategoryVO;
import cn.cdutetc.vo.MerchantVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商家服务实现
 */
@Service
public class MerchantServiceImpl implements MerchantService {
    
    @Autowired
    private MerchantMapper merchantMapper;
    
    @Autowired
    private GoodsCategoryMapper goodsCategoryMapper;
    
    @Override
    public List<MerchantVO> getMerchantList(Long categoryId) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getStatus, 1); // 只查询正常状态的商家
        wrapper.orderByDesc(Merchant::getCreateTime);
        
        List<Merchant> merchants = merchantMapper.selectList(wrapper);
        
        return merchants.stream().map(merchant -> {
            MerchantVO vo = new MerchantVO();
            BeanUtils.copyProperties(merchant, vo);
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public MerchantVO getMerchantDetail(Long merchantId) {
        Merchant merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            return null;
        }
        
        MerchantVO vo = new MerchantVO();
        BeanUtils.copyProperties(merchant, vo);
        return vo;
    }
    
    @Override
    public List<GoodsCategoryVO> getCategoryList(Long merchantId) {
        LambdaQueryWrapper<GoodsCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GoodsCategory::getMerchantId, merchantId);
        wrapper.orderByAsc(GoodsCategory::getSort);
        
        List<GoodsCategory> categories = goodsCategoryMapper.selectList(wrapper);
        
        return categories.stream().map(category -> {
            GoodsCategoryVO vo = new GoodsCategoryVO();
            BeanUtils.copyProperties(category, vo);
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<MerchantVO> searchMerchants(String keyword) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getStatus, 1); // 只查询正常状态的商家
        wrapper.and(w -> w.like(Merchant::getName, keyword)
                .or().like(Merchant::getAddress, keyword));
        wrapper.orderByDesc(Merchant::getCreateTime);
        
        List<Merchant> merchants = merchantMapper.selectList(wrapper);
        
        return merchants.stream().map(merchant -> {
            MerchantVO vo = new MerchantVO();
            BeanUtils.copyProperties(merchant, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}

