# CMM AI Code · AI 代码生成平台

<p align="center">
  <b>用自然语言生成可预览、可部署、可下载的网页应用</b>
</p>

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-21-orange" />
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.5.10-6DB33F" />
  <img alt="Vue" src="https://img.shields.io/badge/Vue-3.5-42B883" />
  <img alt="TypeScript" src="https://img.shields.io/badge/TypeScript-5.9-3178C6" />
  <img alt="Redis" src="https://img.shields.io/badge/Redis-6%2B-DC382D" />
  <img alt="MySQL" src="https://img.shields.io/badge/MySQL-8.0%2B-4479A1" />
</p>

---

## 项目简介

**CMM AI Code** 是一个前后端分离的 AI 代码生成平台。用户在对话中描述需求，平台基于 **LangChain4j + DeepSeek（OpenAI 兼容接口）** 生成 HTML、多文件或 Vue 3 项目代码，并支持：

- 流式返回生成过程（SSE），实时展示 AI 输出与工具调用
- 右侧实时预览生成结果
- 多轮对话、上下文记忆与历史记录
- 一键部署、下载源码
- 用户系统、签到日历、管理后台与数据统计

> 仓库地址：<https://github.com/AMcza/ai-code-project>

## 功能特性

| 模块 | 说明 |
| --- | --- |
| AI 对话生成 | 自然语言描述需求，自动生成网页代码 |
| 多种生成类型 | `HTML` 单文件、`MULTI_FILE` 多文件（HTML/CSS/JS）、`VUE_PROJECT` Vue 3 项目 |
| 智能类型路由 | 通过 `AiCodeGenTypeRoutingService` 根据需求自动选择代码生成类型 |
| 流式输出 | 后端 `Flux<ServerSentEvent>` + 前端 `EventSource` 实时展示 |
| 工具调用 | Vue 项目生成支持文件读写、修改、删除、目录读取等工具，最多连续调用 10 次 |
| 实时预览 | 生成完成后在页面内嵌 iframe 中预览 |
| 一键部署 | 将生成结果部署为可访问的页面，并返回访问地址 |
| 源码下载 | 应用创建者可下载生成项目的压缩包 |
| 对话记忆 | Redis 存储对话记忆，按应用隔离上下文；Caffeine 缓存 AI 服务实例 |
| 用户与权限 | 注册、登录、退出、个人信息修改、管理员角色校验 |
| 签到日历 | 基于 Redis BitSet 的年度签到记录与日历展示 |
| 管理后台 | 用户管理、应用管理、对话管理、数据统计图表 |
| 个人信息 | 查看 AI 模型额度、可用模型列表，编辑头像与昵称 |

## 系统架构

```mermaid
flowchart LR
    U[浏览器] --> FE["Vue 3 前端<br/>Ant Design Vue / Pinia"]
    FE -->|"REST / SSE"| BE["Spring Boot 后端<br/>端口 8123，前缀 /api"]
    BE --> AI["LangChain4j<br/>DeepSeek / OpenAI 兼容模型"]
    BE --> DB[(MySQL<br/>user / app / chat_history)]
    BE --> R[(Redis<br/>Session / 对话记忆 / 签到)]
    BE --> COS[(腾讯云 COS<br/>封面与截图)]
    BE --> FS["本地文件系统<br/>tmp/code_output"]
    BE -->|"npx serve"| PV[部署与预览服务]
    FS --> PV
```

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
| --- | --- | --- |
| Java | 21 | 开发语言 |
| Spring Boot | 3.5.10 | 核心框架 |
| MyBatis-Flex | 1.11.0 | ORM 与数据库操作 |
| LangChain4j | 1.1.0 | AI 服务、流式输出、工具调用 |
| LangChain4j OpenAI Starter | 1.1.0-beta7 | 接入 OpenAI 兼容模型 |
| Redis | 6.0+ | Session、对话记忆、签到记录 |
| Redisson | 3.21.0 | Redis 客户端（BitSet 签到） |
| MySQL | 8.0+ | 业务数据存储 |
| Knife4j | 4.4.0 | OpenAPI 接口文档 |
| Selenium | 4.33.0 | 网页截图 |
| 腾讯云 COS | 5.6.227 | 对象存储 |
| Hutool | 5.8.38 | 通用工具类 |

### 前端

| 技术 | 版本 | 用途 |
| --- | --- | --- |
| Vue | 3.5 | 前端框架 |
| TypeScript | 5.9 | 开发语言 |
| Vite | 7.3 | 构建工具 |
| Ant Design Vue | 4.2.6 | UI 组件库 |
| Pinia | 3.0.4 | 状态管理 |
| Vue Router | 4.6 | 路由 |
| Axios | 1.13 | HTTP 请求 |
| ECharts / vue-echarts | 6.1 / 8.0 | 数据可视化 |
| markdown-it / highlight.js | 14.1 / 11.11 | Markdown 渲染与代码高亮 |

