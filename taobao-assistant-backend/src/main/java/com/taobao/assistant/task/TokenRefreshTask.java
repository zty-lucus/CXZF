package com.taobao.assistant.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taobao.assistant.entity.TaobaoAuth;
import com.taobao.assistant.mapper.TaobaoAuthMapper;
import com.taobao.assistant.service.taobao.TaobaoAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenRefreshTask {

    private final TaobaoAuthMapper taobaoAuthMapper;
    private final TaobaoAuthService taobaoAuthService;

    /**
     * 每30分钟检查一次，刷新即将过期的Token
     */
    @Scheduled(fixedRate = 1800000)
    public void refreshTokens() {
        LocalDateTime oneHourLater = LocalDateTime.now().plusHours(1);

        List<TaobaoAuth> nearExpiry = taobaoAuthMapper.selectList(
                new LambdaQueryWrapper<TaobaoAuth>()
                        .eq(TaobaoAuth::getStatus, 1)
                        .le(TaobaoAuth::getTokenExpire, oneHourLater)
        );

        for (TaobaoAuth auth : nearExpiry) {
            try {
                taobaoAuthService.refreshToken(auth.getUserId(), auth.getPlatform());
                log.info("自动刷新{}Token成功: userId={}", auth.getPlatform(), auth.getUserId());
            } catch (Exception e) {
                log.warn("自动刷新淘宝Token失败: userId={}, error={}", auth.getUserId(), e.getMessage());
            }
        }

        if (!nearExpiry.isEmpty()) {
            log.info("Token自动刷新完成，处理了{}个用户", nearExpiry.size());
        }
    }
}
