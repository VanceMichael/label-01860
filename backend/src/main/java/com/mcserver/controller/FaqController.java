package com.mcserver.controller;

import com.mcserver.aop.OpLog;
import com.mcserver.dto.FaqRequest;
import com.mcserver.dto.R;
import com.mcserver.exception.BizException;
import com.mcserver.service.FaqService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/faqs")
@RequiredArgsConstructor
public class FaqController {

    private final FaqService faqService;

    @GetMapping
    public R<?> list(@RequestParam(required = false) String keyword,
                     @RequestParam(required = false) String category) {
        return R.ok(faqService.list(keyword, category));
    }

    @GetMapping("/all")
    public R<?> listAll(HttpServletRequest request) {
        checkAdmin(request);
        return R.ok(faqService.listAll());
    }

    @PostMapping
    @OpLog(module = "FAQ管理", action = "创建", detail = "创建FAQ")
    public R<?> create(@Valid @RequestBody FaqRequest req, HttpServletRequest request) {
        checkAdmin(request);
        return R.ok(faqService.create(req));
    }

    @PutMapping("/{id}")
    @OpLog(module = "FAQ管理", action = "更新", detail = "更新FAQ")
    public R<?> update(@PathVariable Long id, @Valid @RequestBody FaqRequest req, HttpServletRequest request) {
        checkAdmin(request);
        return R.ok(faqService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @OpLog(module = "FAQ管理", action = "删除", detail = "删除FAQ")
    public R<?> delete(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        faqService.delete(id);
        return R.ok();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) throw new BizException(403, "无权限");
    }
}
