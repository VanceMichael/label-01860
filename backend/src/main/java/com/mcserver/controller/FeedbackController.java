package com.mcserver.controller;

import com.mcserver.aop.OpLog;
import com.mcserver.dto.FeedbackReplyRequest;
import com.mcserver.dto.FeedbackRequest;
import com.mcserver.dto.R;
import com.mcserver.exception.BizException;
import com.mcserver.service.FeedbackService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    // ==================== 用户端接口 ====================

    @PostMapping
    public R<?> create(@Valid @RequestBody FeedbackRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) throw new BizException(401, "请先登录");
        return R.ok(feedbackService.create(userId, req));
    }

    @GetMapping("/public")
    public R<?> getPublicFeedbacks(@RequestParam(defaultValue = "10") int limit) {
        return R.ok(feedbackService.getPublicFeedbacks(limit));
    }

    @GetMapping("/my")
    public R<?> getMyFeedbacks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) throw new BizException(401, "请先登录");
        return R.ok(feedbackService.getUserFeedbacks(userId, page, size));
    }

    // ==================== 管理端接口 ====================

    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        checkAdmin(request);
        return R.ok(feedbackService.list(page, size, status, keyword));
    }

    @PutMapping("/{id}/reply")
    @OpLog(module = "留言管理", action = "回复", detail = "回复玩家留言")
    public R<?> reply(@PathVariable Long id, @Valid @RequestBody FeedbackReplyRequest req, HttpServletRequest request) {
        checkAdmin(request);
        Long adminId = (Long) request.getAttribute("userId");
        return R.ok(feedbackService.reply(id, adminId, req));
    }

    @PutMapping("/{id}/status")
    @OpLog(module = "留言管理", action = "更新状态", detail = "更新留言状态")
    public R<?> updateStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        checkAdmin(request);
        return R.ok(feedbackService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @OpLog(module = "留言管理", action = "删除", detail = "删除玩家留言")
    public R<?> delete(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        feedbackService.delete(id);
        return R.ok();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) throw new BizException(403, "无权限");
    }
}
