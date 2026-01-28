package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商家表
 */
@Data
@TableName("merchant")
public class Merchant {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String account;
    private String password;
    private String name;
    private String address;
    private String phone;
    private String logo;
    private String cover;
    private String businessHours;
    private Integer minPrice;
    private Integer deliveryFee;
    private String notice;
    private String description;
    private Integer status;    // 0-待审核 1-正常 2-禁用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}
