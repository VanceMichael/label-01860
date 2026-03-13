package com.mcserver.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcserver.entity.Feedback;
import com.mcserver.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final FeedbackMapper feedbackMapper;

    public Feedback create(Long userId, String content) {
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setContent(content);
        feedback.setStatus(0);
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setUpdatedAt(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return feedback;
    }

    public IPage<Feedback> getUserFeedbacks(Long userId, int page, int size) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getUserId, userId).orderByDesc(Feedback::getCreatedAt);
        return feedbackMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public IPage<Feedback> getAllFeedbacks(int page, int size, Integer status) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        wrapper.orderByDesc(Feedback::getCreatedAt);
        return feedbackMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Feedback getById(Long id) {
        return feedbackMapper.selectById(id);
    }

    public boolean reply(Long id, String reply, Long adminId) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return false;
        }
        feedback.setReply(reply);
        feedback.setReplyAdminId(adminId);
        feedback.setStatus(2);
        feedback.setUpdatedAt(LocalDateTime.now());
        return feedbackMapper.updateById(feedback) > 0;
    }

    public boolean updateStatus(Long id, Integer status) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return false;
        }
        feedback.setStatus(status);
        feedback.setUpdatedAt(LocalDateTime.now());
        return feedbackMapper.updateById(feedback) > 0;
    }

    public boolean delete(Long id) {
        return feedbackMapper.deleteById(id) > 0;
    }
}
