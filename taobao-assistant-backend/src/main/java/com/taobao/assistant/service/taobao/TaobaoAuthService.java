package com.taobao.assistant.service.taobao;

import com.taobao.assistant.entity.TaobaoAuth;

public interface TaobaoAuthService {

    String getAuthUrl();

    String getAuthUrl(String platform);

    TaobaoAuth handleCallback(Long userId, String code);

    TaobaoAuth handleCallback(Long userId, String code, String platform);

    TaobaoAuth getAuth(Long userId);

    TaobaoAuth getAuth(Long userId, String platform);

    TaobaoAuth refreshToken(Long userId);

    TaobaoAuth refreshToken(Long userId, String platform);

    void revokeAuth(Long userId);

    void revokeAuth(Long userId, String platform);

    boolean isAuthorized(Long userId);

    boolean isAuthorized(Long userId, String platform);
}
