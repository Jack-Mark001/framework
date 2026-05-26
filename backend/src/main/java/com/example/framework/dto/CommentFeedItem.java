package com.example.framework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 讨论区「最新文档评论」动态条目（附文档信息）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentFeedItem {

    private Long commentId;
    private String content;
    private LocalDateTime createTime;
    private Long userId;
    private String userName;
    /** 被评论的文档 */
    private Long documentId;
    private String documentTitle;
    private Long topicId;
}
