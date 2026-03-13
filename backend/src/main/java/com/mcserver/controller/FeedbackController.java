package com.mcserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.mcserver.dto.FeedbackReplyRequest;
import com.mcserver.dto.FeedbackRequest;
import com.mcserver.dto.R;
import com.mcserver.entity.Feedback;
import com.mcserver.entity.User;
import com.mcserver.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackService feedbackService;

    // 用户端接口
    @PostMapping("/feedback")
    public R<Feedback> createFeedback(@Valid @RequestBody FeedbackRequest request, HttpServletRequest httpRequest) {
        User user = (User) httpRequest.getAttribute("currentUser");
        if (user == null) {
            return R.error(401, "请先登录");
        }
        Feedback feedback = feedbackService.create(user.getId(), request.getContent());
        return R.success(feedback);
    }

    @GetMapping("/feedback/my")
    public R<IPage<Feedback>> getMyFeedbacks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpRequest) {
        User user = (User) httpRequest.getAttribute("currentUser");
        if (user == null) {
            return R.error(401, "请先登录");
        }
        IPage<Feedback> feedbacks = feedbackService.getUserFeedbacks(user.getId(), page, size);
        return R.success(feedbacks);
    }

    // 管理端接口
    @GetMapping("/admin/feedback")
    public R<IPage<Feedback>> getAllFeedbacks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest httpRequest) {
        User admin = (User) httpRequest.getAttribute("currentUser");
        if (admin == null || admin.getRole() != 1) {
            return R.error(403, "没有权限");
        }
        IPage<Feedback> feedbacks = feedbackService.getAllFeedbacks(page, size, status);
        return R.success(feedbacks);
    }

    @GetMapping("/admin/feedback/{id}")
    public R<Feedback> getFeedbackDetail(@PathVariable Long id, HttpServletRequest httpRequest) {
        User admin = (User) httpRequest.getAttribute("currentUser");
        if (admin == null || admin.getRole() != 1) {
            return R.error(403, "没有权限");
        }
        Feedback feedback = feedbackService.getById(id);
        if (feedback == null) {
            return R.error(404, "留言不存在");
        }
        return R.success(feedback);
    }

    @PutMapping("/admin/feedback/{id}/reply")
    public R<Void> replyFeedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackReplyRequest request,
            HttpServletRequest httpRequest) {
        User admin = (User) httpRequest.getAttribute("currentUser");
        if (admin == null || admin.getRole() != 1) {
            return R.error(403, "没有权限");
        }
        boolean success = feedbackService.reply(id, request.getReply(), admin.getId());
        if (!success) {
            return R.error(404, "留言不存在");
        }
        return R.success(null);
    }

    @PutMapping("/admin/feedback/{id}/status")
    public R<Void> updateFeedbackStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            HttpServletRequest httpRequest) {
        User admin = (User) httpRequest.getAttribute("currentUser");
        if (admin == null || admin.getRole() != 1) {
            return R.error(403, "没有权限");
        }
        boolean success = feedbackService.updateStatus(id, status);
        if (!success) {
            return R.error(404, "留言不存在");
        }
        return R.success(null);
    }

    @DeleteMapping("/admin/feedback/{id}")
    public R<Void> deleteFeedback(@PathVariable Long id, HttpServletRequest httpRequest) {
        User admin = (User) httpRequest.getAttribute("currentUser");
        if (admin == null || admin.getRole() != 1) {
            return R.error(403, "没有权限");
        }
        boolean success = feedbackService.delete(id);
        if (!success) {
            return R.error(404, "留言不存在");
        }
        return R.success(null);
    }
}
