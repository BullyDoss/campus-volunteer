# 🏫 校园志愿时长管理系统 (Campus Volunteer Hours Management System)

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.x-4FC08D.svg)](https://vuejs.org)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com)
[![Redis](https://img.shields.io/badge/Redis-7.x-red.svg)](https://redis.io)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED.svg)](https://docker.com)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> 一款基于 Spring Boot 3 + Vue 3 的校园志愿服务时长管理平台，支持高并发报名、防作弊签到、数据可视化等功能。

---

## ✨ 核心功能

### 👤 用户系统
- 🔐 **多角色权限控制**：学生 / 组织者 / 管理员三级 RBAC 权限模型
- 🎫 **JWT 无状态认证**：Sa-Token + JWT + Redis 分布式会话
- 📱 **移动端适配**：Vant 4 组件库，完美支持手机浏览器

### 📋 活动管理
- ➕ **活动发布**：组织者可发布、编辑、取消活动
- 📊 **实时统计**：当前报名人数、剩余名额动态更新
- 🔍 **多条件筛选**：按状态、分类、时间范围筛选活动

### 📝 报名系统
- ⚡ **分布式锁防超卖**：Redisson 实现高并发场景下的名额控制
- ✅ **审核机制**：支持自动通过 / 人工审核两种模式
- ❌ **取消报名**：学生可灵活取消已报名的活动

### ✅ 签到签退
- 📍 **GPS 定位校验**：Haversine 公式计算距离，防止远程签到
- 🔄 **动态二维码**：每次签到生成唯一二维码，防止截图作弊
- ⏰ **时间窗口控制**：严格的签到/签退时间段限制

### 📈 数据统计
- 📊 **ECharts 可视化**：活动趋势、参与度、时长分布图表
- 📥 **Excel 导出**：EasyExcel 支持万级数据异步导出
- 🏆 **排行榜**：学生志愿时长排名，激励参与热情

### 🔒 安全特性
- 🛡️ **接口鉴权**：Sa-Token 拦截器 + 注解双重保护
- 🚫 **防重复提交**：前端拦截 + 后端幂等性校验
- 📝 **操作日志**：完整记录用户操作轨迹

---

## 🛠️ 技术栈

### 后端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | LTS 长期支持版本 |
| Spring Boot | 3.2.5 | 基础框架 |
| MyBatis-Plus | 3.5.6 | ORM 框架（分页/逻辑删除） |
| Sa-Token | 1.38.0 | 权限认证框架（JWT模式） |
| Redisson | 3.29.0 | 分布式锁客户端 |
| MySQL | 8.0.36 | 关系型数据库 |
| Redis | 7.x | 缓存 / 会话存储 |
| Knife4j | 4.4.0 | OpenAPI 3.0 接口文档 |
| EasyExcel | 4.0.2 | Excel 导出引擎 |
| Hutool | 5.8.27 | 工具类库 |

### 前端技术
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 3.4.x | 渐进式 JavaScript 框架 |
| Vite | 5.1.x | 新一代前端构建工具 |
| Vant 4 | 4.8.x | 移动端 UI 组件库（学生端） |
| Element Plus | 2.5.x | 桌面端 UI 组件库（管理后台） |
| Pinia | 2.1.x | Vue 状态管理 |
| Axios | 1.6.x | HTTP 客户端 |
| ECharts | 5.5.x | 数据可视化图表 |

### 基础设施
| 技术 | 说明 |
|------|------|
| Docker Compose | 一键启动 MySQL + Redis |
| Maven | Java 项目依赖管理 |
| npm | Node.js 包管理器 |

---

## 📁 项目结构

```
campus-volunteer/
├── server/                          # 后端服务 (Spring Boot)
│   ├── src/main/java/com/campus/volunteer/
│   │   ├── CampusVolunteerApplication.java    # 启动类
│   │   ├── config/                            # 配置类
│   │   │   ├── MybatisPlusConfig.java         # 分页插件
│   │   │   ├── RedissonConfig.java            # Redisson配置
│   │   │   └── Knife4jConfig.java             # API文档配置
│   │   ├── security/                          # 安全模块
│   │   │   ├── SaTokenConfig.java             # Sa-Token拦截器
│   │   │   └── StpInterfaceImpl.java          # 权限查询实现
│   │   ├── common/                            # 通用模块
│   │   │   ├── Result.java                    # 统一响应
│   │   │   ├── BusinessException.java         # 业务异常
│   │   │   ├── GlobalExceptionHandler.java     # 全局异常处理
│   │   │   └── ErrorCode.java                 # 错误码定义
│   │   └── module/                            # 业务模块
│   │       ├── user/                          # 用户模块
│   │       ├── activity/                      # 活动模块
│   │       ├── enrollment/                    # 报名模块
│   │       ├── attendance/                    # 签到模块
│   │       └── statistics/                    # 统计模块
│   └── src/main/resources/
│       └── application.yml                    # 应用配置
│
├── web-student/                     # 学生端 (Vue 3 + Vant 4)
│   ├── src/
│   │   ├── api/                # API 接口封装
│   │   ├── views/              # 页面组件
│   │   ├── stores/             # Pinia 状态管理
│   │   └── router/             # 路由配置
│   └── package.json
│
├── web-admin/                       # 管理后台 (Vue 3 + Element Plus)
│   ├── src/
│   │   ├── api/                # API 接口封装
│   │   ├── views/              # 页面组件
│   │   ├── layout/             # 布局组件
│   │   ├── stores/             # Pinia 状态管理
│   │   └── router/             # 路由配置
│   └── package.json
│
├── sql/
│   └── init.sql                     # 数据库初始化脚本
│
├── docker-compose.yml               # Docker 编排文件
└── README.md                        # 项目说明文档
```

---

## 🚀 快速开始

### 环境要求

- **JDK**: 17+ ([下载地址](https://adoptium.net/))
- **Node.js**: 16+ ([下载地址](https://nodejs.org/))
- **Maven**: 3.8+ ([下载地址](https://maven.apache.org/))
- **Docker Desktop**: 4.0+ ([下载地址](https://docker.com/products/docker-desktop))
- **Git**: 最新版 ([下载地址](https://git-scm.com/))

---

### 步骤 1：克隆项目

```bash
git clone https://github.com/BullyDoss/campus-volunteer.git
cd campus-volunteer
```

---

### 步骤 2：启动数据库服务

使用 Docker Compose 一键启动 MySQL 和 Redis：

```bash
docker-compose up -d
```

**验证容器运行状态**：
```bash
docker ps
```

应该看到两个容器在运行：
- `campus-mysql` (端口 3307)
- `campus-redis` (端口 6379)

**初始化数据库表结构**（等待 30 秒让 MySQL 完全启动）：

```bash
# Windows
docker exec -i campus-mysql mysql -u root -proot123 campus_volunteer < sql/init.sql

# Mac/Linux
docker exec -i campus-mysql mysql -u root -proot123 campus_volunteer < sql/init.sql
```

---

### 步骤 3：启动后端服务

**打开第 1 个终端窗口**：

```bash
cd server
mvn clean install -DskipTests
mvn spring-boot:run
```

**预期输出**：
```
✅ Started CampusVolunteerApplication in x.x seconds
```

**访问 API 文档**：http://localhost:8080/api/doc.html

---

### 步骤 4：启动学生端前端

**打开第 2 个终端窗口**：

```bash
cd web-student
npm install
npm run dev
```

**访问地址**：http://localhost:3000

**默认登录账号**：
- 用户名：`admin`
- 密码：`admin123`

---

### 步骤 5：启动管理后台（可选）

**打开第 3 个终端窗口**：

```bash
cd web-admin
npm install
npm run dev
```

**访问地址**：http://localhost:3001

---

## 📱 系统演示

### 学生端功能流程

```
注册账号 → 登录系统 → 浏览活动 → 报名参加 → GPS签到 → 签退离场 → 查看时长
```

### 管理员功能流程

```
登录后台 → 发布活动 → 审核报名 → 查看统计 → 导出报表 → 系统管理
```

---

## 🔌 API 接口文档

启动后端服务后访问：**http://localhost:8080/api/doc.html**

### 主要接口列表

| 模块 | 接口路径 | 方法 | 说明 |
|------|----------|------|------|
| 认证 | `/api/auth/login` | POST | 用户登录 |
| 认证 | `/api/auth/register` | POST | 用户注册 |
| 认证 | `/api/auth/info` | GET | 获取当前用户信息 |
| 活动 | `/api/activity/list` | GET | 活动列表（分页） |
| 活动 | `/api/activity/{id}` | GET | 活动详情 |
| 活动 | `/api/activity/create` | POST | 创建活动（组织者） |
| 报名 | `/api/enrollment/enroll` | POST | 报名参加活动 |
| 报名 | `/api/enrollment/my` | GET | 我的报名记录 |
| 报名 | `/api/enrollment/audit` | POST | 审核报名（管理员） |
| 签到 | `/api/attendance/sign-in` | POST | 签到（GPS+二维码） |
| 签到 | `/api/attendance/sign-out` | POST | 签退 |
| 统计 | `/api/statistics/dashboard` | GET | 仪表盘数据 |
| 统计 | `/api/statistics/export` | POST | 导出 Excel |

---

## 🗄️ 数据库设计

### ER 关系图

```
cv_user (用户表)
  ├── cv_user_role (用户角色关联表) ──→ cv_role (角色表)
  ├── cv_enrollment (报名记录表) ──→ cv_activity (活动表)
  ├── cv_attendance (签到记录表) ──→ cv_enrollment
  └── cv_volunteer_hours (志愿时长汇总表)

cv_operation_log (操作日志表)
```

### 核心表说明

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| `cv_user` | 用户基础信息 | username, password, student_id, status |
| `cv_role` | 角色定义 | STUDENT / ORGANIZER / ADMIN |
| `cv_activity` | 志愿活动 | title, location, start_time, max_participants |
| `cv_enrollment` | 报名记录 | activity_id, user_id, status (待审核/已通过) |
| `cv_attendance` | 签到签退 | sign_in_time, gps坐标, actual_hours |
| `cv_volunteer_hours` | 时长汇总 | total_hours, this_year_hours, activity_count |

---

## ⚙️ 配置说明

### 后端配置 (`server/src/main/resources/application.yml`)

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:mysql://localhost:3307/campus_volunteer
    username: root
    password: root123

  data:
    redis:
      host: localhost
      port: 6379

sa-token:
  token-name: Authorization
  timeout: 2592000        # 30天有效期
  activity-timeout: 1800  # 30分钟无操作过期
  is-concurrent: true     # 允许同账号多地登录
```

### 前端代理配置

**学生端** (`web-student/vite.config.js`)：
```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

**管理后台** (`web-admin/vite.config.js`)：
```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

---

## 🐳 Docker 部署（生产环境）

### 使用 Docker Compose 编排全部服务

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0.36
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: campus_volunteer
    ports:
      - "3307:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

volumes:
  mysql_data:
```

### 启动命令

```bash
# 构建并启动所有服务
docker-compose up -d --build

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

---

## 🧪 测试

### 运行后端单元测试

```bash
cd server
mvn test
```

### 运行前端测试（如果配置了）

```bash
cd web-student
npm run test

cd web-admin
npm run test
```

---

## 📊 性能指标

| 指标 | 目标值 | 说明 |
|------|--------|------|
| **并发用户数** | 1000+ | Redisson 分布式锁保障 |
| **响应时间 (P99)** | < 500ms | API 接口平均响应 |
| **签到准确率** | ±10米 | GPS 定位精度 |
| **数据导出** | 10万条/次 | EasyExcel 流式写入 |
| **系统可用性** | 99.9% | Docker 容器化部署 |

---

## 🔐 安全机制

### 1. 认证与授权
- Sa-Token JWT 模式实现无状态认证
- RBAC 三级权限模型（学生/组织者/管理员）
- Token 自动刷新机制（30分钟活跃续期）

### 2. 数据安全
- 密码 MD5 加密存储（生产环境建议升级为 BCrypt）
- SQL 注入防护（MyBatis-Plus 参数化查询）
- XSS 攻击防御（前端输入过滤）

### 3. 业务安全
- **防超卖**：Redisson 分布式锁控制报名名额
- **防作弊签到**：GPS距离校验 + 动态二维码
- **防重复提交**：前端按钮禁用 + 后端幂等性检查
- **操作审计**：完整日志记录关键操作

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

### 开发流程

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

### 代码规范

- **Java**: 遵循 Alibaba Java Coding Guidelines
- **Vue**: 遵循 Vue 3 Style Guide
- **提交信息**: 使用 Conventional Commits 规范
  - `feat:` 新功能
  - `fix:` Bug 修复
  - `docs:` 文档更新
  - `style:` 代码格式调整
  - `refactor:` 重构
  - `test:` 测试相关
  - `chore:** 构建/工具变更

---

## 📄 许可证

本项目采用 [MIT License](LICENSE) 开源协议。

---

## 🙏 致谢

- [Spring Boot](https://spring.io/projects/spring-boot) - 企业级 Java 开发框架
- [Vue.js](https://vuejs.org/) - 渐进式 JavaScript 框架
- [Sa-Token](https://sa-token.cc/) - 轻量级权限认证框架
- [MyBatis-Plus](https://baomidou.com/) - 强大的 MyBatis 增强工具
- [Vant](https://vant-ui.github.io/vant/#/zh-CN) - 移动端 Vue 组件库
- [Element Plus](https://element-plus.org/) - 基于 Vue 3 的桌面端组件库
- [Knife4j](https://doc.xiaominfo.com/) - Swagger 增强 UI
- [Docker](https://docker.com) - 容器化部署方案

---

## 📞 联系方式

- **GitHub Issues**: [提交问题](https://github.com/BullyDoss/campus-volunteer/issues)
- **Email**: your-email@example.com

---

## 📈 更新日志

### v1.0.0 (2026-05-06)
✅ 初始版本发布
- ✅ 完成核心功能开发（用户/活动/报名/签到/统计）
- ✅ 实现 RBAC 权限控制系统
- ✅ 集成 Redisson 分布式锁防超卖
- ✅ 完成 GPS 签到 + 动态二维码防作弊
- ✅ 支持 EasyExcel 万级数据导出
- ✅ ECharts 数据可视化大屏
- ✅ Docker Compose 一键部署

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给一个 Star 支持一下！⭐**

Made with ❤️ by [BullyDoss](https://github.com/BullyDoss)

</div>
