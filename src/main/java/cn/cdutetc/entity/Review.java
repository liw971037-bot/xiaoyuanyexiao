package cn.cdutetc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商品评价表
 */
@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    private Long merchantId;
    private Integer rating;         // 评分：1-5星
    private String content;         // 评价内容
    private String images;          // 评价图片，多张用逗号分隔
    private String replyContent;    // 商家回复内容
    private LocalDateTime replyTime; // 商家回复时间
    private Integer status;         // 状态：0-隐藏 1-显示

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;
}

