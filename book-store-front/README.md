# 淘宝辅助上货系统 - 前端

基于 Vue 3 + Element Plus 的电商运营辅助工具前端项目。

## 技术栈

- **框架**: Vue 3.4 (Composition API + `<script setup>`)
- **UI 库**: Element Plus 2.7
- **状态管理**: Pinia 2.1
- **路由**: Vue Router 4.3
- **HTTP 客户端**: Axios 1.7
- **构建工具**: Vite 5.2
- **语言**: TypeScript 5.4
- **样式**: SCSS

## 功能模块

| 模块 | 路径 | 说明 |
|------|------|------|
| 工作台 | `/dashboard` | 数据概览仪表盘 |
| AI 商品搜索 | `/search` | 智能商品搜索 |
| 竞品分析 | `/competitor` | 竞品风格深度分析 |
| AI 改图 | `/ai-image` | AI 背景移除 + 风格化图片生成 |
| 商品管理 | `/product` | 商品 CRUD 管理 |
| 上传商品 | `/upload` | 批量上传至淘宝/天猫 |
| 上传历史 | `/history` | 上传记录查询 |
| 分类管理 | `/category` | 商品分类管理 |
| 店铺授权 | `/taobao/auth` | 淘宝/天猫 OAuth 授权 |
| 系统设置 | `/settings` | 系统参数配置 |

## 快速开始

```bash
# 安装依赖
npm install

# 启动开发服务器 (默认 http://localhost:5173)
npm run dev

# 构建生产版本
npm run build

# 预览构建结果
npm run preview
```

## 项目结构

```
src/
├── api/              # API 接口模块
│   └── modules/      # 按功能拆分 (auth, product, search, aiImage...)
├── assets/           # 静态资源
│   └── styles/       # 全局样式
├── components/       # 公共组件 (待扩展)
├── composables/      # 组合式函数 (待扩展)
├── layouts/          # 布局组件
│   ├── DefaultLayout.vue   # 主布局 (侧边栏 + 顶部栏 + 内容区)
│   └── BlankLayout.vue     # 空白布局 (登录/注册)
├── router/           # 路由配置
├── stores/           # Pinia 状态管理
│   └── modules/      # app (侧边栏状态), user (用户认证)
├── utils/            # 工具函数
│   └── request.ts    # Axios 实例 (拦截器/鉴权)
├── views/            # 页面视图
│   ├── login/        # 登录
│   ├── register/     # 注册
│   ├── dashboard/    # 工作台
│   ├── search/       # AI 搜索
│   ├── competitor/   # 竞品分析
│   ├── ai-image/     # AI 改图
│   ├── product/      # 商品管理
│   ├── upload/       # 上传
│   ├── history/      # 历史
│   ├── category/     # 分类
│   ├── settings/     # 设置
│   └── profile/      # 个人中心
├── App.vue           # 根组件
└── main.ts           # 入口文件
```

## 环境变量

在 `.env.development` 中配置:

```bash
VITE_API_BASE_URL=http://localhost:8080
```

API 请求通过 Vite 代理转发至后端服务 (`/api` -> `localhost:8080`)。

## 配套后端

后端项目位于 `../taobao-assistant-backend`，基于 Spring Boot + MyBatis-Plus，需要:

- MySQL 数据库
- DeepSeek API Key (AI 分析)
- DashScope API Key (AI 改图/抠图)
- Bing Search API Key (商品搜索)
