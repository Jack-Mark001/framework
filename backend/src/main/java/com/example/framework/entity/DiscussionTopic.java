package com.example.framework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 讨论主题实体类（与 discussion_topic 表一致）
 */
@Data
@TableName("discussion_topic")
public class DiscussionTopic implements Serializable {

    public static final String TOPIC_KIND_OPEN = "OPEN";
    /** 每篇已通过文档对应一条系统主题，仅供文档下评论区使用 */
    public static final String TOPIC_KIND_DOCUMENT_ANCHOR = "DOCUMENT_ANCHOR";

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private Long documentId;

    @TableField("document_name")
    private String documentName;

    /**
     * OPEN：自由讨论（可选关联文档）；DOCUMENT_ANCHOR：文档评论区锚点
     */
    @TableField("topic_kind")
    private String topicKind;

    private String content;

    @TableField("author_id")
    private Long creatorId;

    @TableField("author_name")
    private String creatorName;

    private Integer viewCount;

    private Integer replyCount;

    private Integer pinned;

    private Integer locked;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
