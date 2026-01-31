package cn.cdutetc.service;

import cn.cdutetc.vo.GoodsVO;
import java.util.List;

/**
 * 商品服务接口
 */
public interface GoodsService {
    
    /**
     * 获取商品列表
     * @param merchantId 商家ID
     * @param categoryId 分类ID（可选）
     * @return 商品列表
     */
    List<GoodsVO> getGoodsList(Long merchantId, Long categoryId);
    
    /**
     * 获取商品详情
     * @param goodsId 商品ID
     * @return 商品详情
     */
    GoodsVO getGoodsDetail(Long goodsId);
    
    /**
     * 搜索商品
     * @param keyword 搜索关键词
     * @return 商品列表
     */
    List<GoodsVO> searchGoods(String keyword);
}

