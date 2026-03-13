package com.mcserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcserver.dto.FeedbackReplyRequest;
import com.mcserver.dto.FeedbackRequest;
import com.mcserver.entity.Feedback;
import com.mcserver.exception.BizException;
import com.mcserver.mapper.FeedbackMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackMapper feedbackMapper;

    public Feedback create(Long userId, FeedbackRequest req) {
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setContent(req.getContent());
        feedback.setContact(req.getContact());
        feedback.setStatus(0);
        feedbackMapper.insert(feedback);
        log.info("创建留言: id={}, userId={}", feedback.getId(), userId);
        return feedback;
    }

    public IPage<Feedback> list(int page, int size, Integer status, String keyword) {
        Page<Feedback> pageParam = new Page<>(page, size);
        return feedbackMapper.selectFeedbackPage(pageParam, status, keyword);
    }

    public List<Feedback> getPublicFeedbacks(int limit) {
        return feedbackMapper.selectPublicFeedbacks(limit);
    }

    public IPage<Feedback> getUserFeedbacks(Long userId, int page, int size) {
        Page<Feedback> pageParam = new Page<>(page, size);
        return feedbackMapper.selectUserFeedbacks(pageParam, userId);
    }

    public Feedback reply(Long id, Long adminId, FeedbackReplyRequest req) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) throw new BizException("留言不存在");
        
        feedback.setReply(req.getReply());
        feedback.setReplyAdminId(adminId);
        feedback.setReplyAt(LocalDateTime.now());
        if (req.getStatus() != null) {
            feedback.setStatus(req.getStatus());
        } else {
            feedback.setStatus(1);
        }
        feedbackMapper.updateById(feedback);
        log.info("回复留言: id={}, adminId={}", id, adminId);
        return feedback;
    }

    public Feedback updateStatus(Long id, Integer status) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) throw new BizException("留言不存在");
        feedback.setStatus(status);
        feedbackMapper.updateById(feedback);
        log.info("更新留言状态: id={}, status={}", id, status);
        return feedback;
    }

    public void delete(Long id) {
        if (feedbackMapper.selectById(id) == null) throw new BizException("留言不存在");
        feedbackMapper.deleteById(id);
        log.info("删除留言: id={}", id);
    }

    public Feedback getById(Long id) {
        return feedbackMapper.selectById(id);
    }
}
