# 更新日志 - 2026-05-19

## 一、前端性能优化

### Element Plus 按需自动导入
- 安装 `unplugin-auto-import` 和 `unplugin-vue-components` 插件
- `vite.config.ts` 配置 `ElementPlusResolver`，实现组件和 API 按需导入
- `main.ts` 移除全量 `import ElementPlus` 和 `app.use(ElementPlus)`，减小打包体积
- 中文语言包改由 `App.vue` 的 `<el-config-provider>` 注入
- 新增 `src/shims-element-plus.d.ts` 解决 locale 模块类型声明

### 清理冗余导入
- 移除 15 个 Vue 文件中的 `import { ElMessage } from 'element-plus'`（自动导入）
- 移除 5 个 Vue 文件中的 `import { ... } from '@element-plus/icons-vue`（保留图标显式导入，自动导入不支持）
- `request.ts` 保留 `ElMessage` 显式导入（工具文件不走自动导入）

## 二、代码清理

### 后端
- 删除未使用的 `image-style-prompt.txt` 模板文件
- `TaobaoSignUtil.java` 移除死代码 `TAOBAO_API_URL` 常量和 `getApiUrl()` 方法

### 前端
- `SearchView.vue` 中文变量名规范化：`采集Url` / `采集Loading` → `collectUrl` / `collectLoading`
- `.env.production` 移除未使用的 `VITE_API_BASE_URL` 配置

## 三、Bug 修复

### 登录 500 错误
- **根因**：`application-dev.yml` 数据库用户名默认值 `mysql` 错误，实际应为 `root`
- 修改 `application-dev.yml`：`username: ${DB_USERNAME:mysql}` → `username: ${DB_USERNAME:root}`
- JDBC URL 增加 `createDatabaseIfNotExist=true` 参数
- 配置 `spring.sql.init.mode=always` + `schema-locations: classpath:db/schema.sql` 实现自动建库建表

### 数据库 Schema 补全
- `t_taobao_auth` 表补充 `platform` 列（实体类已有但建表 SQL 缺失）
- 新增 `t_workflow_task` 工作流任务表建表语句

### 工作台快捷操作对齐
- `DashboardView.vue` 的 `.quick-actions` 按钮重置 `margin-left` 和 `margin-top`，修复第一个按钮偏移问题

## 四、涉及文件清单

| 文件 | 操作 |
|------|------|
| `vite.config.ts` | 新增 auto-import 插件配置 |
| `src/main.ts` | 移除 Element Plus 全量导入 |
| `src/App.vue` | 添加 el-config-provider 中文语言包 |
| `src/shims-element-plus.d.ts` | 新增类型声明 |
| `src/utils/request.ts` | 保留 ElMessage 显式导入 |
| `src/views/search/SearchView.vue` | 变量名规范化 |
| `src/views/dashboard/DashboardView.vue` | 修复按钮对齐 |
| `src/views/login/LoginView.vue` | 清理冗余导入 |
| `src/views/ai-image/AiImageView.vue` | 清理冗余导入 |
| `src/views/history/UploadHistoryView.vue` | 清理冗余导入 |
| `src/views/category/CategoryManageView.vue` | 清理冗余导入 |
| `src/views/workflow/UploadConfirmView.vue` | 清理冗余导入 |
| `src/views/workflow/StyleProcessView.vue` | 清理冗余导入 |
| `src/views/workflow/StyleAnalysisView.vue` | 清理冗余导入 |
| `src/views/competitor/CompetitorAnalysisView.vue` | 清理冗余导入 |
| `src/views/product/ProductListView.vue` | 清理冗余导入 |
| `src/views/product/ProductEditView.vue` | 清理冗余导入 |
| `src/views/settings/SystemSettingsView.vue` | 清理冗余导入 |
| `src/views/register/RegisterView.vue` | 清理冗余导入 |
| `src/views/upload/UploadListView.vue` | 清理冗余导入 |
| `src/views/taobao/TaobaoAuthView.vue` | 清理冗余导入 |
| `src/views/profile/ProfileView.vue` | 清理冗余导入 |
| `.env.production` | 移除无用变量 |
| `application-dev.yml` | 修复数据库用户名 |
| `schema.sql` | 补充 platform 列和 workflow_task 表 |
| `image-style-prompt.txt` | 删除 |
