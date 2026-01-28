package cn.cdutetc.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 购物车 VO
 */
@Data
public class CartVO {
    /**
     * 购物车ID
     */
    private Long id;
    
    /**
     * 商品ID
     */
    private Long goodsId;
    
    /**
     * 商品名称
     */
    private String goodsName;
    
    /**
     * 商品图片
     */
    private String goodsImage;
    
    /**
     * 商品价格
     */
    private BigDecimal goodsPrice;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 商家名称
     */
    private String merchantName;
}

