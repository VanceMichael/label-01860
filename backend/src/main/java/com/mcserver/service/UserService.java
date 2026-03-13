package com.mcserver.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcserver.dto.ChangePasswordRequest;
import com.mcserver.dto.UpdateProfileRequest;
import com.mcserver.entity.User;
import com.mcserver.exception.BizException;
import com.mcserver.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    public Page<User> listUsers(int page, int size, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(User::getUsername, keyword).or().like(User::getEmail, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    public void updateStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BizException("用户不存在");
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("用户状态更新: id={}, status={}", id, status);
    }

    public User updateProfile(Long userId, UpdateProfileRequest req) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BizException("用户不存在");
        if (req.getUsername() != null) user.setUsername(req.getUsername());
        if (req.getEmail() != null) user.setEmail(req.getEmail());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());
        userMapper.updateById(user);
        user.setPassword(null);
        return user;
    }

    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BizException("用户不存在");
        String oldHash = com.mcserver.util.PasswordUtil.sha256Hex(req.getOldPassword());
        if (!oldHash.equals(user.getPassword())) {
            throw new BizException("旧密码不正确");
        }
        user.setPassword(com.mcserver.util.PasswordUtil.sha256Hex(req.getNewPassword()));
        userMapper.updateById(user);
        log.info("用户修改密码: id={}", userId);
    }
}
