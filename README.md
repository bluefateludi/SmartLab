# 智约实验室 SmartLab

面向高校实验教学的设备预约系统。师生可以按实验室查找设备、选择时段并跟踪预约进度。管理员负责设备维护、账号和预约审核、使用记录与信用规则管理。

![智约实验室登录页](guide/login.png)

## 课设版本

本仓库由 [bluefateludi](https://github.com/bluefateludi/SmartLab) 维护，基于 [Techd81 的校园实验室设备预约系统](https://github.com/Techd81/Campus-laboratory-equipment-reservation-system-based-on-Spring-Boot-Vue) 二次开发，保留原项目的 [MIT 版权及许可声明](LICENSE) 和 Git 提交历史。

本次改造覆盖中英文名称、烧瓶与勾选标记、显微镜插图、登录与注册界面、师生和管理员导航与首页、演示数据、接口文档和工程标识。预约、审核、信用与消息通知等业务沿用原项目。参见[架构与演示指南](guide/course.md)。

## 本地运行

准备 JDK 17 或 21、Maven 3.9、Node.js 22、npm 和 MySQL 8。以下命令从仓库根目录开始执行。

### 1. 初始化演示库

首次克隆后，在仓库根目录用 PowerShell 执行下面的命令，按提示输入本机 MySQL 密码。需要安装 MySQL 客户端并将 `mysql` 加入 PATH。

```powershell
.\scripts\init-demo.ps1 -User root -Port 3306
```

脚本在本机创建或使用空的 `lab_reservation`，检查图片、创建表、导入演示数据。已有表时会停止，避免覆盖已有记录。端口按实际情况填写，后端连接地址要使用同一端口。数据库只需初始化一次。

| 首次导入内容 | 数量 |
| --- | --- |
| 管理员、教师、学生 | 4 个账号 |
| 实验室与设备 | 5 间实验室、20 台设备，每条记录均有图片 |
| 预约与规则 | 8 条预约、3 条规则 |
| 设备使用与信用变动 | 2 条使用记录、1 条信用记录 |
| 操作时间线与消息 | 18 个事件、16 条通知、9 项订阅设置 |

[图片目录与生成说明](guide/images.md)列出了全部 25 张 AI 生成的教学示意图。图片存储在 `frontend/public/images/`，数据库保存站点路径。无需手动上传，构建时 Vite 会将它们复制到 `dist/images/`。仪器外观请以实际设备为准。

<details>
<summary>已有旧版 SmartLab 数据库，只补缺失的图片</summary>

从仓库根目录打开 MySQL 客户端，例如 `mysql --default-character-set=utf8mb4 -u root -p`，在客户端执行下列命令。脚本只为匹配的演示设备和实验室补空白图片，保留自行上传的图片、账号和预约记录。

```sql
SOURCE backend/src/main/resources/migrations/2026-12-14-demo-images.sql
```

</details>

<details>
<summary>不使用 PowerShell 时，手动初始化新库</summary>

从仓库根目录打开 MySQL 客户端，使用 UTF-8 连接，仅在全新空库按顺序执行下列命令。与上面的 PowerShell 初始化方式二选一。

```sql
SOURCE backend/src/main/resources/schema.sql
SOURCE backend/src/main/resources/migrations/2026-03-07-create-user-password-reset-record.sql
SOURCE backend/src/main/resources/data.sql
```

</details>

### 2. 启动后端

在 PowerShell 中指定可访问 `lab_reservation` 的本地数据库账号。默认端口为 3306，使用其他端口时修改下面的连接地址。

```powershell
Set-Location backend
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://127.0.0.1:3306/lab_reservation?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai'
$env:DB_USERNAME = Read-Host 'MySQL 用户名'
$env:DB_PASSWORD = (Get-Credential -UserName $env:DB_USERNAME -Message '输入本地 MySQL 密码').GetNetworkCredential().Password
$env:SERVER_ADDRESS = '127.0.0.1'
mvn spring-boot:run
```

后端默认监听 8080，接口前缀为 `/api`。[Swagger UI](http://localhost:8080/api/swagger-ui.html) 提供接口说明。打包命令为 `mvn -DskipTests package`，生成 `target/smartlab-backend-1.0.0.jar`。该命令跳过测试，完整测试另用 `mvn test` 执行。

### 3. 启动前端

在另一个 PowerShell 窗口从仓库根目录执行以下命令。

```powershell
Set-Location frontend
npm ci
npm run dev
```

访问 [SmartLab 登录页](http://localhost:5173/login)。前端通过 Vite 代理访问后端。如果调整了后端的 `SERVER_PORT`，启动前端前将 `VITE_BACKEND_PORT` 设为相同端口。

## 演示账号

| 身份 | 用户名 | 初始密码 | 演示姓名 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | 智约管理员 |
| 教师 | `teacher1` | `teacher123` | 陈知远 |
| 学生 | `student1` | `student123` | 林晓禾 |
| 学生 | `student2` | `student123` | 周亦航 |

以上账号仅供本地演示。姓名、院系和联系方式为虚构数据。请勿将演示密码或开发环境的 JWT 密钥用于公开服务。数据库密码和独立的 `JWT_SECRET` 通过环境变量传入，请勿提交到仓库。

## 验证

| 工作目录 | 命令 | 用途 |
| --- | --- | --- |
| `frontend` | `npm run test:run` | 前端单元测试 |
| `frontend` | `npm run build` | 类型检查及生产打包 |
| `backend` | `mvn test` | 后端测试 |

课设改造时，后端 270 项测试中有 5 项失败、31 项报错，与改造前本地日志中的用例一致。已知问题包括对未随仓库提供的启动脚本的依赖、部分 Mockito 模拟配置和 SSE 测试的数据类型不匹配。
