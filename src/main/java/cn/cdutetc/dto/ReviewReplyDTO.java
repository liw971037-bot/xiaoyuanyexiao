package cn.cdutetc.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 商家回复评价DTO
 */
@Data
public class ReviewReplyDTO {

    @NotBlank(message = "回复内容不能为空")
    private String replyContent;
}

