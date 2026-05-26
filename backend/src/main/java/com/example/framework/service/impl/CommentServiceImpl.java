package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.dto.CommentFeedItem;
import com.example.framework.entity.Comment;
import com.example.framework.entity.DiscussionTopic;
import com.example.framework.entity.Document;
import com.example.framework.enums.DocumentStatus;
import com.example.framework.exception.BusinessException;
import com.example.framework.mapper.CommentMapper;
import com.example.framework.service.CommentService;
import com.example.framework.service.DiscussionTopicService;
import com.example.framework.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private static final int CONTENT_MAX = 5000;

    @Autowired
    private DiscussionTopicService discussionTopicService;

    @Autowired
    private DocumentService documentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addComment(Comment comment, Long actorId, String actorName) {
        if (actorId == null) {
            throw new BusinessException(401, "请先登录");
        }
        String text = comment.getContent() != null ? comment.getContent().trim() : "";
        if (text.isEmpty()) {
            throw new BusinessException(400, "评论内容不能为空");
        }
        if (text.length() > CONTENT_MAX) {
            throw new BusinessException(400, "评论内容过长");
        }
        comment.setContent(text);

        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        if (comment.getTopicId() == null && comment.getDocumentId() != null) {
            Long tid = discussionTopicService.getOrCreateDocumentAnchorTopic(comment.getDocumentId());
            comment.setTopicId(tid);
        }
        if (comment.getTopicId() == null) {
            throw new BusinessException(400, "缺少主题或文档信息");
        }
        DiscussionTopic topic = discussionTopicService.getById(comment.getTopicId());
        if (topic == null) {
            throw new BusinessException(404, "讨论主题不存在");
        }
        if (topic.getLocked() != null && topic.getLocked() == 1) {
            throw new BusinessException(400, "该主题已锁定，无法回复");
        }
        if (DiscussionTopic.TOPIC_KIND_DOCUMENT_ANCHOR.equals(topic.getTopicKind())) {
            if (topic.getDocumentId() == null) {
                throw new BusinessException(400, "主题数据异常");
            }
            if (comment.getDocumentId() != null
                    && !comment.getDocumentId().equals(topic.getDocumentId())) {
                throw new BusinessException(400, "文档与评论区不匹配");
            }
            comment.setDocumentId(topic.getDocumentId());
        } else if (comment.getDocumentId() == null && topic.getDocumentId() != null) {
            comment.setDocumentId(topic.getDocumentId());
        }
        if (comment.getDocumentId() != null) {
            Document d = documentService.getById(comment.getDocumentId());
            if (d == null) {
                throw new BusinessException(404, "文档不存在");
            }
            if (!DocumentStatus.APPROVED.getCode().equals(d.getStatus())) {
                throw new BusinessException(400, "仅已通过审核的文档可以发表评论");
            }
        }

        comment.setUserId(actorId);
        String uname = actorName != null && !actorName.isBlank() ? actorName.trim() : ("user" + actorId);
        if (uname.length() > 50) {
            uname = uname.substring(0, 50);
        }
        comment.setUserName(uname);
        if (comment.getLikeCount() == null) {
            comment.setLikeCount(0);
        }
        save(comment);
        discussionTopicService.incrementReplyCount(comment.getTopicId());
        return comment.getId();
    }

    @Override
    public List<Comment> getTopicComments(Long topicId) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("topic_id", topicId);
        queryWrapper.orderByAsc("create_time");
        return list(queryWrapper);
    }

    @Override
    public List<Comment> getDocumentComments(Long documentId) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("document_id", documentId);
        queryWrapper.orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    public List<CommentFeedItem> listRecentDocumentComments(int limit) {
        int lim = Math.min(Math.max(limit, 1), 100);
        QueryWrapper<Comment> qw = new QueryWrapper<>();
        qw.inSql("topic_id",
                "SELECT id FROM discussion_topic WHERE topic_kind = '"
                        + DiscussionTopic.TOPIC_KIND_DOCUMENT_ANCHOR + "'");
        qw.orderByDesc("create_time");
        qw.last("LIMIT " + lim);
        List<Comment> comments = list(qw);
        List<CommentFeedItem> items = new ArrayList<>();
        for (Comment c : comments) {
            DiscussionTopic t = discussionTopicService.getById(c.getTopicId());
            Long docId = c.getDocumentId() != null ? c.getDocumentId() : (t != null ? t.getDocumentId() : null);
            String docTitle = t != null ? t.getDocumentName() : null;
            if ((docTitle == null || docTitle.isEmpty()) && docId != null) {
                Document d = documentService.getById(docId);
                docTitle = d != null ? d.getTitle() : null;
            }
            items.add(new CommentFeedItem(
                    c.getId(),
                    c.getContent(),
                    c.getCreateTime(),
                    c.getUserId(),
                    c.getUserName(),
                    docId,
                    docTitle,
                    c.getTopicId()
            ));
        }
        return items;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Long commentId, Long operatorId, boolean admin) {
        if (operatorId == null) {
            throw new BusinessException(401, "请先登录");
        }
        Comment c = getById(commentId);
        if (c == null) {
            throw new BusinessException(404, "评论不存在");
        }
        DiscussionTopic topic = discussionTopicService.getById(c.getTopicId());
        boolean canDelete = admin
                || sameUser(operatorId, c.getUserId())
                || (topic != null
                && DiscussionTopic.TOPIC_KIND_OPEN.equals(topic.getTopicKind())
                && sameUser(operatorId, topic.getCreatorId()));
        if (!canDelete) {
            throw new BusinessException(403, "无权删除该评论");
        }
        boolean removed = removeById(commentId);
        if (removed) {
            discussionTopicService.decrementReplyCount(c.getTopicId());
        }
        return removed;
    }

    private static boolean sameUser(Long a, Object b) {
        if (a == null || b == null) {
            return false;
        }
        if (b instanceof Number n) {
            return a.longValue() == n.longValue();
        }
        return false;
    }
}
