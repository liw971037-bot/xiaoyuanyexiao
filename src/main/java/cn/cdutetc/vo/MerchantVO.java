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
     * 店铺头像
     */
    private String avatar;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 状态：0-待审核 1-正常 2-禁用
     */
    private Integer status;
}

