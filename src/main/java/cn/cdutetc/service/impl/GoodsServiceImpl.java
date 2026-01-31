package cn.cdutetc.service.impl;

import cn.cdutetc.entity.Goods;
import cn.cdutetc.entity.Merchant;
import cn.cdutetc.mapper.GoodsMapper;
import cn.cdutetc.mapper.MerchantMapper;
import cn.cdutetc.service.GoodsService;
import cn.cdutetc.vo.GoodsVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现
 */
@Service
public class GoodsServiceImpl implements GoodsService {
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired
    private MerchantMapper merchantMapper;
    
    @Override
    public List<GoodsVO> getGoodsList(Long merchantId, Long categoryId) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getMerchantId, merchantId);
        wrapper.eq(Goods::getStatus, 1); // 只查询上架的商品
        
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        
        wrapper.orderByDesc(Goods::getSales); // 按销量排序
        
        List<Goods> goodsList = goodsMapper.selectList(wrapper);
        
        return goodsList.stream().map(goods -> {
            GoodsVO vo = new GoodsVO();
            BeanUtils.copyProperties(goods, vo);
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public GoodsVO getGoodsDetail(Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return null;
        }
        
        GoodsVO vo = new GoodsVO();
        BeanUtils.copyProperties(goods, vo);
        return vo;
    }
    
    @Override
    public List<GoodsVO> searchGoods(String keyword) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1); // 只查询上架的商品
        wrapper.like(Goods::getName, keyword);
        wrapper.orderByDesc(Goods::getSales); // 按销量排序
        
        List<Goods> goodsList = goodsMapper.selectList(wrapper);
        
        return goodsList.stream().map(goods -> {
            GoodsVO vo = new GoodsVO();
            BeanUtils.copyProperties(goods, vo);
            
            // 查询商家名称
            Merchant merchant = merchantMapper.selectById(goods.getMerchantId());
            if (merchant != null) {
                vo.setMerchantName(merchant.getName());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
}

