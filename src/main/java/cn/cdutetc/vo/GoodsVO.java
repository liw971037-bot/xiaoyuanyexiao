package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 商品信息 VO
 */
@Data
public class GoodsVO {
    /**
     * 商品ID
     */
    private Long id;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 商家名称
     */
    private String merchantName;
    
    /**
     * 商品名称
     */
    private String name;
    
    /**
     * 价格
     */
    private BigDecimal price;
    
    /**
     * 商品图片
     */
    private String image;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 库存
     */
    private Integer stock;
    
    /**
     * 销量
     */
    private Integer sales;
    
    /**
     * 状态：0-下架 1-上架
     */
    private Integer status;
}

