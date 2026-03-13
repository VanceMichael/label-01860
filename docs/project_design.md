# Minecraft 服务器官网 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Client["客户端"]
        A[用户端 frontend-user :8081]
        B[管理后台 frontend-admin :8082]
    end

    subgraph Server["服务端"]
        C[Spring Boot API :8080]
        C --> D[Controller Layer]
        D --> E[Service Layer]
        E --> F[Mapper Layer]
        F --> G[(MySQL 8.0 :3306)]
    end

    A -->|Axios HTTP| C
    B -->|Axios HTTP| C
    C -->|JWT Auth| A
    C -->|JWT Auth| B
```

## 2. ER 图

```mermaid
erDiagram
    USER {
        bigint id PK
        varchar username
        varchar email
        varchar password
        varchar avatar
        tinyint role "0=user,1=admin"
        tinyint status "0=disabled,1=active"
        datetime created_at
        datetime updated_at
    }

    ANNOUNCEMENT {
        bigint id PK
        varchar title
        text content
        tinyint status "0=draft,1=published"
        bigint author_id FK
        datetime created_at
        datetime updated_at
    }

    FAQ {
        bigint id PK
        varchar question
        text answer
        varchar category
        int sort_order
        tinyint status "0=hidden,1=visible"
        datetime created_at
    }

    SERVER_STATUS {
        bigint id PK
        varchar server_ip
        int online_players
        int max_players
        tinyint is_online
        varchar version
        datetime checked_at
    }

    PLAYER_STAT {
        bigint id PK
        varchar player_name
        varchar uuid
        bigint play_time_minutes
        int achievements
        int blocks_placed
        int mobs_killed
        datetime last_online
        datetime created_at
    }

    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar action
        varchar module
        varchar ip
        text detail
        datetime created_at
    }

    USER ||--o{ ANNOUNCEMENT : writes
    USER ||--o{ OPERATION_LOG : generates
```

## 3. 接口清单

### AuthController (`/api/auth`)
| Method | Path | Description |
|--------|------|-------------|
| POST | /register | 用户注册 |
| POST | /login | 用户登录 |
| POST | /forgot-password | 忘记密码 |
| GET | /me | 获取当前用户信息 |

### UserController (`/api/users`)
| Method | Path | Description |
|--------|------|-------------|
| GET | / | 分页查询用户列表(Admin) |
| PUT | /{id}/status | 启用/禁用用户(Admin) |
| PUT | /profile | 更新个人资料 |
| PUT | /password | 修改密码 |

### AnnouncementController (`/api/announcements`)
| Method | Path | Description |
|--------|------|-------------|
| GET | / | 分页查询公告 |
| GET | /{id} | 公告详情 |
| POST | / | 创建公告(Admin) |
| PUT | /{id} | 更新公告(Admin) |
| DELETE | /{id} | 删除公告(Admin) |

### FaqController (`/api/faqs`)
| Method | Path | Description |
|--------|------|-------------|
| GET | / | 查询FAQ列表(支持搜索) |
| POST | / | 创建FAQ(Admin) |
| PUT | /{id} | 更新FAQ(Admin) |
| DELETE | /{id} | 删除FAQ(Admin) |

### ServerStatusController (`/api/server`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /status | 获取服务器状态 |
| PUT | /status | 更新服务器状态(Admin) |

### PlayerStatController (`/api/players`)
| Method | Path | Description |
|--------|------|-------------|
| GET | /ranking | 玩家排行榜 |
| GET | /stats | 玩家统计概览 |

### OperationLogController (`/api/logs`)
| Method | Path | Description |
|--------|------|-------------|
| GET | / | 分页查询操作日志(Admin) |

## 4. UI/UX 规范

| 属性 | 值 |
|------|-----|
| 主色调 | #71A600 (Minecraft Green) |
| 辅助色 | #5A8A00 (Dark Green) |
| 背景色 | #1a1a2e (Deep Dark) |
| 卡片背景 | rgba(255,255,255,0.08) |
| 文字主色 | #E0E0E0 |
| 文字次色 | #A0A0A0 |
| 圆角 | 12px (卡片) / 8px (按钮) |
| 字体 | 'Press Start 2P' (标题), system-ui (正文) |
| 磨砂玻璃 | backdrop-filter: blur(16px) |
| 间距基数 | 8px (8/16/24/32/48) |
| 阴影 | 0 8px 32px rgba(0,0,0,0.3) |
