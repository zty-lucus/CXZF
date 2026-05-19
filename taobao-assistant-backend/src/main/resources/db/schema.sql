-- 淘宝辅助上货系统 建表SQL
-- 数据库: taobao_assistant

CREATE DATABASE IF NOT EXISTS taobao_assistant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE taobao_assistant;

-- 1. 用户表
CREATE TABLE t_user (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '用户ID',
    username        VARCHAR(50)     NOT NULL UNIQUE              COMMENT '用户名',
    password        VARCHAR(255)    NOT NULL                     COMMENT '密码(BCrypt加密)',
    nickname        VARCHAR(100)    DEFAULT NULL                 COMMENT '昵称',
    email           VARCHAR(100)    DEFAULT NULL                 COMMENT '邮箱',
    avatar          VARCHAR(500)    DEFAULT NULL                 COMMENT '头像URL',
    role            VARCHAR(20)     NOT NULL DEFAULT 'user'      COMMENT '角色: user-普通用户 admin-管理员',
    status          TINYINT         NOT NULL DEFAULT 1           COMMENT '状态: 0-禁用 1-正常',
    last_login_time DATETIME        DEFAULT NULL                 COMMENT '最后登录时间',
    last_login_ip   VARCHAR(50)     DEFAULT NULL                 COMMENT '最后登录IP',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0           COMMENT '逻辑删除: 0-未删 1-已删',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 商品表
CREATE TABLE t_product (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '商品ID',
    user_id         BIGINT          NOT NULL                     COMMENT '所属用户ID',
    title           VARCHAR(500)    NOT NULL                     COMMENT '商品标题',
    sub_title       VARCHAR(500)    DEFAULT NULL                 COMMENT '副标题/卖点',
    price           DECIMAL(10,2)   NOT NULL DEFAULT 0.00        COMMENT '商品价格',
    original_price  DECIMAL(10,2)   DEFAULT NULL                 COMMENT '原价/划线价',
    category_id     BIGINT          DEFAULT NULL                 COMMENT '系统分类ID',
    taobao_cat_id   BIGINT          DEFAULT NULL                 COMMENT '淘宝叶子类目ID',
    taobao_cat_name VARCHAR(200)    DEFAULT NULL                 COMMENT '淘宝类目名称',
    description     TEXT            DEFAULT NULL                 COMMENT '商品描述(HTML/富文本)',
    description_text TEXT           DEFAULT NULL                 COMMENT '商品描述(纯文本)',
    source_url      VARCHAR(1000)   DEFAULT NULL                 COMMENT '商品来源URL',
    source_platform VARCHAR(50)     DEFAULT NULL                 COMMENT '来源平台(taobao/jd/pinduoduo/other)',
    sku_list        JSON            DEFAULT NULL                 COMMENT 'SKU规格列表JSON',
    props           JSON            DEFAULT NULL                 COMMENT '商品属性键值对JSON',
    status          TINYINT         NOT NULL DEFAULT 0           COMMENT '状态: 0-草稿 1-待上传 2-上传中 3-已上传 4-上传失败',
    weight          DECIMAL(8,2)    DEFAULT NULL                 COMMENT '重量(kg)',
    stock_num       INT             DEFAULT 0                    COMMENT '库存数量',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_category (category_id),
    FOREIGN KEY (user_id) REFERENCES t_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 3. 商品图片表
CREATE TABLE t_product_image (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '图片ID',
    product_id      BIGINT          NOT NULL                     COMMENT '商品ID',
    image_type      TINYINT         NOT NULL                     COMMENT '图片类型: 1-主图 2-详情图 3-规格图',
    original_url    VARCHAR(1000)   DEFAULT NULL                 COMMENT '原始图片URL(来源)',
    local_path      VARCHAR(500)    DEFAULT NULL                 COMMENT '本地存储路径',
    stored_url      VARCHAR(1000)   DEFAULT NULL                 COMMENT '最终存储URL(本地服务/MinIO)',
    taobao_url      VARCHAR(1000)   DEFAULT NULL                 COMMENT '淘宝图片空间URL',
    file_name       VARCHAR(255)    DEFAULT NULL                 COMMENT '文件名',
    file_size       BIGINT          DEFAULT NULL                 COMMENT '文件大小(字节)',
    width           INT             DEFAULT NULL                 COMMENT '图片宽度(px)',
    height          INT             DEFAULT NULL                 COMMENT '图片高度(px)',
    sort_order      INT             NOT NULL DEFAULT 0           COMMENT '排序序号',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_product_id (product_id),
    INDEX idx_type (image_type),
    FOREIGN KEY (product_id) REFERENCES t_product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';

-- 4. 商品分类表
CREATE TABLE t_category (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '分类ID',
    parent_id       BIGINT          NOT NULL DEFAULT 0          COMMENT '父分类ID, 0为顶级',
    name            VARCHAR(100)    NOT NULL                     COMMENT '分类名称',
    level           TINYINT         NOT NULL DEFAULT 1           COMMENT '层级: 1-一级 2-二级 3-三级',
    sort_order      INT             NOT NULL DEFAULT 0           COMMENT '排序序号',
    icon            VARCHAR(500)    DEFAULT NULL                 COMMENT '图标',
    status          TINYINT         NOT NULL DEFAULT 1           COMMENT '状态: 0-禁用 1-正常',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 5. 上传历史记录表
CREATE TABLE t_upload_history (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '记录ID',
    user_id         BIGINT          NOT NULL                     COMMENT '用户ID',
    product_id      BIGINT          NOT NULL                     COMMENT '商品ID',
    taobao_num_iid  BIGINT          DEFAULT NULL                 COMMENT '淘宝商品数字ID',
    taobao_outer_id VARCHAR(100)    DEFAULT NULL                 COMMENT '淘宝商家编码',
    upload_status   TINYINT         NOT NULL DEFAULT 0           COMMENT '状态: 0-上传中 1-成功 2-失败',
    error_message   VARCHAR(2000)   DEFAULT NULL                 COMMENT '错误信息',
    request_data    TEXT            DEFAULT NULL                 COMMENT '请求参数快照(JSON)',
    response_data   TEXT            DEFAULT NULL                 COMMENT '响应数据快照(JSON)',
    upload_time     DATETIME        DEFAULT NULL                 COMMENT '上传时间',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id),
    INDEX idx_status (upload_status),
    FOREIGN KEY (user_id) REFERENCES t_user(id),
    FOREIGN KEY (product_id) REFERENCES t_product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='上传历史记录表';

-- 6. 淘宝授权信息表
CREATE TABLE t_taobao_auth (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '授权ID',
    user_id         BIGINT          NOT NULL                     COMMENT '系统用户ID',
    platform        VARCHAR(20)     NOT NULL DEFAULT 'taobao'    COMMENT '平台: taobao/tmall',
    taobao_nick     VARCHAR(100)    DEFAULT NULL                 COMMENT '淘宝卖家昵称',
    taobao_user_id  BIGINT          DEFAULT NULL                 COMMENT '淘宝用户ID',
    app_key         VARCHAR(100)    NOT NULL                     COMMENT '淘宝App Key',
    access_token    VARCHAR(500)    NOT NULL                     COMMENT 'Access Token',
    refresh_token   VARCHAR(500)    DEFAULT NULL                 COMMENT 'Refresh Token',
    token_expire    DATETIME        NOT NULL                     COMMENT 'Token过期时间',
    refresh_expire  DATETIME        DEFAULT NULL                 COMMENT 'Refresh Token过期时间',
    auth_scope      VARCHAR(500)    DEFAULT NULL                 COMMENT '授权范围',
    status          TINYINT         NOT NULL DEFAULT 1           COMMENT '状态: 0-失效 1-有效',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_user_id (user_id),
    UNIQUE KEY uk_user_app (user_id, app_key),
    FOREIGN KEY (user_id) REFERENCES t_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='淘宝授权信息表';

-- 7. 搜索历史表
CREATE TABLE t_search_history (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '记录ID',
    user_id         BIGINT          NOT NULL                     COMMENT '用户ID',
    keyword         VARCHAR(200)    NOT NULL                     COMMENT '搜索关键词',
    result_count    INT             DEFAULT 0                    COMMENT '结果数量',
    search_type     TINYINT         DEFAULT 1                    COMMENT '搜索类型: 1-AI搜索 2-URL采集',
    source_url      VARCHAR(1000)   DEFAULT NULL                 COMMENT '采集的源URL',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索历史表';

-- 8. 系统配置表
CREATE TABLE t_system_config (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '配置ID',
    config_key      VARCHAR(100)    NOT NULL UNIQUE              COMMENT '配置键',
    config_value    TEXT            DEFAULT NULL                 COMMENT '配置值',
    config_desc     VARCHAR(500)    DEFAULT NULL                 COMMENT '配置说明',
    config_type     VARCHAR(20)     DEFAULT 'string'             COMMENT '值类型: string/number/boolean/json',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT         NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 插入默认配置（IGNORE 避免重复键报错）
INSERT IGNORE INTO t_system_config (config_key, config_value, config_desc, config_type) VALUES
('ai_provider', 'deepseek', 'AI服务提供商', 'string'),
('ai_model', 'deepseek-chat', 'AI模型名称', 'string'),
('storage_type', 'local', '文件存储类型: local/minio', 'string'),
('max_main_images', '5', '商品最大主图数量', 'number'),
('max_detail_images', '20', '商品最大详情图数量', 'number');

-- 9. 竞品分析任务表
CREATE TABLE t_competitor_analysis (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '分析ID',
    user_id             BIGINT          NOT NULL                     COMMENT '用户ID',
    keyword             VARCHAR(200)    NOT NULL                     COMMENT '搜索关键词',
    category            VARCHAR(200)    DEFAULT NULL                 COMMENT '商品类目',
    product_id          BIGINT          DEFAULT NULL                 COMMENT '关联的商品ID(可选)',
    competitor_count    INT             NOT NULL DEFAULT 0           COMMENT '竞品数量',
    image_style_summary TEXT            DEFAULT NULL                 COMMENT '图片风格分析总结(JSON)',
    title_keyword_summary TEXT          DEFAULT NULL                 COMMENT '标题关键词分析总结(JSON)',
    pricing_summary     TEXT            DEFAULT NULL                 COMMENT '价格分析总结(JSON)',
    selling_points_summary TEXT         DEFAULT NULL                 COMMENT '卖点分析总结(JSON)',
    review_highlights   TEXT            DEFAULT NULL                 COMMENT '买家评价亮点(JSON)',
    overall_suggestion  TEXT            DEFAULT NULL                 COMMENT '综合建议(纯文本)',
    status              TINYINT         NOT NULL DEFAULT 0           COMMENT '状态: 0-分析中 1-完成 2-失败',
    error_message       VARCHAR(2000)   DEFAULT NULL                 COMMENT '失败原因',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='竞品分析任务表';

-- 10. 竞品商品明细表
CREATE TABLE t_competitor_product (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '竞品ID',
    analysis_id         BIGINT          NOT NULL                     COMMENT '分析任务ID',
    title               VARCHAR(500)    NOT NULL                     COMMENT '商品标题',
    price               DECIMAL(10,2)   DEFAULT NULL                 COMMENT '商品价格',
    original_price      DECIMAL(10,2)   DEFAULT NULL                 COMMENT '商品原价',
    sales_count         VARCHAR(50)     DEFAULT NULL                 COMMENT '销量(如"1万+")',
    rating              DECIMAL(3,2)    DEFAULT NULL                 COMMENT '评分',
    review_count        INT             DEFAULT NULL                 COMMENT '评价数',
    source_url          VARCHAR(1000)   DEFAULT NULL                 COMMENT '商品链接',
    source_platform     VARCHAR(50)     DEFAULT NULL                 COMMENT '来源平台',
    main_image_urls     JSON            DEFAULT NULL                 COMMENT '主图URL列表JSON',
    title_keywords      JSON            DEFAULT NULL                 COMMENT '标题关键词提取JSON',
    selling_points      JSON            DEFAULT NULL                 COMMENT '卖点提取JSON',
    image_style         JSON            DEFAULT NULL                 COMMENT '图片风格分析JSON',
    review_summary      TEXT            DEFAULT NULL                 COMMENT '评价摘要',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_analysis_id (analysis_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='竞品商品明细表';

-- 11. AI改图任务表
CREATE TABLE t_ai_image_task (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '任务ID',
    user_id             BIGINT          NOT NULL                     COMMENT '用户ID',
    product_id          BIGINT          DEFAULT NULL                 COMMENT '关联商品ID(可选)',
    analysis_id         BIGINT          DEFAULT NULL                 COMMENT '关联竞品分析ID(可选)',
    original_image_url  VARCHAR(1000)   NOT NULL                     COMMENT '原始上传图片URL',
    removed_bg_url      VARCHAR(1000)   DEFAULT NULL                 COMMENT '抠图后的图片URL',
    target_style        VARCHAR(50)     DEFAULT NULL                 COMMENT '目标风格(white_bg/lifestyle/gradient/custom)',
    custom_prompt       TEXT            DEFAULT NULL                 COMMENT '自定义提示词',
    status              TINYINT         NOT NULL DEFAULT 0           COMMENT '状态: 0-待处理 1-抠图中 2-生成中 3-完成 4-失败',
    error_message       VARCHAR(2000)   DEFAULT NULL                 COMMENT '失败原因',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI改图任务表';

-- 12. AI改图结果表
CREATE TABLE t_ai_image_result (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '结果ID',
    task_id             BIGINT          NOT NULL                     COMMENT '改图任务ID',
    style_type          VARCHAR(50)     NOT NULL                     COMMENT '风格类型(white_bg/lifestyle/gradient/custom)',
    result_image_url    VARCHAR(1000)   NOT NULL                     COMMENT '生成结果图片URL',
    prompt_used         TEXT            DEFAULT NULL                 COMMENT '使用的生成提示词',
    width               INT             DEFAULT NULL                 COMMENT '图片宽度',
    height              INT             DEFAULT NULL                 COMMENT '图片高度',
    selected            TINYINT         NOT NULL DEFAULT 0           COMMENT '是否用户选中: 0-否 1-是',
    applied_to_product  TINYINT         NOT NULL DEFAULT 0           COMMENT '是否应用到商品: 0-否 1-是',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_task_id (task_id),
    INDEX idx_selected (selected)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI改图结果表';

-- 13. 工作流任务表
CREATE TABLE t_workflow_task (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT  COMMENT '任务ID',
    user_id             BIGINT          NOT NULL                     COMMENT '用户ID',
    status              TINYINT         NOT NULL DEFAULT 0           COMMENT '状态: 0-分析中 1-完成 2-失败',
    selected_product_ids TEXT           DEFAULT NULL                 COMMENT '选中的竞品ID列表JSON',
    style_report        TEXT            DEFAULT NULL                 COMMENT '图片风格分析报告JSON',
    copy_report         TEXT            DEFAULT NULL                 COMMENT '文案风格分析报告JSON',
    user_image_url      VARCHAR(1000)   DEFAULT NULL                 COMMENT '用户上传的商品照片URL',
    generated_images    TEXT            DEFAULT NULL                 COMMENT 'AI生成的图片JSON数组',
    generated_copy      TEXT            DEFAULT NULL                 COMMENT 'AI生成的文案JSON',
    final_status        TINYINT         NOT NULL DEFAULT 0           COMMENT '最终状态: 0-待确认 1-已确认 2-已拒绝 3-已上传',
    target_platform     VARCHAR(20)     DEFAULT NULL                 COMMENT '目标平台: taobao/tmall/both',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT         NOT NULL DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_final_status (final_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流任务表';
