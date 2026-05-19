package com.taobao.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.taobao.assistant.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_workflow_task")
public class WorkflowTask extends BaseEntity {

    private Long userId;
    private Integer status; // 0=分析中, 1=完成, 2=失败
    private String selectedProductIds; // JSON数组
    private String styleReport; // 图片风格分析报告JSON
    private String copyReport; // 文案风格分析报告JSON
    private String userImageUrl; // 用户上传的商品照片URL
    private String generatedImages; // AI生成的图片JSON数组
    private String generatedCopy; // AI生成的文案JSON
    private Integer finalStatus; // 0=待确认, 1=已确认, 2=已拒绝, 3=已上传
    private String targetPlatform; // taobao/tmall/both
}
