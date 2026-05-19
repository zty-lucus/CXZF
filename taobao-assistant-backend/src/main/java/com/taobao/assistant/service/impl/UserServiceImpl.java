package com.taobao.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.dto.request.*;
import com.taobao.assistant.dto.response.UserProfileResponse;
import com.taobao.assistant.dto.vo.TokenVO;
import com.taobao.assistant.entity.User;
import com.taobao.assistant.mapper.UserMapper;
import com.taobao.assistant.service.UserService;
import com.taobao.assistant.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    // 密码重置码缓存 (username -> {code, expireTime, email})
    private final Map<String, ResetCodeInfo> resetCodeCache = new ConcurrentHashMap<>();

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public TokenVO login(LoginRequest request, String ip) {
        User user = getUserByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ip);
        userMapper.updateById(user);

        // 生成Token
        String role = user.getRole() != null ? user.getRole() : "user";
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), role);

        return TokenVO.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(86400L)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(role)
                .build();
    }

    @Override
    public void register(RegisterRequest request) {
        // 检查用户名是否已存在
        User existing = getUserByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setStatus(1);

        // 首个注册用户自动成为管理员
        Long userCount = userMapper.selectCount(null);
        user.setRole(userCount == 0 ? "admin" : "user");

        userMapper.insert(user);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
    }

    @Override
    public UserProfileResponse getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        UserProfileResponse resp = new UserProfileResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setEmail(user.getEmail());
        resp.setAvatar(user.getAvatar());
        resp.setRole(user.getRole() != null ? user.getRole() : "user");
        resp.setLastLoginTime(user.getLastLoginTime());
        resp.setLastLoginIp(user.getLastLoginIp());
        resp.setCreateTime(user.getCreateTime());
        return resp;
    }

    @Override
    public void updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        userMapper.updateById(user);
    }

    @Override
    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public void requestPasswordReset(PasswordResetRequest request) {
        User user = getUserByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (user.getEmail() == null || !user.getEmail().equalsIgnoreCase(request.getEmail())) {
            throw new BusinessException(ResultCode.USER_EMAIL_NOT_MATCH);
        }

        // 生成重置码 (基于用户名+邮箱+时间戳的SHA-256哈希前6位)
        String raw = user.getUsername() + user.getEmail() + System.currentTimeMillis();
        String code = generateResetCode(raw).substring(0, 6).toUpperCase();

        // 缓存15分钟
        resetCodeCache.put(user.getUsername(), new ResetCodeInfo(code, System.currentTimeMillis() + 15 * 60 * 1000, user.getEmail()));

        // 实际项目中这里应该发送邮件，目前打印到日志
        log.info("密码重置码 - 用户: {}, 邮箱: {}, 重置码: {} (15分钟内有效)", user.getUsername(), user.getEmail(), code);
    }

    @Override
    public void confirmPasswordReset(PasswordResetConfirmRequest request) {
        ResetCodeInfo info = resetCodeCache.get(request.getUsername());
        if (info == null || System.currentTimeMillis() > info.expireTime) {
            resetCodeCache.remove(request.getUsername());
            throw new BusinessException(ResultCode.USER_RESET_CODE_INVALID);
        }
        if (!info.code.equalsIgnoreCase(request.getResetCode())) {
            throw new BusinessException(ResultCode.USER_RESET_CODE_INVALID);
        }

        User user = getUserByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);

        // 清除已使用的重置码
        resetCodeCache.remove(request.getUsername());
    }

    private String generateResetCode(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return String.valueOf(System.currentTimeMillis());
        }
    }

    private static class ResetCodeInfo {
        String code;
        long expireTime;
        String email;

        ResetCodeInfo(String code, long expireTime, String email) {
            this.code = code;
            this.expireTime = expireTime;
            this.email = email;
        }
    }
}
