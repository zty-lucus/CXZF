# 淘宝辅助上货系统

基于 Spring Boot + Vue 3 的电商商品管理助手，支持 AI 智能搜索、竞品风格分析、AI 图片/文案生成、淘宝+天猫双平台上传。

## 系统架构

```
├── taobao-assistant-backend/    # 后端 (Spring Boot 3.2 + MyBatis-Plus + MySQL)
├── book-store-front/            # 前端 (Vue 3 + TypeScript + Element Plus + Vite)
└── README.md
```

## 核心功能

### 1. AI 商品搜索
- 支持淘宝、天猫、京东、拼多多四大主流电商平台
- 基于 Bing Search API 获取真实商品数据
- 通过 DeepSeek / 通义千问大模型结构化输出

### 2. 竞品风格分析
- 从搜索结果中选择竞品商品
- AI 分析竞品图片构图风格（白底/场景/模特/渐变等）
- AI 分析竞品文案风格（标题策略、卖点提炼、详情页结构）

### 3. AI 风格化处理
- 用户上传自己商品的照片
- AI 基于竞品风格生成商品主图（抠图 + 场景合成）
- AI 基于竞品文案风格生成商品标题、副标题、详情页文案
- 支持确认 / 重新生成 / 重新拍照

### 4. 淘宝 + 天猫双平台上传
- 支持同时管理淘宝店铺和天猫店铺的授权
- 上传时手动选择目标平台：淘宝 / 天猫 / 两个都上传
- 自动上传图片到平台图片空间并发布商品

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.2, MyBatis-Plus |
| 数据库 | MySQL 8.x |
| AI 服务 | DeepSeek API, 阿里云 DashScope (通义千问) |
| 图像处理 | 阿里云 DashScope (抠图 + 图像生成) |
| 搜索引擎 | Bing Search API |
| 电商平台 | 淘宝开放平台 API |
| 前端框架 | Vue 3, TypeScript, Vite |
| UI 组件 | Element Plus 2.7 |
| 状态管理 | Pinia |
| HTTP 客户端 | Axios |

## 快速开始

### 环境要求

- JDK 21+
- Node.js 18+
- MySQL 8.x
- Maven 3.8+

### 1. 数据库初始化

```sql
CREATE DATABASE taobao_assistant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

启动后端后会自动建表。手动执行迁移：

```sql
-- 文件: taobao-assistant-backend/src/main/resources/db/migration/V2__dual_platform_support.sql
ALTER TABLE t_taobao_auth ADD COLUMN platform VARCHAR(20) NOT NULL DEFAULT 'taobao';
ALTER TABLE t_taobao_auth ADD UNIQUE INDEX uk_user_platform (user_id, platform);
ALTER TABLE t_product_image ADD COLUMN tmall_url VARCHAR(500);
CREATE TABLE IF NOT EXISTS t_workflow_task (...);  -- 完整 SQL 见迁移文件
```

### 2. 配置环境变量

```bash
# 数据库密码
export DB_PASSWORD=your_db_password

# DeepSeek API Key (AI搜索和文案生成)
export DEEPSEEK_API_KEY=sk-xxxxxxxx

# 阿里云 DashScope API Key (图像处理)
export DASHSCOPE_API_KEY=sk-xxxxxxxx

# Bing Search API Key (真实商品搜索)
export BING_SEARCH_API_KEY=xxxxxxxx

# 淘宝开放平台
export TAOBAO_APP_KEY=your_taobao_app_key
export TAOBAO_APP_SECRET=your_taobao_app_secret

# 天猫开放平台
export TMALL_APP_KEY=your_tmall_app_key
export TMALL_APP_SECRET=your_tmall_app_secret

