package com.mcserver.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcserver.dto.AnnouncementRequest;
import com.mcserver.entity.Announcement;
import com.mcserver.exception.BizException;
import com.mcserver.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public Page<Announcement> list(int page, int size, Integer status) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Announcement::getStatus, status);
        wrapper.orderByDesc(Announcement::getCreatedAt);
        return announcementMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Announcement getById(Long id) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) throw new BizException("公告不存在");
        return a;
    }

    public Announcement create(AnnouncementRequest req, Long authorId) {
        Announcement a = new Announcement();
        a.setTitle(req.getTitle());
        a.setContent(req.getContent());
        a.setStatus(req.getStatus());
        a.setAuthorId(authorId);
        announcementMapper.insert(a);
        log.info("创建公告: id={}, title={}", a.getId(), a.getTitle());
        return a;
    }

    public Announcement update(Long id, AnnouncementRequest req) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) throw new BizException("公告不存在");
        a.setTitle(req.getTitle());
        a.setContent(req.getContent());
        a.setStatus(req.getStatus());
        announcementMapper.updateById(a);
        log.info("更新公告: id={}", id);
        return a;
    }

    public void delete(Long id) {
        if (announcementMapper.selectById(id) == null) throw new BizException("公告不存在");
        announcementMapper.deleteById(id);
        log.info("删除公告: id={}", id);
    }
}
