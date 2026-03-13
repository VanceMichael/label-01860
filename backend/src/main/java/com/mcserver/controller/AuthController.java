package com.mcserver.controller;

import com.mcserver.aop.OpLog;
import com.mcserver.dto.LoginRequest;
import com.mcserver.dto.R;
import com.mcserver.dto.RegisterRequest;
import com.mcserver.dto.ResetPasswordRequest;
import com.mcserver.exception.BizException;
import com.mcserver.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/send-email-code")
    public R<?> sendEmailCode(@RequestParam @NotBlank @Email String email) {
        return R.ok(authService.sendEmailCode(email));
    }

    @PostMapping("/register")
    @OpLog(module = "认证", action = "注册", detail = "用户注册")
    public R<Map<String, Object>> register(@Valid @RequestBody RegisterRequest req) {
        return R.ok(authService.register(req));
    }

    @PostMapping("/login")
    @OpLog(module = "认证", action = "登录", detail = "用户登录")
    public R<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        return R.ok(authService.login(req));
    }

    @PostMapping("/forgot-password")
    public R<?> forgotPassword(@RequestParam @NotBlank @Email String email) {
        return R.ok(authService.sendResetCode(email));
    }

    @PostMapping("/reset-password")
    @OpLog(module = "认证", action = "重置密码", detail = "忘记密码重置")
    public R<?> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req.getEmail(), req.getCode(), req.getNewPassword());
        return R.ok("密码重置成功");
    }

    @GetMapping("/me")
    public R<?> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) throw new BizException(401, "未登录或Token已过期");
        return R.ok(authService.getCurrentUser(userId));
    }
}
