package cn.cdutetc.vo;

import lombok.Data;

/**
 * 商品分类 VO
 */
@Data
public class GoodsCategoryVO {
    /**
     * 分类ID
     */
    private Long id;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 排序
     */
    private Integer sort;
    
    /**
     * 图标（可选）
     */
    private String icon;
}

