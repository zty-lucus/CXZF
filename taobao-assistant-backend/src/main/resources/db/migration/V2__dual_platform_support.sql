-- TaobaoAuth 表增加 platform 字段，支持淘宝和天猫双平台授权
ALTER TABLE t_taobao_auth ADD COLUMN platform VARCHAR(20) NOT NULL DEFAULT 'taobao' COMMENT '平台(taobao/tmall)';
ALTER TABLE t_taobao_auth ADD UNIQUE INDEX uk_user_platform (user_id, platform);

-- ProductImage 表增加 tmall_url 字段
ALTER TABLE t_product_image ADD COLUMN tmall_url VARCHAR(500) COMMENT '天猫图片空间URL';

-- 新增 workflow_task 表，支持完整工作流
CREATE TABLE IF NOT EXISTS t_workflow_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status INT DEFAULT 0 COMMENT '状态: 0=分析中, 1=完成, 2=失败',
    selected_product_ids TEXT COMMENT '选中的竞品ID(JSON数组)',
    style_report TEXT COMMENT '图片风格分析报告(JSON)',
    copy_report TEXT COMMENT '文案风格分析报告(JSON)',
    user_image_url VARCHAR(500) COMMENT '用户上传的商品照片URL',
    generated_images TEXT COMMENT 'AI生成的图片(JSON数组)',
    generated_copy TEXT COMMENT 'AI生成的文案(JSON)',
    final_status INT DEFAULT 0 COMMENT '最终状态: 0=待确认, 1=已确认, 2=已拒绝, 3=已上传',
    target_platform VARCHAR(50) COMMENT '目标上传平台(taobao/tmall/both)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流任务表';
