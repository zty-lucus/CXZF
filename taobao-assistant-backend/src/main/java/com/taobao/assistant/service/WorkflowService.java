package com.taobao.assistant.service;

import com.taobao.assistant.entity.WorkflowTask;

import java.util.List;

public interface WorkflowService {

    /**
     * 创建风格分析任务
     * @param userId 用户ID
     * @param selectedProductIds 选中的竞品数据JSON
     * @return 任务
     */
    WorkflowTask createStyleAnalysis(Long userId, String selectedProductIds);

    /**
     * 查询任务
     */
    WorkflowTask getTask(Long userId, Long taskId);

    /**
     * 用户任务列表
     */
    List<WorkflowTask> listTasks(Long userId, int page, int size);

    /**
     * 上传用户商品照片并触发AI处理
     */
    WorkflowTask uploadAndProcess(Long userId, Long taskId, String imageUrl);

    /**
     * 用户确认结果
     */
    WorkflowTask confirmResult(Long userId, Long taskId, boolean accepted, String feedback);

    /**
     * 设置目标平台并上传
     */
    WorkflowTask uploadToPlatform(Long userId, Long taskId, String platform);
}
