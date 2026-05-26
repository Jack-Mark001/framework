package com.example.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.framework.entity.Comment;
import com.example.framework.entity.DiscussionTopic;
import com.example.framework.entity.Document;
import com.example.framework.enums.DocumentStatus;
import com.example.framework.exception.BusinessException;
import com.example.framework.mapper.CommentMapper;
import com.example.framework.mapper.DiscussionTopicMapper;
import com.example.framework.service.DiscussionTopicService;
import com.example.framework.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DiscussionTopicServiceImpl extends ServiceImpl<DiscussionTopicMapper, DiscussionTopic> implements DiscussionTopicService {

    private static final int TITLE_MAX = 200;
    private static final int CONTENT_MAX = 10000;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTopic(DiscussionTopic topic, Long creatorId, String creatorName) {
        if (creatorId == null) {
            throw new BusinessException(401, "请先登录");
        }
        String title = topic.getTitle() != null ? topic.getTitle().trim() : "";
        if (title.isEmpty()) {
            throw new BusinessException(400, "讨论标题不能为空");
        }
        if (title.length() > TITLE_MAX) {
            throw new BusinessException(400, "讨论标题长度不能超过 " + TITLE_MAX);
        }
        if (topic.getContent() != null && topic.getContent().length() > CONTENT_MAX) {
            throw new BusinessException(400, "正文过长");
        }
        if (topic.getTopicKind() != null
                && !DiscussionTopic.TOPIC_KIND_OPEN.equals(topic.getTopicKind())) {
            throw new BusinessException(400, "非法的主题类型");
        }
        topic.setTopicKind(DiscussionTopic.TOPIC_KIND_OPEN);
        topic.setTitle(title);
        if (topic.getDocumentId() != null) {
            Document d = documentService.getById(topic.getDocumentId());
            if (d == null) {
                throw new BusinessException(404, "文档不存在");
            }
            if (!DocumentStatus.APPROVED.getCode().equals(d.getStatus())) {
                throw new BusinessException(400, "仅可关联已通过审核的文档");
            }
            topic.setDocumentName(d.getTitle());
        } else {
            topic.setDocumentId(null);
            topic.setDocumentName(null);
        }
        topic.setCreatorId(creatorId);
        String name = creatorName != null && !creatorName.isBlank() ? creatorName.trim() : ("user" + creatorId);
        if (name.length() > 50) {
            name = name.substring(0, 50);
        }
        topic.setCreatorName(name);
        if (topic.getPinned() == null) {
            topic.setPinned(0);
        }
        if (topic.getLocked() == null) {
            topic.setLocked(0);
        }
        topic.setViewCount(0);
        topic.setReplyCount(0);
        save(topic);
        return topic.getId();
    }

    @Override
    public Page<DiscussionTopic> pageTopics(Integer current, Integer size, Long documentId, String keyword) {
        Page<DiscussionTopic> page = new Page<>(current, size);
        QueryWrapper<DiscussionTopic> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(w -> w.eq("topic_kind", DiscussionTopic.TOPIC_KIND_OPEN).or().isNull("topic_kind"));
        if (documentId != null) {
            queryWrapper.eq("document_id", documentId);
        }
        if (keyword != null && !keyword.isBlank()) {
            queryWrapper.like("title", keyword.trim());
        }
        queryWrapper.orderByDesc("pinned").orderByDesc("update_time");
        return page(page, queryWrapper);
    }

    @Override
    public Long getOrCreateDocumentAnchorTopic(Long documentId) {
        Document d = documentService.getById(documentId);
        if (d == null) {
            throw new BusinessException(404, "文档不存在");
        }
        if (!DocumentStatus.APPROVED.getCode().equals(d.getStatus())) {
            throw new BusinessException(400, "仅已通过审核的文档可以发表评论");
        }
        QueryWrapper<DiscussionTopic> q = new QueryWrapper<>();
        q.eq("document_id", documentId)
                .eq("topic_kind", DiscussionTopic.TOPIC_KIND_DOCUMENT_ANCHOR)
                .last("LIMIT 1");
        DiscussionTopic existing = getOne(q);
        if (existing != null) {
            return existing.getId();
        }
        DiscussionTopic t = new DiscussionTopic();
        t.setDocumentId(documentId);
        t.setDocumentName(d.getTitle());
        t.setTopicKind(DiscussionTopic.TOPIC_KIND_DOCUMENT_ANCHOR);
        t.setTitle("《" + d.getTitle() + "》评论区");
        t.setContent(null);
        t.setCreatorId(d.getAuthorId());
        t.setCreatorName(d.getAuthorName());
        t.setPinned(0);
        t.setLocked(0);
        t.setViewCount(0);
        t.setReplyCount(0);
        save(t);
        return t.getId();
    }

    @Override
    public void incrementViewCount(Long topicId) {
        UpdateWrapper<DiscussionTopic> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", topicId);
        updateWrapper.setSql("view_count = view_count + 1");
        update(updateWrapper);
    }

    @Override
    public void incrementReplyCount(Long topicId) {
        UpdateWrapper<DiscussionTopic> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", topicId);
        updateWrapper.setSql("reply_count = reply_count + 1");
        update(updateWrapper);
    }

    @Override
    public void decrementReplyCount(Long topicId) {
        UpdateWrapper<DiscussionTopic> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", topicId);
        updateWrapper.setSql("reply_count = GREATEST(reply_count - 1, 0)");
        update(updateWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOpenTopic(Long topicId, Long operatorId, boolean admin) {
        if (operatorId == null) {
            throw new BusinessException(401, "请先登录");
        }
        DiscussionTopic t = getById(topicId);
        if (t == null) {
            throw new BusinessException(404, "讨论主题不存在");
        }
        if (DiscussionTopic.TOPIC_KIND_DOCUMENT_ANCHOR.equals(t.getTopicKind())) {
            throw new BusinessException(400, "系统文档评论区主题不可删除");
        }
        if (!admin && !sameUser(operatorId, t.getCreatorId())) {
            throw new BusinessException(403, "仅讨论发起人或管理员可删除该主题");
        }
        removeById(topicId);
        UpdateWrapper<Comment> cw = new UpdateWrapper<>();
        cw.eq("topic_id", topicId);
        cw.set("deleted", 1);
        commentMapper.update(null, cw);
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
