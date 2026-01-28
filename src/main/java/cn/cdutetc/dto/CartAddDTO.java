package cn.cdutetc.dto;

import lombok.Data;

/**
 * 添加购物车 DTO
 */
@Data
public class CartAddDTO {
    /**
     * 商品ID
     */
    private Long goodsId;
    
    /**
     * 数量
     */
    private Integer quantity;
}

