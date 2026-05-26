package com.example.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.dto.CommentFeedItem;
import com.example.framework.entity.Comment;

import java.util.List;

public interface CommentService extends IService<Comment> {

    Long addComment(Comment comment, Long actorId, String actorName);

    List<Comment> getTopicComments(Long topicId);

    List<Comment> getDocumentComments(Long documentId);

    List<CommentFeedItem> listRecentDocumentComments(int limit);

    /**
     * 删除评论：本人、该讨论主题发起人或系统管理员；删除成功时扣减主题回复数
     */
    boolean deleteComment(Long commentId, Long operatorId, boolean admin);
}
