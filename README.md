<div align="center">

# 校园实验室设备预约系统

**Campus Laboratory Equipment Reservation System**

基于 Spring Boot + Vue 3 的实验室设备预约管理平台 | A lab equipment reservation platform built with Spring Boot + Vue 3

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-17-orange)](backend/pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen)](backend/pom.xml)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883)](frontend/package.json)
[![Vite](https://img.shields.io/badge/Vite-6.1-646cff)](frontend/package.json)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479a1)](backend/src/main/resources/schema.sql)

</div>

---

## 📖 项目简介 | Introduction

**中文**：本项目是一个面向高校实验室的**设备预约与管理系统**，覆盖管理员、教师、学生三类角色，实现了实验室与设备管理、预约排期、信用积分、规则配置、使用记录、评价反馈与实时通知等完整业务闭环。系统采用前后端分离架构，后端基于 Spring Boot 提供 RESTful API，前端为 Vue 3 单页应用，支持 JWT 双令牌认证与 WebSocket 实时通知。

**English**: This project is a **lab equipment reservation and management system** for campus laboratories, covering three roles — administrators, teachers, and students. It delivers a complete business loop: lab & equipment management, reservation scheduling, credit scoring, rule configuration, usage records, reviews, and real-time notifications. Built with a separated frontend/backend architecture, the backend exposes RESTful APIs via Spring Boot, the frontend is a Vue 3 SPA, with JWT dual-token authentication and WebSocket real-time push.

---

## ✨ 功能特性 | Features

**中文**：

| 模块 | 说明 |
|------|------|
| 🔐 认证与授权 | JWT Access + Refresh 双令牌，Spring Security 基于角色的访问控制（管理员/教师/学生） |
| 🧪 实验室管理 | 实验室信息维护、开放时间配置、容量管理、状态管理 |
| 🔧 设备管理 | 设备信息维护、状态跟踪、所属实验室关联 |
| 📅 预约管理 | 按时间槽预约、审批流程、自动签到/签退、防冲突锁定 |
| ⏰ 时间槽管理 | 灵活的时段配置，支持时段粒度预约 |
| 📋 使用记录 | 预约使用全流程记录、历史追溯 |
| ⭐ 信用积分 | 信用分体系：违约扣分、规则配置、积分记录 |
| 📝 评价反馈 | 预约完成后评价，评价记录管理 |
| 🔔 实时通知 | WebSocket + SSE 通知推送、订阅管理、通知中心 |
| 👥 用户管理 | 多角色用户管理、审核、密码重置 |
| 📊 数据看板 | 仪表盘可视化统计（ECharts） |
| ⚖️ 规则配置 | 预约规则动态配置（时段限制、信用分阈值等） |

**English**:

| Module | Description |
|--------|-------------|
| 🔐 Auth & Authorization | JWT Access + Refresh dual-token, Spring Security role-based access control (admin / teacher / student) |
| 🧪 Lab Management | Lab info maintenance, opening hours, capacity & status management |
| 🔧 Equipment Management | Equipment info, status tracking, lab association |
| 📅 Reservation | Time-slot booking, approval flow, auto check-in/check-out, conflict-free locking |
| ⏰ Time Slot Management | Flexible slot configuration with slot-level reservation granularity |
| 📋 Usage Records | Full lifecycle records of reservations, history tracing |
| ⭐ Credit Scoring | Credit system: penalty deduction, rule configuration, credit records |
| 📝 Reviews | Post-reservation reviews and review record management |
| 🔔 Notifications | WebSocket + SSE push, subscription management, notification center |
| 👥 User Management | Multi-role users, review/approval, password reset |
| 📊 Dashboard | Visual statistics (ECharts) |
| ⚖️ Rules | Dynamic reservation rules (slot limits, credit thresholds, etc.) |

---

## 🏗️ 技术栈 | Tech Stack

**后端 | Backend**

| 技术 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 2.7.18 |
| Spring Security + JWT (JJWT) | 0.12.6 |
| MyBatis-Plus | 3.5.5 |
| MySQL | 8.x |
| SpringDoc OpenAPI (Swagger UI) | 1.8.0 |
| Caffeine Cache | ✅ |
| WebSocket / SSE | ✅ |

**前端 | Frontend**

| 技术 | 版本 |
|------|------|
| Vue | 3.5 |
| Vite | 6.1 |
| TypeScript | 5.7 |
| Naive UI | 2.41 |
| Tailwind CSS | 4.0 |
| Pinia | 2.3 |
| TanStack Vue Query | 5.65 |
| ECharts | 6.0 |
| Axios / Vue Router / VueUse | ✅ |

---

## 📁 项目结构 | Project Structure

```text
.
├── backend/                        # Spring Boot 后端
│   ├── src/main/java/com/lab/reservation/
│   │   ├── controller/             # REST 控制器
│   │   ├── service/                # 业务逻辑层
│   │   ├── mapper/                 # MyBatis-Plus 数据访问层
│   │   ├── entity/                 # 实体类
│   │   ├── dto/                    # 请求 DTO
│   │   ├── vo/                     # 响应 VO
│   │   ├── security/               # Spring Security + JWT
│   │   ├── websocket/              # WebSocket 通知
│   │   ├── config/                 # 配置类
│   │   ├── scheduler/              # 定时任务
│   │   └── common/ util/           # 通用工具
│   ├── src/main/resources/
│   │   ├── schema.sql              # 数据库建表脚本
│   │   ├── data.sql                # 初始化数据
│   │   ├── migrations/             # 增量迁移脚本
│   │   └── application*.yml        # 配置文件（环境变量驱动）
│   └── pom.xml
├── frontend/                       # Vue 3 前端
│   └── src/
│       ├── views/                  # 页面视图（auth/dashboard/equipment/lab/...）
│       ├── api/                    # API 封装（paths.ts / types/）
│       ├── stores/                 # Pinia 状态
│       ├── composables/            # 组合式函数
│       ├── components/             # 通用组件
│       └── assets/                 # 静态资源
└── .gitignore
```

---

## 🚀 快速开始 | Quick Start

### 环境要求 | Prerequisites

| 依赖 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.6+（或使用 `./mvnw`） |
| Node.js | 18+ |
| MySQL | 8.x |

### 1. 初始化数据库 | Initialize Database

```bash
# 创建数据库并导入表结构与初始数据
mysql -u root -p < backend/src/main/resources/schema.sql
mysql -u root -p < backend/src/main/resources/data.sql
```

### 2. 启动后端 | Start Backend

```bash
cd backend
# 通过环境变量配置数据库凭据与 JWT 密钥（不配置时使用 dev 默认值）
export DB_USERNAME=root
export DB_PASSWORD=your_password
export JWT_SECRET=your-256-bit-secret-key

./mvnw spring-boot:run
# 或 Windows: mvnw.cmd spring-boot:run
```

- API 地址：`http://localhost:8080/api`
- Swagger 文档：`http://localhost:8080/api/swagger-ui.html`

### 3. 启动前端 | Start Frontend

```bash
cd frontend
npm install
npm run dev
```

- 访问地址：`http://localhost:5173`

---

## 🔑 默认账号 | Default Accounts

> 初始数据由 `backend/src/main/resources/data.sql` 生成，密码均使用 BCrypt 加密。

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 Admin | `admin` | `admin123` |
| 教师 Teacher | `teacher1` | `teacher123` |
| 学生 Student | `student1` | `student123` |
| 学生 Student | `student2` | `student123` |

---

## 🧪 测试 | Testing

```bash
# 后端单元测试（JUnit 5 + Spring Boot Test）
cd backend && ./mvnw test

# 前端单元测试（Vitest + Vue Test Utils）
cd frontend && npm run test:run

# 前端 E2E 测试（Playwright）
cd frontend && npm run test:e2e

# 前端构建与类型检查
cd frontend && npm run build

# 代码规范检查
cd frontend && npm run lint && npm run format
```

---

## 📚 API 文档 | API Docs

启动后端后访问 Swagger UI：

```
http://localhost:8080/api/swagger-ui.html
```

OpenAPI JSON：`http://localhost:8080/api/v3/api-docs`

---

## 🗄️ 数据库 | Database

数据库名：`lab_reservation`（MySQL 8，utf8mb4），共 11 张业务表：

| 表名 | 说明 |
|------|------|
| `sys_user` | 用户表 |
| `lab` | 实验室表 |
| `equipment` | 设备表 |
| `reservation` | 预约表 |
| `reservation_rule` | 预约规则表 |
| `time_slot` | 时间槽表 |
| `usage_record` | 使用记录表 |
| `credit_record` | 信用积分记录表 |
| `user_review_record` | 用户评价记录表 |
| `order_event` | 订单事件表 |
| `notification` / `notification_subscription` | 通知及订阅表 |

---

## ⚙️ 配置说明 | Configuration

所有敏感配置均通过环境变量注入（详见 `backend/src/main/resources/application.yml`）：

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | `root123`（仅本地开发） |
| `JWT_SECRET` | JWT 签名密钥（≥256 bit） | dev 专用值（仅本地开发） |
| `SERVER_PORT` | 后端端口 | `8080` |
| `CORS_ORIGINS` | 允许的前端来源 | `http://localhost:5173` |
| `SPRING_PROFILES_ACTIVE` | 激活的 Spring 配置 | `dev` |
| `VITE_BACKEND_PORT` | 前端代理的后端端口 | `8080` |

> ⚠️ **生产环境请务必设置强密码与独立的 `JWT_SECRET`，切勿使用默认值。**

---

## 📜 开源协议 | License

本项目基于 [MIT License](LICENSE) 开源，欢迎学习和二次开发。

This project is open-sourced under the [MIT License](LICENSE). Feel free to learn from and build upon it.

---

<div align="center">

**校园实验室设备预约系统** · Made with ❤️ for campus laboratories

</div>
