# AI智能助手系统

## 🌟 项目简介

AI智能助手系统是一款基于**Spring AI**和**MCP RAG**技术栈打造的智能交互平台，提供自然语言聊天、文档智能处理、任务管理等核心功能。系统采用前后端分离架构，通过**MCP协议**实现多种大模型的标准化集成，结合**RAG技术**实现文档与大模型的智能交互，支持本地和云端模型部署，为用户提供高效、智能的AI服务体验。

## 🎯 核心功能

### 🤖 智能聊天
- 支持多轮对话，上下文记忆
- 流式响应，实时反馈
- 支持多种AI模型切换
- 对话历史持久化存储
- 任务创建和查看

### 📚 文档处理
- 支持多种格式文档上传（Word/Excel/PDF等）
- 基于**Spring AI Tika**实现智能文档解析
- **RAG技术**核心实现：文档内容 → 嵌入模型生成向量 → 存储到Chroma向量数据库
- 智能检索：用户查询 → 向量相似度匹配 → 相关文档片段提取 → 大模型生成回答
- 支持大模型与文档内容深度交互，实现基于文档的精准问答

### 📝 任务管理
- 任务创建、执行和跟踪
- 任务状态实时更新
- 定时任务支持
- 邮件通知提醒

### 🔐 安全认证
- 用户注册、登录
- JWT令牌认证
- 权限管理

## 🛠️ 技术栈

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 3.5.24 | 现代化前端框架 |
| Vue Router | 4.6.4 | 路由管理 |
| Vite | 5.0.0 | 快速构建工具 |

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.3.3 | Java后端框架 |
| **Spring AI** | 1.0.0-M6 | **AI能力集成核心框架**，提供统一的AI模型调用接口，支持聊天、嵌入、向量存储等功能 |
| MyBatis-Plus | 3.5.10 | ORM框架 |
| Spring Security | 6.3.3 | 安全框架 |
| JWT | 0.11.5 | 认证令牌 |
| MySQL | 8.3.0 | 关系型数据库 |
| Spring WebFlux | 6.1.12 | 响应式编程，支持AI流式响应 |
| Quartz | 2.3.2 | 定时任务 |

### AI核心技术
| 技术 | 说明 |
|------|------|
| **MCP (Model Context Protocol)** | 模型上下文协议，用于不同AI模型之间的标准化通信，支持模型切换和扩展 |
| **RAG (Retrieval-Augmented Generation)** | 检索增强生成，结合向量数据库实现文档内容与大模型的智能交互 |
| **向量数据库 (Chroma)** | 用于存储文档嵌入向量，实现高效的相似度检索 |

### AI模型支持
| 模型类型 | 支持平台 | 说明 |
|----------|----------|------|
| 云端模型 | OpenAI API | 通过阿里云DashScope兼容调用，支持GPT系列模型 |
| 本地模型 | Ollama | 本地部署的开源大模型，支持Llama、Gemma等模型 |
| 嵌入模型 | Ollama/OpenAI | 用于将文本转换为向量表示，支持embeddinggemma、text-embedding-ada-002等 |
| 向量存储 | Chroma | 用于文档向量存储和检索，支持高效的相似度匹配 |

## 📁 项目结构

```
aiassiant_project/
├── aiassiant_front/       # 前端应用
│   ├── src/
│   │   ├── components/    # Vue组件
│   │   ├── views/         # 页面视图
│   │   ├── router/        # 路由配置
│   │   ├── App.vue        # 根组件
│   │   └── main.js        # 入口文件
│   └── package.json       # 前端依赖
└── aiassistant/           # 后端应用
    ├── src/main/
    │   ├── java/          # Java源码
    │   │   └── com/it/aiassistant/
    │   │       ├── config/     # 配置类
    │   │       ├── controller/ # 控制器
    │   │       ├── service/    # 服务层
    │   │       ├── mapper/     # 数据访问层
    │   │       └── entity/     # 实体类
    │   └── resources/     # 资源文件
    │       └── application.yml # 配置文件
    └── pom.xml            # Maven依赖
```

## 🚀 快速开始

### 前端部署

```bash
# 进入前端目录
cd aiassiant_front

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

### 后端部署

```bash
# 进入后端目录
cd aiassistant