## 项目结构

```text
cmm-ai-code/
├── cmm-ai-code-backtend/             # 后端（Spring Boot）
│   ├── sql/db.sql                    # 数据库表结构
│   ├── src/main/java/org/example/cmmaicodebacktend/
│   │   ├── ai/                       # AI 服务、模型、工具、消息模型
│   │   ├── config/                   # Redis、JSON、CORS、COS、模型配置
│   │   ├── controller/               # 用户、应用、对话、AI 余额、静态资源、健康检查
│   │   ├── core/                     # 代码解析、保存、流式处理、Vue 项目构建
│   │   ├── deploy/                   # 部署服务与生命周期管理
│   │   ├── exception/                # 业务异常与全局异常处理
│   │   ├── mapper/                   # MyBatis-Flex Mapper
│   │   ├── model/                    # 实体、DTO、VO、枚举
│   │   ├── service/                  # 业务服务层
│   │   └── manage/                   # COS 文件管理等
│   ├── src/main/resources/
│   │   ├── mapper/                   # MyBatis XML
│   │   ├── prompt/                   # Prompt 模板
│   │   ├── application.yaml          # 公共配置
│   │   └── application-local.yaml.example  # 本地配置示例
│   └── tmp/                          # 运行时生成产物（不提交）
│       ├── code_output/              # 生成的代码
│       └── code_deploy/              # 部署产物
│
└── cmm-ai-code-frontend/             # 前端（Vue 3 + Vite）
    ├── src/
    │   ├── api/                      # 接口定义与类型
    │   ├── components/               # 全局组件
    │   ├── config/                   # 环境变量配置
    │   ├── layouts/                  # 布局
    │   ├── router/                   # 路由
    │   ├── stores/                   # Pinia 状态
    │   ├── views/                    # 页面（首页、应用对话、管理后台、个人中心等）
    │   └── utils/                    # 工具函数
    ├── vite.config.ts
    └── package.json
```

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.9+（或使用项目自带的 `mvnw`）
- Node.js 20.19+ 或 22.12+
- MySQL 8.0+
- Redis 6.0+
- 可访问的 OpenAI 兼容模型 API（默认 DeepSeek）

### 1. 克隆项目

```bash
git clone https://github.com/AMcza/ai-code-project.git
cd ai-code-project
```

### 2. 初始化数据库

```sql
CREATE DATABASE cmm_ai_code DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

然后导入 `cmm-ai-code-backtend/sql/db.sql`：

```bash
mysql -u root -p cmm_ai_code < cmm-ai-code-backtend/sql/db.sql
```

### 3. 配置后端

进入 `cmm-ai-code-backtend/src/main/resources/`，复制配置示例并填写真实值：

```bash
cp application-local.yaml.example application-local.yaml
```

`application-local.yaml` 已被 `.gitignore` 忽略，请勿提交。至少需要配置：

- `langchain4j.open-ai.chat-model` / `streaming-chat-model`：对话与流式生成模型
- `langchain4j.open-ai.reasoning-streaming-chat-model`：Vue 项目生成模型
- `langchain4j.open-ai.routing-chat-model`：代码生成类型路由模型
- `cos.client.*`：腾讯云 COS（封面、截图上传）

数据库默认连接可在 `application.yaml` 中修改（默认 `localhost:3306/cmm_ai_code`，用户 `root`，密码 `123456`），Redis 默认连接 `127.0.0.1:6379`、数据库编号 `5`。

### 4. 启动后端

```bash
cd cmm-ai-code-backtend
./mvnw spring-boot:run
```

Windows 可使用：

```bash
mvnw.cmd spring-boot:run
```

后端启动在 <http://localhost:8123/api>，接口文档地址为 <http://localhost:8123/api/doc.html>。

### 5. 启动前端

```bash
cd cmm-ai-code-frontend
npm install
npm run dev
```

前端启动在 <http://localhost:5173>，开发环境下 `/api` 会被 Vite 代理到 `http://localhost:8123`。

如需自定义接口地址，可在前端项目根目录创建 `.env.local`：

```bash
VITE_API_BASE_URL=http://localhost:8123/api
VITE_DEPLOY_DOMAIN=http://localhost
```

## 核心实现说明

### AI 生成流程

1. 用户创建应用并填写初始 Prompt
2. 前端通过 `GET /api/app/chat/gen/code?appId=...&message=...` 发起 SSE 请求
3. 后端按 `codeGenType` 选择模型与工具，调用 LangChain4j 流式生成
4. 代码解析器解析 HTML / 多文件 / Vue 项目结果，或通过工具直接写入文件
5. 文件保存器将代码写入 `tmp/code_output/{codeGenType}_{appId}/`
6. 前端在 iframe 中预览结果，并可进一步部署或下载源码

