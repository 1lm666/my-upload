# 🍳 Cook AI

一个基于 Spring Boot 和 Spring AI 的智能聊天机器人后端服务。

## ✨ 功能特性

- 🤖 支持与 DeepSeek 大模型进行对话
- 🔄 流式响应（SSE）- 实时显示 AI 回复
- ⏱️ 普通响应 - 等待完整回复后一次性显示
- 💾 Redis 会话管理 - 支持多用户会话隔离
- 🎨 内置 Web 前端界面

## 🛠️ 技术栈

- **框架**: Spring Boot 3.5.14
- **语言**: Java 17
- **AI 集成**: Spring AI 1.1.6
- **数据库**: Redis 7.x
- **AI 模型**: DeepSeek-V4-Pro (阿里云 DashScope)

## 🚀 快速开始

### 环境要求

- Java 17+
- Redis 7.x
- Maven 3.8+

### 配置说明

1. 修改 `src/main/resources/application.yaml`，配置你的阿里云 DashScope API Key：

```yaml
spring:
  ai:
    openai:
      api-key: YOUR_DASHSCOPE_API_KEY
      base-url: https://dashscope.aliyuncs.com/compatible-mode
```

### 启动方式

**开发模式**：
```bash
mvn spring-boot:run
```

**打包运行**：
```bash
mvn clean package
java -jar target/cook-ai-0.0.1-SNAPSHOT.jar
```

### 访问应用

启动后访问：`http://localhost:8080/`

## 📡 API 接口

### 普通对话
```
GET /ai/chat?sessionId={sessionId}&prompt={prompt}
```

### 流式对话
```
GET /ai/stream?sessionId={sessionId}&prompt={prompt}
```

## 📁 项目结构

```
src/main/java/com/lm/cookai/
├── CookAiApplication.java      # 启动类
├── Controller/
│   └── ChatController.java     # 聊天接口控制器
├── Pojo/
│   └── ChatMessage.java        # 消息实体
└── Config/
    ├── CommonConfig.java       # 通用配置
    ├── CorsConfig.java         # 跨域配置
    └── RedisConfig.java        # Redis配置

src/main/resources/
├── application.yaml            # 应用配置
└── static/
    └── index.html              # 前端界面
```

## 📝 License

MIT License