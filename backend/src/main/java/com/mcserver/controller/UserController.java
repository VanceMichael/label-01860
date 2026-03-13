package com.mcserver.controller;

import com.mcserver.aop.OpLog;
import com.mcserver.dto.ChangePasswordRequest;
import com.mcserver.dto.R;
import com.mcserver.dto.UpdateProfileRequest;
import com.mcserver.exception.BizException;
import com.mcserver.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) String keyword,
                     HttpServletRequest request) {
        checkAdmin(request);
        return R.ok(userService.listUsers(page, size, keyword));
    }

    @PutMapping("/{id}/status")
    @OpLog(module = "用户管理", action = "更新状态", detail = "启用/禁用用户")
    public R<?> updateStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        checkAdmin(request);
        userService.updateStatus(id, status);
        return R.ok();
    }

    @PutMapping("/profile")
    @OpLog(module = "用户管理", action = "更新资料", detail = "更新个人资料")
    public R<?> updateProfile(@Valid @RequestBody UpdateProfileRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) throw new BizException(401, "未登录或Token已过期");
        return R.ok(userService.updateProfile(userId, req));
    }

    @PutMapping("/password")
    @OpLog(module = "用户管理", action = "修改密码", detail = "修改密码")
    public R<?> changePassword(@Valid @RequestBody ChangePasswordRequest req, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) throw new BizException(401, "未登录或Token已过期");
        userService.changePassword(userId, req);
        return R.ok();
    }

    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) throw new BizException(403, "无权限");
    }
}
