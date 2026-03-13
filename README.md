# CraftWorld - Minecraft 服务器官网

一个功能完整的 Minecraft 服务器官方网站，包含用户端官网和管理后台。

## How to Run

### Docker 一键启动（推荐）

```bash
docker-compose up --build -d
```

等待所有服务启动完成后即可访问。

### 手动启动

1. 启动 MySQL 8.0，创建数据库并执行 `backend/src/main/resources/schema.sql`
2. 启动后端：
```bash
cd backend
mvn spring-boot:run
```
3. 启动用户端前端：
```bash
cd frontend-user
npm install && npm run dev
```
4. 启动管理后台前端：
```bash
cd frontend-admin
npm install && npm run dev
```

## Services

| 服务 | 地址 | 说明 |
|------|------|------|
| 用户端官网 | http://localhost:8081 | Minecraft 服务器官网 |
| 管理后台 | http://localhost:8082 | 后台管理系统 |
| 后端 API | http://localhost:8080 | Spring Boot API |
| MySQL | localhost:3307 | 数据库 |

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | Admin123 |
| 普通用户 | Steve_Pro | User1234 |

注册功能开放，可自行注册普通用户账号。

## 题目内容

设计并开发一个功能完整的Minecraft服务器官方网站，需包含以下核心功能与设计要求：

1. **用户认证系统**：安全的用户注册（邮箱验证、密码强度检测）、登录（记住密码、忘记密码找回）、数据加密存储
2. **视觉设计规范**：透明现代风格，Minecraft 绿色(#71A600)主色调，磨砂玻璃(Glassmorphism)效果，响应式布局
3. **核心页面**：首页（服务器特色、在线人数、公告）、服务器介绍页、玩法内容页、Q&A页面（关键词搜索）
4. **技术实现**：现代 JavaScript 框架、动态视觉效果、Minecraft 风格字体与图标、性能优化
5. **附加功能**：服务器状态实时显示、玩家排行榜、新闻公告发布系统、管理员后台
# label-01860
