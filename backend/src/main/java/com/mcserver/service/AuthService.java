package com.mcserver.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mcserver.config.JwtUtil;
import com.mcserver.dto.LoginRequest;
import com.mcserver.dto.RegisterRequest;
import com.mcserver.entity.User;
import com.mcserver.exception.BizException;
import com.mcserver.mapper.UserMapper;
import com.mcserver.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /** 邮箱验证码缓存: email -> {code, expireTime} */
    private final Map<String, CodeEntry> emailCodes = new ConcurrentHashMap<>();
    /** 密码重置验证码缓存: email -> {code, expireTime} */
    private final Map<String, CodeEntry> resetCodes = new ConcurrentHashMap<>();

    private static final long CODE_EXPIRE_MS = 5 * 60 * 1000; // 5分钟

    record CodeEntry(String code, long expireAt) {
        boolean isValid(String input) {
            return code.equals(input) && System.currentTimeMillis() < expireAt;
        }
    }

    // ========== 邮箱验证码 ==========

    public Map<String, Object> sendEmailCode(String email) {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEmail, email)) > 0) {
            throw new BizException("该邮箱已被注册");
        }
        String code = generateCode();
        emailCodes.put(email, new CodeEntry(code, System.currentTimeMillis() + CODE_EXPIRE_MS));
        log.info("邮箱验证码 [{}]: {}", email, code);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "验证码已发送");
        // 模拟环境下返回验证码，生产环境应移除
        result.put("code", code);
        return result;
    }

    // ========== 注册（需验证码） ==========

    public Map<String, Object> register(RegisterRequest req) {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername())) > 0) {
            throw new BizException("用户名已存在");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEmail, req.getEmail())) > 0) {
            throw new BizException("邮箱已被注册");
        }
        // 验证邮箱验证码
        CodeEntry entry = emailCodes.get(req.getEmail());
        if (entry == null || !entry.isValid(req.getEmailCode())) {
            throw new BizException("邮箱验证码无效或已过期");
        }
        emailCodes.remove(req.getEmail());

        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(PasswordUtil.sha256Hex(req.getPassword()));
        user.setRole(0);
        user.setStatus(1);
        userMapper.insert(user);
        log.info("新用户注册: {}", user.getUsername());

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        return result;
    }

    // ========== 登录（支持 rememberMe） ==========

    public Map<String, Object> login(LoginRequest req) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (user == null) {
            throw new BizException("用户名或密码错误");
        }
        if (!PasswordUtil.sha256Hex(req.getPassword()).equals(user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BizException("账号已被禁用");
        }
        log.info("用户登录: {}, rememberMe: {}", user.getUsername(), req.getRememberMe());
        boolean remember = Boolean.TRUE.equals(req.getRememberMe());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), remember);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        result.put("rememberMe", remember);
        return result;
    }

    // ========== 忘记密码 ==========

    public Map<String, Object> sendResetCode(String email) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (user == null) {
            throw new BizException("该邮箱未注册");
        }
        String code = generateCode();
        resetCodes.put(email, new CodeEntry(code, System.currentTimeMillis() + CODE_EXPIRE_MS));
        log.info("密码重置验证码 [{}]: {}", email, code);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "重置验证码已发送");
        result.put("code", code);
        return result;
    }

    public void resetPassword(String email, String code, String newPassword) {
        CodeEntry entry = resetCodes.get(email);
        if (entry == null || !entry.isValid(code)) {
            throw new BizException("验证码无效或已过期");
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (user == null) {
            throw new BizException("该邮箱未注册");
        }
        user.setPassword(PasswordUtil.sha256Hex(newPassword));
        userMapper.updateById(user);
        resetCodes.remove(email);
        log.info("用户密码重置成功: {}", user.getUsername());
    }

    // ========== 其他 ==========

    public User getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BizException("用户不存在");
        return sanitizeUser(user);
    }

    private User sanitizeUser(User user) {
        user.setPassword(null);
        return user;
    }

    private String generateCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }
}
