package cn.cdutetc.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价VO
 */
@Data
public class ReviewVO {

    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String userName;
    private String userAvatar;
    private Long merchantId;
    private String merchantName;
    private Integer rating;
    private String content;
    private List<String> imageList;  // 图片列表
    private String replyContent;
    private LocalDateTime replyTime;
    private Integer status;
    private LocalDateTime createTime;
}

