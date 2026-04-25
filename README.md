# 数字医疗系统

基于 Spring Boot + MySQL + Redis + MyBatis + Vue 的数字医疗管理系统。

## 项目简介

本系统是一个功能完善的数字医疗管理系统，实现了用户管理、医生信息管理、在线预约挂号、病历记录管理等核心功能。系统采用前后端分离架构，后端使用 Spring Boot 框架，前端使用 Vue 3 + Element Plus。

## 技术栈

### 后端技术栈
- **Spring Boot 2.7.18** - 核心框架
- **MyBatis 2.3.2** - 持久层框架
- **MySQL 8.0** - 关系型数据库
- **Redis** - 缓存数据库
- **JWT** - 身份认证
- **Lombok** - 简化代码
- **FastJSON** - JSON 处理

### 前端技术栈
- **Vue 3** - 前端框架
- **Vue Router 4** - 路由管理
- **Axios** - HTTP 客户端
- **Element Plus** - UI 组件库
- **Vite** - 构建工具

## 项目结构

```
EZ/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ez/medical/
│   │   │   │   ├── config/     # 配置类
│   │   │   │   ├── controller/ # 控制器
│   │   │   │   ├── entity/     # 实体类
│   │   │   │   ├── mapper/     # Mapper 接口
│   │   │   │   ├── service/    # 服务层
│   │   │   │   ├── util/       # 工具类
│   │   │   │   ├── interceptor/# 拦截器
│   │   │   │   └── common/     # 公共类
│   │   │   └── resources/
│   │   │       ├── mapper/     # MyBatis XML
│   │   │       ├── application.yml
│   │   │       └── schema.sql  # 数据库初始化脚本
│   │   └── test/
│   └── pom.xml
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── views/              # 页面组件
│   │   ├── router/             # 路由配置
│   │   ├── utils/              # 工具类
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── README.md
```

## 功能模块

### 1. 用户管理
- 用户登录/登出
- JWT 身份认证
- 角色权限管理（管理员、医生、患者）
- Redis Token 管理

### 2. 医生管理
- 医生信息展示
- 医生科室分类
- 医生专长介绍
- 在线状态管理

### 3. 预约管理
- 在线预约挂号
- 预约状态管理（待确认、已确认、已完成、已取消）
- 预约记录查询
- 预约取消功能

### 4. 病历管理
- 病历记录创建
- 诊断结果记录
- 处方管理
- 医嘱管理

### 5. 个人信息
- 个人信息展示
- 基本信息管理

## 安装步骤

### 环境要求
- JDK 1.8+
- Node.js 16+
- MySQL 8.0+
- Redis 5.0+
- Maven 3.6+

### 1. 数据库配置

启动 MySQL 服务，执行数据库初始化脚本：

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

或者手动执行 SQL 文件中的内容。

### 2. Redis 配置

启动 Redis 服务：

```bash
redis-server
```

### 3. 后端配置

修改 `backend/src/main/resources/application.yml` 中的数据库和 Redis 连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/medical_system?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
  redis:
    host: localhost
    port: 6379
```

启动后端服务：

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 4. 前端配置

安装依赖并启动前端服务：

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 `http://localhost:3000` 启动。

## 测试账号

系统已预置以下测试账号：

### 管理员账号
- 用户名：`admin`
- 密码：`admin123`
- 权限：管理员

### 医生账号
- 用户名：`doctor1`
- 密码：`doctor123`
- 权限：医生（内科）

- 用户名：`doctor2`
- 密码：`doctor123`
- 权限：医生（外科）

- 用户名：`doctor3`
- 密码：`doctor123`
- 权限：医生（儿科）

### 患者账号
- 用户名：`patient1`
- 密码：`patient123`
- 权限：患者

- 用户名：`patient2`
- 密码：`patient123`
- 权限：患者

- 用户名：`patient3`
- 密码：`patient123`
- 权限：患者

## API 接口文档

### 用户接口
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息
- `POST /api/user/logout` - 用户登出

### 医生接口
- `GET /api/doctor/list` - 获取医生列表
- `GET /api/doctor/{id}` - 获取医生详情
- `GET /api/doctor/info` - 获取当前医生信息

### 预约接口
- `GET /api/appointment/list` - 获取预约列表
- `POST /api/appointment/create` - 创建预约
- `PUT /api/appointment/{id}/confirm` - 确认预约
- `PUT /api/appointment/{id}/complete` - 完成预约
- `PUT /api/appointment/{id}/cancel` - 取消预约

### 病历接口
- `GET /api/record/list` - 获取病历列表
- `POST /api/record/create` - 创建病历

## 快速启动

1. 启动 MySQL 和 Redis 服务
2. 执行数据库初始化脚本
3. 启动后端服务：`cd backend && mvn spring-boot:run`
4. 启动前端服务：`cd frontend && npm run dev`
5. 访问 `http://localhost:3000` 使用系统

## 注意事项

1. 确保 MySQL 和 Redis 服务正常运行
2. 首次运行需要执行数据库初始化脚本
3. 前端默认代理到后端 8080 端口
4. Token 有效期为 24 小时

## 贡献指南

欢迎提交 Issue 和 Pull Request 来改进本项目。

## 许可证

本项目采用 MIT 许可证。
