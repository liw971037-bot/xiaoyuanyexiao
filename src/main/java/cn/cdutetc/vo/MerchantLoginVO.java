package cn.cdutetc.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 商家登录VO
 */
@Data
@ApiModel("商家登录VO")
public class MerchantLoginVO {
    
    @ApiModelProperty("Token")
    private String token;
    
    @ApiModelProperty("商家信息")
    private MerchantInfo merchantInfo;
    
    @Data
    public static class MerchantInfo {
        @ApiModelProperty("商家ID")
        private Long id;
        
        @ApiModelProperty("商家名称")
        private String name;
        
        @ApiModelProperty("联系电话")
        private String phone;
        
        @ApiModelProperty("Logo")
        private String logo;
    }
}