### 流式响应格式

后端统一用 `{ "d": "<chunk>" }` 包装数据，结束时发送 `done` 事件。Vue 项目生成的工具调用消息（`tool_request` / `tool_executed`）在内层 JSON 中传递，前端会将其格式化为可读文本展示。

### 对话记忆与防循环

- 每个 `appId` 对应独立的 `MessageWindowChatMemory`，最多保留 20 条消息
- 对话记忆存储在 Redis（`RedisChatMemoryStore`），并从数据库历史记录回填
- AI 服务实例使用 Caffeine 缓存，`maximumSize=1000`、30 分钟过期
- Vue 项目工具调用限制：`maxSequentialToolsInvocations(10)`；模型调用不存在的工具时返回错误而非中断

### 用户签到

- 使用 Redisson `RBitSet` 按年份记录，key 格式：`user:signins:{year}:{userId}`
- 以当年第几天作为 bit 偏移量，天然去重
- 前端在个人中心展示年度签到日历，并将签到结果同步到顶部导航栏

### Long 类型 ID

应用使用 MyBatis-Flex 雪花算法生成 19 位 Long 型 ID。后端通过 `JsonConfig` 将 `Long` 序列化为字符串，前端接口类型中 ID 均使用 `string`，避免 JavaScript 精度丢失。

## API 概览

所有接口统一前缀为 `/api`。完整文档请启动后端后访问 Knife4j。

| 模块 | 接口示例 | 说明 |
| --- | --- | --- |
| 用户 | `POST /user/register`、`POST /user/login`、`POST /user/logout` | 注册、登录、退出 |
| 用户 | `GET /user/get/login`、`POST /user/update` | 当前用户信息、修改资料 |
| 用户 | `POST /user/add/sign_in`、`GET /user/get/sign_in?year=2026` | 签到、查询签到记录 |
| 用户 | `GET /user/statistics`、`POST /user/list/page/vo` | 用户统计、用户分页（管理员） |
| 应用 | `POST /app/add`、`POST /app/update`、`POST /app/delete` | 应用增删改 |
| 应用 | `GET /app/chat/gen/code` | 流式生成代码（SSE） |
| 应用 | `POST /app/deploy`、`GET /app/download/{appId}` | 一键部署、下载源码 |
| 应用 | `GET /app/statistics` | 应用统计（管理员） |
| 对话 | `GET /chatHistory/app/{appId}`、`POST /chatHistory/admin/list/page/vo` | 对话历史 |
| AI | `GET /ai/balance`、`GET /ai/models` | DeepSeek 余额与模型列表 |
| 静态资源 | `GET /static/{deployKey}/**` | 部署后的静态资源访问 |
| 健康检查 | `GET /health/` | 服务健康检查 |

## 数据库设计

| 表 | 说明 | 关键字段 |
| --- | --- | --- |
| `user` | 用户信息 | `id`、`userAccount`、`userPassword`、`userName`、`userAvatar`、`userRole`，逻辑删除 `isDelete` |
| `app` | 生成的应用 | `id`、`appName`、`cover`、`initPrompt`、`codeGenType`、`deployKey`、`userId` |
| `chat_history` | 对话历史 | `id`、`message`、`messageType`、`appId`、`userId`、`parentId` |

## 常见问题

**1. 前端页面空白 / 静态资源 404**

生成的 Vue 项目 `vite.config.js` 必须配置 `base: './'`，否则部署后资源路径会指向错误位置。Prompt 模板中已包含该约束。

**2. 生成过程没有输出**

检查后端日志与 AI 模型配置（`base-url`、`api-key`、模型名），并确认 Redis 可用（对话记忆与工具消息依赖 Redis）。

**3. 签到记录不生效**

确认 Redis 连接配置正确，且 `spring.data.redis.database` 与后端启动时一致。

**4. 无法启动**

确认 MySQL 已创建 `cmm_ai_code` 数据库并导入 `sql/db.sql`，JDK 版本为 21，Redis 已启动。

## 构建部署

```bash
# 后端
cd cmm-ai-code-backtend
./mvnw clean package -DskipTests

# 前端
cd cmm-ai-code-frontend
npm run build
```

后端产物位于 `cmm-ai-code-backtend/target/`，前端产物位于 `cmm-ai-code-frontend/dist/`。

## 贡献

欢迎提交 Issue 和 Pull Request。提交前请确保：

- 不提交 `application-local.yaml`、API Key、数据库密码等敏感信息
- 不提交 `tmp/` 下的运行产物与 IDE 配置
- 前端改动通过 `npm run type-check` 与 `npm run build`

## 许可证

本项目用于学习与交流，暂未声明开源许可证。如需使用、分发或商用，请先联系作者。
