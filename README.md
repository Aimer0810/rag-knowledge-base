# RAG 智能知识库系统

基于 **LangChain4j + 通义千问 + PGVector** 的自研 RAG 知识库问答系统。支持多知识库管理、文档上传/在线抓取、向量检索、AI 流式问答，一键 Docker Compose 部署。

## 技术栈

| 层 | 技术 |
|---|------|
| 后端框架 | Java 17, Spring Boot 3.2.5, Spring Security, JPA |
| RAG 引擎 | LangChain4j 0.36.2 |
| LLM | 通义千问 Qwen-Max (DashScope API) |
| Embedding | text-embedding-v2 (1536 维) |
| 向量存储 | PGVector (PostgreSQL 16 + pgvector 扩展) |
| 业务存储 | MySQL 8.0 |
| 文档解析 | Apache Tika |
| 前端 | Vue 3 + TypeScript + Element Plus + Pinia + Vite |
| 部署 | Docker Compose (4 个服务) |

## 架构

```
┌─────────────────────────────────────────────┐
│               浏览器 (localhost:3001)         │
│              Vue 3 + Element Plus            │
└──────────────────┬──────────────────────────┘
                   │ /api/*
            ┌──────▼──────────┐
            │   Nginx (rag-web)│
            └──────┬──────────┘
                   │ proxy_pass
        ┌──────────▼──────────────┐
        │  Spring Boot (rag-server)│
        │  REST API + SSE 流式返回  │
        └──┬──────────────┬───────┘
           │              │
    ┌──────▼──────┐  ┌───▼───────────┐
    │   MySQL 8.0  │  │   PGVector    │
    │  业务数据     │  │  向量检索      │
    │  · 用户       │  │  · 文档分块    │
    │  · 知识库     │  │  · 嵌入向量    │
    │  · 对话记录   │  │  · 相似度搜索  │
    └─────────────┘  └───────────────┘
           │              │
           └──────┬───────┘
                  │
        ┌─────────▼──────────┐
        │   DashScope API     │
        │   · Qwen-Max (生成)  │
        │   · text-embedding  │
        └────────────────────┘
```

## RAG 流程

```
上传文档 (TXT/PDF/MD/DOCX...)
  → Apache Tika 解析为纯文本
  → 段落分割 (500 字/50 重叠)
  → text-embedding-v2 向量化 (1536 维)
  → 存入 PGVector

用户提问
  → text-embedding-v2 向量化
  → PGVector 余弦相似度检索 (Top 5, 最低 0.5 分)
  → 拼接上下文 Prompt
  → Qwen-Max 流式生成答案
  → SSE 推送到前端 + 标注引用来源
```

## 功能

- **知识库管理** — 创建/编辑/删除知识库，多知识库隔离
- **文档上传** — 支持 TXT/PDF/MD/DOCX/XLSX/CSV/HTML/JSON，最大 50MB
- **在线引用** — 输入 URL 自动抓取网页内容入库
- **文档预览** — 点击文件名直接查看文档文本内容
- **多知识库问答** — 可选择 1 个或多个知识库限定检索范围
- **流式返回** — SSE 实时推送答案，支持中断
- **引用来源** — 每个答案标注引用的文档名和相关度评分
- **对话管理** — 自动保存/恢复对话，支持搜索和删除
- **Markdown 渲染** — 支持代码块、表格等
- **分页** — 文档列表和对话列表分页加载
- **账号管理** — 注册/登录/修改密码

## 快速开始

### 前提

- Docker 20.10+ & Docker Compose 2.x
- 通义千问 API Key ([免费注册](https://dashscope.aliyun.com))

### 1. 获取 API Key

访问 [DashScope 控制台](https://dashscope.aliyun.com) → API-KEY 管理 → 创建 API Key。

### 2. 配置环境变量

```bash
cp .env.example .env
```

编辑 `.env`，填入你的 API Key:

```env
DASHSCOPE_API_KEY=sk-your-api-key-here
```

其它有默认值，一般不需要改。

### 3. 构建并启动

```bash
# 1. 编译 Java 后端 (需要 Maven + JDK 17)
mvn clean package -DskipTests

# 2. 一键启动全部服务
docker compose up -d

# 3. 打开浏览器
# http://localhost:3001
```

### 4. 使用

1. 注册账号 → 登录
2. 创建知识库 → 上传文档或粘贴 URL
3. 进入「智能问答」→ 选择知识库 → 提问

## 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| 前端 | `localhost:3001` | Vue 3 SPA |
| 后端 API | `localhost:8088` | Spring Boot REST |
| MySQL | `localhost:3307` | 业务数据库 |
| PGVector | `localhost:5433` | 向量数据库 |

## 项目结构

```
rag-knowledge-base/
├── rag-common/             # 公共模块 (ApiResponse, 异常, 错误码)
├── rag-client/             # RAG 引擎 (LangChain4j 配置, 文档处理, 问答)
│   └── src/main/java/com/rag/client/
│       ├── config/RAGConfig.java         # LLM + Embedding + PGVector 配置
│       ├── RagDocumentService.java       # 文档解析/分块/向量化/入库
│       └── RagChatService.java           # RAG 检索 + 问答
├── rag-server/             # 业务服务
│   └── src/main/java/com/rag/server/
│       ├── controller/     # REST API
│       ├── service/        # 业务逻辑
│       ├── model/entity/   # JPA 实体
│       └── repository/     # Spring Data JPA
├── rag-web/                # Vue 3 前端
│   └── src/
│       ├── api/            # API 调用 + SSE
│       ├── components/     # 组件
│       ├── views/          # 页面
│       ├── stores/         # Pinia 状态管理
│       └── router/         # Vue Router
├── docker-compose.yml      # 4 服务编排
├── Dockerfile.server       # Java 后端镜像
└── .env.example            # 环境变量模板
```

## 效果截图

> *截图占位 — 使用 `Ctrl+M` 截图后替换下方链接*

<!--
| 页面 | 截图 |
|------|------|
| 知识库列表 | ![](screenshots/knowledge-bases.png) |
| 文档管理 | ![](screenshots/documents.png) |
| 智能问答 | ![](screenshots/chat.png) |
| 引用来源 | ![](screenshots/citations.png) |
| 在线引用 | ![](screenshots/url-import.png) |
-->

## FAQ

**Q: 为什么问答选知识库后搜不到内容？**

选知识库后只检索该知识库内的文档。如果文档是更新前上传的，不选知识库即可搜到全部。

**Q: 如何查看向量数据？**

```bash
docker exec rag-pgvector-1 psql -U raguser -d rag_vectors \
  -c "SELECT count(*) FROM rag_embeddings;"
```

**Q: 如何重置数据库？**

```bash
docker compose down -v   # 删除所有数据卷
docker compose up -d     # 重新创建
```

## License

MIT
