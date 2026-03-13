package com.mcserver.controller;

import com.mcserver.aop.OpLog;
import com.mcserver.dto.AnnouncementRequest;
import com.mcserver.dto.R;
import com.mcserver.exception.BizException;
import com.mcserver.service.AnnouncementService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) Integer status) {
        return R.ok(announcementService.list(page, size, status));
    }

    @GetMapping("/{id}")
    public R<?> getById(@PathVariable Long id) {
        return R.ok(announcementService.getById(id));
    }

    @PostMapping
    @OpLog(module = "公告管理", action = "创建", detail = "创建公告")
    public R<?> create(@Valid @RequestBody AnnouncementRequest req, HttpServletRequest request) {
        checkAdmin(request);
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(announcementService.create(req, userId));
    }

    @PutMapping("/{id}")
    @OpLog(module = "公告管理", action = "更新", detail = "更新公告")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody AnnouncementRequest req, HttpServletRequest request) {
        checkAdmin(request);
        return R.ok(announcementService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @OpLog(module = "公告管理", action = "删除", detail = "删除公告")
    public R<?> delete(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        announcementService.delete(id);
        return R.ok();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) throw new BizException(403, "无权限");
    }
}
