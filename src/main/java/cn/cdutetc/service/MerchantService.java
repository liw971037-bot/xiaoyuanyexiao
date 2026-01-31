package cn.cdutetc.service;

import cn.cdutetc.vo.GoodsCategoryVO;
import cn.cdutetc.vo.MerchantVO;
import java.util.List;

/**
 * 商家服务接口
 */
public interface MerchantService {
    
    /**
     * 获取商家列表
     * @param categoryId 分类ID（可选）
     * @return 商家列表
     */
    List<MerchantVO> getMerchantList(Long categoryId);
    
    /**
     * 获取商家详情
     * @param merchantId 商家ID
     * @return 商家详情
     */
    MerchantVO getMerchantDetail(Long merchantId);
    
    /**
     * 获取商品分类列表
     * @param merchantId 商家ID
     * @return 分类列表
     */
    List<GoodsCategoryVO> getCategoryList(Long merchantId);
    
    /**
     * 搜索商家
     * @param keyword 搜索关键词
     * @return 商家列表
     */
    List<MerchantVO> searchMerchants(String keyword);
}

