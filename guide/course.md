# 智约实验室 SmartLab · 架构与演示指南

## 系统架构

```mermaid
flowchart LR
    U[学生与教师] --> V[Vue 3 单页应用]
    A[管理员] --> V
    V -->|REST /api| S[Spring Security 与 JWT]
    S --> C[Spring Boot 控制器]
    C --> B[预约、审核与设备服务]
    B --> M[MyBatis-Plus]
    M --> D[(MySQL 8)]
    B --> N[通知服务]
    N -->|WebSocket| V
    T[定时任务] --> B
```

前端使用 Vue Router 区分师生与管理员页面，Pinia 保存会话状态，Vue Query 获取和刷新服务端数据。后端保留原有 Java 包名 `com.lab.reservation`、数据库名 `lab_reservation` 和接口路径，已有数据库可以继续使用。

## 一次预约涉及哪些数据

| 环节 | 表 | 说明 |
| --- | --- | --- |
| 选择设备 | `lab`、`equipment` | 查看设备归属、实验室开放时间与设备状态 |
| 校验申请 | `sys_user`、`reservation_rule` | 按角色、信用分和预约时长等条件校验 |
| 提交与审核 | `reservation` | 保存申请人、设备、时间、用途与审批状态 |
| 通知 | `order_event`、`notification`、`notification_subscription` | 记录操作事件并按接收人生成消息 |
| 使用与归还 | `usage_record`、`credit_record` | 记录使用情况和信用分变动 |

## 课堂演示

新库导入后，`teacher1` 可查看数据采集器和分析天平的预约，`student1` 可查看已完成的函数信号发生器使用记录，`student2` 可查看已归还的偏光显微镜及对应的信用分变化。上述数据均为虚构样例。每台设备和实验室都配有[示意图](images.md)。


1. 用 `student1` 登录，在首页查看预约记录和信用分，进入「找实验室」并选择「电子系统实验室」。
2. 打开「四通道数字示波器」，选择未来开放且未被占用的时段，填写实验用途后提交。若演示账号已达到预约上限，可改用 `student2`。
3. 用另一个浏览器配置文件登录 `admin`，在「预约审核」按申请人、设备、日期和时段找到刚提交的记录，核对后审批。
4. 回到学生窗口，从「消息通知」和「我的预约」核对审批结果。通过详情查看设备及预约时间。
5. 回到管理面板，对照设备状态分布和按日展示的预约记录。未来日期的预约不会出现在今日列表。

## 维护入口

- [前端标题](../frontend/.env) 供浏览器、登录页和导航栏共用。修改后重启 Vite。
- [品牌组件](../frontend/src/components/common/BrandMark.vue) 使用[应用图标](../frontend/public/smartlab.svg)。登录与注册共用[访客布局](../frontend/src/layouts/BlankLayout.vue)。
- [后端工程](../backend/pom.xml) 和 [Swagger 配置](../backend/src/main/java/com/lab/reservation/config/SwaggerConfig.java) 分别控制构建产物与 API 展示名称。
- [初始化脚本](../backend/src/main/resources/data.sql) 提供 4 个账号、5 间实验室、20 台设备和 8 条示例预约。预约日期相对导入当天生成，后续状态可能随操作和定时任务变化。调整已导入的数据时，优先使用管理页面。
