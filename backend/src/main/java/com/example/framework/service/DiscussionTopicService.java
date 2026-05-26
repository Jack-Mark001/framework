package com.example.framework.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.framework.entity.DiscussionTopic;

public interface DiscussionTopicService extends IService<DiscussionTopic> {

    /**
     * 创建自由讨论主题（发起人由服务端从登录态写入，不信任客户端）
     */
    Long createTopic(DiscussionTopic topic, Long creatorId, String creatorName);

    /**
     * 分页查询自由讨论主题；keyword 按标题模糊匹配
     */
    Page<DiscussionTopic> pageTopics(Integer current, Integer size, Long documentId, String keyword);

    Long getOrCreateDocumentAnchorTopic(Long documentId);

    void incrementViewCount(Long topicId);

    void incrementReplyCount(Long topicId);

    void decrementReplyCount(Long topicId);

    /**
     * 删除自由讨论主题（仅发起人或系统管理员；系统锚点主题不可删）
     */
    void deleteOpenTopic(Long topicId, Long operatorId, boolean admin);
}
