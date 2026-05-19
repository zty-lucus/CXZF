package com.taobao.assistant.service;

import com.taobao.assistant.dto.request.*;
import com.taobao.assistant.dto.response.UserProfileResponse;
import com.taobao.assistant.dto.vo.TokenVO;
import com.taobao.assistant.entity.User;

public interface UserService {

    TokenVO login(LoginRequest request, String ip);

    void register(RegisterRequest request);

    User getUserById(Long id);

    User getUserByUsername(String username);

    UserProfileResponse getProfile(Long userId);

    void updateProfile(Long userId, ProfileUpdateRequest request);

    void changePassword(Long userId, PasswordChangeRequest request);

    void requestPasswordReset(PasswordResetRequest request);

    void confirmPasswordReset(PasswordResetConfirmRequest request);
}
