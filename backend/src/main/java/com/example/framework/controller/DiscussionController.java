package com.example.framework.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.framework.common.Result;
import com.example.framework.dto.CommentFeedItem;
import com.example.framework.entity.DiscussionTopic;
import com.example.framework.entity.Comment;
import com.example.framework.security.JwtUserPrincipal;
import com.example.framework.security.SecurityUtils;
import com.example.framework.service.DiscussionTopicService;
import com.example.framework.service.CommentService;
import com.example.framework.util.PermissionValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 讨论区：主题、评论、文档评论动态
 */
@Tag(name = "讨论区")
@RestController
@RequestMapping("/api/discussion")
public class DiscussionController {

    @Autowired
    private DiscussionTopicService discussionTopicService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private PermissionValidator permissionValidator;

    @Operation(summary = "发起自由讨论主题")
    @PostMapping("/topic")
    public Result<Long> createTopic(@RequestBody DiscussionTopic topic) {
        Long uid = SecurityUtils.requireUserId();
        String uname = SecurityUtils.currentUser().map(JwtUserPrincipal::getUsername).orElse("");
        Long topicId = discussionTopicService.createTopic(topic, uid, uname);
        return Result.success(topicId);
    }

    @Operation(summary = "分页查询自由讨论主题")
    @GetMapping("/topic/page")
    public Result<Page<DiscussionTopic>> pageTopics(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long documentId,
            @RequestParam(required = false) String keyword) {
        SecurityUtils.requireUserId();
        Page<DiscussionTopic> page = discussionTopicService.pageTopics(current, size, documentId, keyword);
        return Result.success(page);
    }

    @Operation(summary = "讨论主题详情（系统锚点主题不可作为讨论详情打开）")
    @GetMapping("/topic/{id}")
    public Result<DiscussionTopic> getTopic(
            @PathVariable Long id,
            @RequestParam(defaultValue = "true") boolean recordView) {
        SecurityUtils.requireUserId();
        DiscussionTopic topic = discussionTopicService.getById(id);
        if (topic == null) {
            return Result.error(404, "讨论主题不存在");
        }
        if (DiscussionTopic.TOPIC_KIND_DOCUMENT_ANCHOR.equals(topic.getTopicKind())) {
            return Result.error(403, "系统文档评论区入口不可在此打开，请从文档页进入评论区");
        }
        if (recordView) {
            discussionTopicService.incrementViewCount(id);
        }
        return Result.success(discussionTopicService.getById(id));
    }

    @Operation(summary = "删除自由讨论主题")
    @DeleteMapping("/topic/{id}")
    public Result<Boolean> deleteTopic(@PathVariable Long id) {
        Long uid = SecurityUtils.requireUserId();
        discussionTopicService.deleteOpenTopic(id, uid, SecurityUtils.isAdmin());
        return Result.success(true);
    }

    @Operation(summary = "发表评论")
    @PostMapping("/comment")
    public Result<Long> addComment(@RequestBody Comment comment) {
        Long uid = SecurityUtils.requireUserId();
        String uname = SecurityUtils.currentUser().map(JwtUserPrincipal::getUsername).orElse("");
        Long commentId = commentService.addComment(comment, uid, uname);
        return Result.success(commentId);
    }

    @Operation(summary = "主题下评论列表")
    @GetMapping("/comment/list/{topicId}")
    public Result<List<Comment>> getComments(@PathVariable Long topicId) {
        Long uid = SecurityUtils.requireUserId();
        DiscussionTopic topic = discussionTopicService.getById(topicId);
        if (topic == null) {
            return Result.error(404, "讨论主题不存在");
        }
        if (DiscussionTopic.TOPIC_KIND_DOCUMENT_ANCHOR.equals(topic.getTopicKind())) {
            if (topic.getDocumentId() == null) {
                return Result.error(400, "主题数据异常");
            }
            permissionValidator.validateDocumentPermission(topic.getDocumentId(), uid, "read");
        }
        List<Comment> comments = commentService.getTopicComments(topicId);
        return Result.success(comments);
    }

    @Operation(summary = "最新文档评论动态")
    @GetMapping("/feed/document-comments")
    public Result<List<CommentFeedItem>> recentDocumentComments(
            @RequestParam(defaultValue = "20") Integer limit) {
        SecurityUtils.requireUserId();
        return Result.success(commentService.listRecentDocumentComments(limit));
    }

    @Operation(summary = "某文档下全部评论")
    @GetMapping("/comment/document/{documentId}")
    public Result<List<Comment>> getDocumentComments(@PathVariable Long documentId) {
        Long uid = SecurityUtils.requireUserId();
        permissionValidator.validateDocumentPermission(documentId, uid, "read");
        List<Comment> comments = commentService.getDocumentComments(documentId);
        return Result.success(comments);
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/comment/{id}")
    public Result<Boolean> deleteComment(@PathVariable Long id) {
        Long uid = SecurityUtils.requireUserId();
        commentService.deleteComment(id, uid, SecurityUtils.isAdmin());
        return Result.success(true);
    }
}
