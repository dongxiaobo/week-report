# Weekly Report AI Agent - 周报定时发送助手

这是一个基于 AI 的周报定时发送助手系统，包含前后端。

## 项目结构

- `weekly-report-backend/` - Spring Boot 后端服务
- `weekly-report-frontend/` - Vue 3 前端应用

## 快速开始

### 后端

```bash
cd weekly-report-backend
mvn spring-boot:run
```

### 前端

```bash
cd weekly-report-frontend
npm install
npm run dev
```

详细文档请查看各子目录的 README.md。

## 功能特性

- ✅ 用户认证与 RBAC 权限管理
- ✅ 邮件收件人/发件人/组别管理
- ✅ 定时任务调度 (Cron)
- ✅ MCP (Model Context Protocol) 集成
- ✅ Spring AI 集成 (DeepSeek)
- ✅ 自动生成 Excel 周报
- ✅ 批量邮件发送

###




