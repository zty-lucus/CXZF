package com.taobao.assistant.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taobao.assistant.common.exception.BusinessException;
import com.taobao.assistant.common.result.Result;
import com.taobao.assistant.common.result.ResultCode;
import com.taobao.assistant.entity.SystemConfig;
import com.taobao.assistant.interceptor.JwtAuthInterceptor;
import com.taobao.assistant.mapper.SystemConfigMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "系统配置", description = "系统配置管理")
@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigMapper systemConfigMapper;

    @Operation(summary = "获取所有配置")
    @GetMapping
    public Result<List<SystemConfig>> list() {
        return Result.success(systemConfigMapper.selectList(null));
    }

    @Operation(summary = "获取单个配置")
    @GetMapping("/{key}")
    public Result<SystemConfig> get(@PathVariable String key) {
        SystemConfig config = systemConfigMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key)
        );
        return Result.success(config);
    }

    @Operation(summary = "更新配置（仅管理员）")
    @PutMapping("/{key}")
    public Result<Void> update(HttpServletRequest request, @PathVariable String key, @RequestBody Map<String, String> body) {
        checkAdmin(request);
        SystemConfig config = systemConfigMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key)
        );
        if (config != null) {
            config.setConfigValue(body.get("value"));
            systemConfigMapper.updateById(config);
        }
        return Result.success();
    }

    @Operation(summary = "批量更新配置（仅管理员）")
    @PutMapping("/batch")
    public Result<Void> batchUpdate(HttpServletRequest request, @RequestBody Map<String, String> configs) {
        checkAdmin(request);
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            SystemConfig config = systemConfigMapper.selectOne(
                    new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, entry.getKey())
            );
            if (config != null) {
                config.setConfigValue(entry.getValue());
                systemConfigMapper.updateById(config);
            }
        }
        return Result.success();
    }

    private void checkAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute(JwtAuthInterceptor.ROLE_ATTR);
        if (!"admin".equals(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }
}