# JWT 密钥
export JWT_SECRET=your_jwt_secret
```

或直接修改 `taobao-assistant-backend/src/main/resources/application.yml`。

### 3. 启动后端

```bash
cd taobao-assistant-backend
mvn spring-boot:run
```

后端运行在 http://localhost:8080

### 4. 启动前端

```bash
cd book-store-front
npm install
npm run dev
```

前端运行在 http://localhost:5173

## API 文档

启动后端后访问 Knife4j 文档：http://localhost:8080/doc.html

### 主要接口

| 模块 | 接口 | 说明 |
|------|------|------|
| 搜索 | `POST /api/v1/search/ai` | AI 商品搜索 |
| 搜索 | `POST /api/v1/search/url` | URL 采集 |
| 工作流 | `POST /api/v1/workflow/analyze-style` | 创建风格分析任务 |
| 工作流 | `GET /api/v1/workflow/{taskId}` | 查询任务状态 |
| 工作流 | `POST /api/v1/workflow/{taskId}/upload-image` | 上传照片并触发 AI 处理 |
| 工作流 | `POST /api/v1/workflow/{taskId}/confirm` | 确认/重新生成 |
| 工作流 | `POST /api/v1/workflow/{taskId}/upload-to-platform` | 选择平台上传 |
| 授权 | `GET /api/v1/auth/status?platform=taobao` | 查询授权状态 |
| 授权 | `GET /api/v1/taobao/auth/url` | 获取淘宝授权链接 |
| 授权 | `GET /api/v1/tmall/auth/url` | 获取天猫授权链接 |
| 上传 | `POST /api/v1/upload/single` | 单个商品上传 |
| 上传 | `POST /api/v1/upload/batch` | 批量上传 |

## 用户流程

```
AI商品搜索 → 选择竞品 → 风格分析 → 拍照上传 → AI处理 → 确认 → 上传淘宝/天猫
```

1. **AI 搜索**：输入关键词，选择平台（淘宝/天猫/京东/拼多多），获取真实商品列表
2. **选择竞品**：勾选 1-N 个竞品商品
3. **风格分析**：AI 分析竞品的图片构图风格和文案风格
4. **拍照上传**：拍摄/上传自己商品的照片
5. **AI 处理**：基于竞品风格生成商品图片和文案
6. **确认结果**：查看生成结果，选择确认 / 重新生成 / 重新拍照
7. **选择平台上传**：选择上传到淘宝 / 天猫 / 两个都上传

## 项目结构

```
taobao-assistant-backend/src/main/java/com/taobao/assistant/
├── controller/                    # 控制器
│   ├── SearchController.java      # 搜索 API
│   ├── WorkflowController.java    # 工作流 API
│   ├── UploadController.java      # 上传 API
│   ├── TaobaoAuthController.java  # 授权 API (淘宝+天猫)
│   └── ...
├── service/
│   ├── ai/                        # AI 服务
│   │   ├── AiProductAnalyzer.java # 商品分析接口
│   │   ├── AiImageGenerator.java  # 图片生成接口
│   │   └── impl/                  # DeepSeek/Qwen 实现
│   ├── search/                    # 搜索服务
│   │   ├── WebSearchService.java  # 搜索接口
│   │   └── impl/BingSearchServiceImpl.java
│   ├── taobao/                    # 电商平台服务
│   │   ├── TaobaoApiService.java  # API 调用
│   │   ├── TaobaoAuthService.java # 授权管理
│   │   ├── TaobaoImageService.java# 图片上传
│   │   ├── TaobaoItemService.java # 商品发布
│   │   └── impl/
│   └── impl/
│       └── WorkflowServiceImpl.java # 工作流实现
├── entity/                        # 实体类
├── mapper/                        # MyBatis Mapper
├── dto/                           # 数据传输对象
├── common/                        # 公共模块 (枚举/异常/结果封装)
└── resources/
    ├── application.yml            # 配置文件
    ├── prompts/                   # AI 提示词模板
    └── db/migration/              # 数据库迁移

book-store-front/src/
├── api/modules/                   # API 模块
│   ├── search.ts                  # 搜索 API
│   ├── workflow.ts                # 工作流 API
│   ├── upload.ts                  # 上传 API
│   ├── taobaoAuth.ts              # 授权 API
│   └── ...
├── views/
│   ├── search/SearchView.vue      # AI 搜索页
│   ├── workflow/
│   │   ├── StyleAnalysisView.vue  # 竞品风格分析
│   │   ├── StyleProcessView.vue   # AI 处理 + 确认
│   │   └── UploadConfirmView.vue  # 上传确认
│   ├── upload/UploadListView.vue  # 上传管理
│   ├── taobao/TaobaoAuthView.vue # 店铺授权
│   └── ...
├── router/index.ts                # 路由配置
└── stores/                        # 状态管理
```

## 数据库表结构

| 表名 | 说明 |
|------|------|
| t_user | 用户表 |
| t_product | 商品表 |
| t_product_image | 商品图片表 (含 taobao_url, tmall_url) |
| t_taobao_auth | 平台授权表 (含 platform 字段区分淘宝/天猫) |
| t_search_history | 搜索历史 |
| t_upload_history | 上传历史 |
| t_workflow_task | 工作流任务表 |
| t_competitor_analysis | 竞品分析表 |
| t_ai_image_task | AI 改图任务表 |
| t_category | 分类表 |

## API Key 申请指南

| 服务 | 申请地址 | 用途 |
|------|----------|------|
| DeepSeek | https://platform.deepseek.com | AI 搜索、文案生成 |
| 阿里云 DashScope | https://dashscope.console.aliyun.com | 图片抠图、图像生成 |
| Bing Search | Azure Portal → Bing Search v7 | 真实商品搜索 |
| 淘宝开放平台 | https://open.taobao.com | 淘宝店铺授权和商品发布 |
| 淘宝开放平台 | https://open.taobao.com | 天猫店铺授权和商品发布 |

## 注意事项

- Bing Search API 有免费额度（1000 次/月），超出需付费
- 天猫和淘宝共用淘宝开放平台，但需要分别创建应用获取独立的 AppKey
- 天猫 API 方法名与淘宝不同（`tmall.item.add` vs `taobao.item.add`）
- 天猫商品发布可能需要品牌授权等额外资质
- JWT Token 有效期为 24 小时
