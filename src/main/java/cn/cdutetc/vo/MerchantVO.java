package cn.cdutetc.vo;

import lombok.Data;

/**
 * 商家信息 VO
 */
@Data
public class MerchantVO {
    /**
     * 商家ID
     */
    private Long id;
    
    /**
     * 商家名称
     */
    private String name;
    
    /**
     * 商家地址
     */
    private String address;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 店铺头像（兼容旧字段）
     */
    private String avatar;
    
    /**
     * 商家Logo
     */
    private String logo;
    
    /**
     * 商家封面图
     */
    private String cover;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 起送价
     */
    private Integer minPrice;
    
    /**
     * 配送费
     */
    private Integer deliveryFee;
    
    /**
     * 店铺公告
     */
    private String notice;
    
    /**
     * 店铺描述
     */
    private String description;
    
    /**
     * 状态：0-待审核 1-正常 2-禁用
     */
    private Integer status;
}

