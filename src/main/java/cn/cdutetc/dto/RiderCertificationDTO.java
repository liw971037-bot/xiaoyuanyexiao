package cn.cdutetc.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 骑手认证DTO
 */
@Data
@ApiModel("骑手认证DTO")
public class RiderCertificationDTO {
    
    @ApiModelProperty(value = "真实姓名", required = true)
    @NotBlank(message = "真实姓名不能为空")
    private String name;
    
    @ApiModelProperty(value = "手机号", required = true)
    @NotBlank(message = "手机号不能为空")
    private String phone;
    
    @ApiModelProperty(value = "身份证号", required = true)
    @NotBlank(message = "身份证号不能为空")
    private String idCard;
    
    @ApiModelProperty(value = "身份证正面照片URL", required = true)
    @NotBlank(message = "身份证正面照片不能为空")
    private String idCardFront;
    
    @ApiModelProperty(value = "身份证反面照片URL", required = true)
    @NotBlank(message = "身份证反面照片不能为空")
    private String idCardBack;
}

