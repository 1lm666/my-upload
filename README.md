# Blog Management System

一个现代化的博客管理系统，采用前后端分离架构。

## 技术栈

### 后端
- **Java 17**
- **Spring Boot 3.5**
- **MyBatis**
- **MySQL**
- **Redis**
- **JWT** (身份认证)

### 前端
- **Vue 3**
- **TypeScript**
- **Vite**
- **Pinia** (状态管理)
- **Element Plus** (UI 组件库)
- **Tailwind CSS** (样式)

## 功能特性

### 用户端
- 文章浏览与搜索
- 分类查看
- 标签筛选
- 用户注册与登录
- 个人文章管理
- 评论系统

### 管理端
- 文章管理（增删改查）
- 分类管理
- 标签管理
- 评论审核
- 用户管理
- 个人资料设置

## 项目结构

```
blog-web/
├── blog-management/    # 后端项目 (Spring Boot)
│   └── src/
│       ├── main/java/com/lm/blogmanagement/
│       │   ├── controller/   # 控制器层
│       │   ├── service/       # 服务层
│       │   ├── mapper/        # 数据访问层
│       │   ├── pojo/          # 实体类
│       │   ├── config/        # 配置类
│       │   └── interceptors/  # 拦截器
│       └── src/main/resources/
│           └── mapper/        # MyBatis XML 映射文件
│
└── frontend/           # 前端项目 (Vue 3)
    └── src/
        ├── api/           # API 接口
        ├── router/        # 路由配置
        ├── stores/        # 状态管理
        └── views/         # 页面组件
```

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis

### 后端配置

1. 创建数据库：
```sql
CREATE DATABASE blog_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 设置环境变量（推荐）或修改配置文件：

**方式一：设置环境变量**
```bash
# Windows (PowerShell)
$env:DB_USERNAME="your_db_username"
$env:DB_PASSWORD="your_db_password"
$env:JWT_SECRET_KEY="your_jwt_secret_key"
```

**方式二：修改配置文件**
编辑 `blog-management/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog_db?useSSL=false&serverTimezone=Asia/Shanghai
    username: your_db_username
    password: your_db_password
  redis:
    host: localhost
    port: 6379
```

3. 运行后端：
```bash
cd blog-management
mvn spring-boot:run
```

### 前端配置

1. 安装依赖：
```bash
cd frontend
npm install
```

2. 开发模式运行：
```bash
npm run dev
```

3. 生产环境构建：
```bash
npm run build
```

## API 文档

项目集成了 Knife4j API 文档，运行后访问：
- Swagger UI: http://localhost:8080/doc.html

## License

MIT License - 详见 [LICENSE](LICENSE) 文件
