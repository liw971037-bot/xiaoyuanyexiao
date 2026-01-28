package cn.cdutetc.dto;

import lombok.Data;

/**
 * 地址保存 DTO
 */
@Data
public class AddressSaveDTO {
    /**
     * 地址ID（编辑时传）
     */
    private Long id;
    
    /**
     * 收货人姓名
     */
    private String name;
    
    /**
     * 收货人电话
     */
    private String phone;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 是否默认：0-否 1-是
     */
    private Integer isDefault;
}

