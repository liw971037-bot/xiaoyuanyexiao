package cn.cdutetc.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 管理员登录VO
 */
@Data
@ApiModel("管理员登录VO")
public class AdminLoginVO {
    
    @ApiModelProperty("Token")
    private String token;
    
    @ApiModelProperty("管理员信息")
    private AdminInfo adminInfo;
    
    @Data
    public static class AdminInfo {
        @ApiModelProperty("管理员ID")
        private Long id;
        
        @ApiModelProperty("用户名")
        private String name;
    }
}