# 编译打包
mvn clean package

# 运行应用
java -jar target/aiassistant-0.0.1-SNAPSHOT.jar
```

## 🔧 配置说明

### 核心配置项

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| 数据库连接 | MySQL数据库配置 | 192.168.150.101:3306/rag |
| OpenAI API | 云端大模型配置，阿里百炼平台 | 通过阿里云DashScope |
| Ollama配置 | 本地大模型配置，主要用于embedding模型 | http://localhost:11434 |
| Chroma配置 | 向量数据库配置（RAG核心组件），采用的是chroma:0.4.24版本 | http://192.168.150.101:8000 |

### 模型切换

在`application.yml`中可以轻松切换AI模型：

```yaml
spring:
  ai:
    openai:
      chat:
        enabled: true  # 启用OpenAI模型
    ollama:
      chat:
        enabled: false # 禁用Ollama模型
```

### MCP配置

MCP（Model Context Protocol）配置文件位于`resources/mcp-servers-config.json`，用于配置外部MCP服务器：

```json
{
  "mcpServers": {
    "amap-maps": {
      "command": "npx.cmd",
      "args": ["-y", "@amap/amap-maps-mcp-server"],
      "env": {
        "AMAP_MAPS_API_KEY": "your-api-key"
      }
    }
  }
}
```

### RAG相关配置

在`application.yml`中配置RAG相关组件：

```yaml
spring:
  ai:
    # 嵌入模型配置（RAG核心组件）
    ollama:
      embedding:
        model: embeddinggemma  # 本地嵌入模型
        enabled: true
    
    # 向量数据库配置（RAG核心组件）
    vectorstore:
      chroma:
        tenant-name: default_tenant
        database-name: default_database
        client:
          host: http://192.168.150.101
          port: 8000
        store:
          collection-name: SpringAiCollection
```

## 🎨 系统特点

### 🔄 多模型支持
- 基于**MCP协议**实现模型标准化接入
- 无缝切换云端和本地模型
- 支持多种模型并行使用
- 灵活扩展新模型

### 📊 智能文档处理
- 基于**Spring AI Tika**支持10+种文档格式解析
- **RAG技术**实现文档内容与大模型的智能融合
- 文档内容智能提取与向量化
- 基于向量检索的精准问答

### 💬 流畅的聊天体验
- 基于**Spring WebFlux**实现流式响应，实时反馈
- 上下文记忆，多轮对话
- 对话历史持久化

### 📋 高效任务管理
- 可视化任务流程
- 定时任务自动执行
- 邮件通知提醒

### 🔒 安全可靠
- JWT认证机制
- 权限精细控制
- 数据加密存储

### 🛠️ 技术优势
- **Spring AI**提供统一的AI模型调用接口，简化开发
- **MCP协议**实现模型生态的开放与扩展
- **RAG技术**解决大模型知识时效性和准确性问题
- 模块化设计，便于功能扩展和定制化开发

## 🛡️ 安全设计

- **认证授权**：基于JWT的无状态认证，支持权限分级
- **数据安全**：敏感数据加密存储，传输过程HTTPS加密
- **接口防护**：接口限流、防SQL注入、XSS防护
- **日志审计**：完整的操作日志记录，便于追溯

## 📈 应用场景

### 企业办公
- 智能客服：自动回复员工问题
- 文档助手：快速检索和总结企业文档
- 会议纪要：自动生成会议记录

### 个人使用
- 学习助手：解答问题，提供学习资源
- 生活助手：日程管理，提醒服务
- 创意助手：生成文案，提供灵感

### 开发辅助
- 代码生成：根据需求生成代码片段
- 技术文档：自动生成API文档
- 调试助手：帮助定位和解决问题

## 🔮 未来规划

- [ ] 支持更多AI模型集成
- [ ] 优化前端UI/UX设计
- [ ] 增加语音交互功能
- [ ] 支持多语言
- [ ] 提供移动端应用
- [ ] 增强文档处理能力
- [ ] 优化向量检索算法

## 🤝 贡献指南

欢迎各位开发者参与贡献！

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

---

**AI智能助手系统** - 让AI触手可及，让工作更高效！ 🚀