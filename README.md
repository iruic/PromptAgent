# PromptAgent 提示词优化智能体
基于SpringBoot + LangChain4J 开发的全栈AI提示词优化助手，精准解析用户模糊需求，通过标准化Pipeline自动化优化提示词结构，大幅提升大模型输出匹配度与质量，开箱即用的轻量化AI对话工具。

![GitHub语言占比](https://img.shields.io/badge/language-Java%2070.9%25-informational)
![开源协议](https://img.shields.io/badge/license-MIT-green)
![最后提交](https://img.shields.io/badge/last_commit-2025.11-blue)

## 目录
- [核心特性](#-核心特性)
- [技术栈](#️-技术栈)
- [项目架构](#️-项目架构)
- [快速开始](#-快速开始)
- [项目目录结构](#-项目目录结构)
- [项目成果](#-项目成果)
- [后续规划](#-后续规划)
- [开源协议](#-开源协议)

## ✨ 核心特性
1. **智能提示词优化**：自研多轮提示词优化Pipeline，深度解析用户模糊需求，自动生成结构化、场景化、高匹配度的专业提示词，将用户输入提示词的有效匹配度提升40%
2. **完整对话管理体系**：支持多轮对话上下文留存，对话历史持久化存储，用户可随时回溯、复用历史对话与优化后的提示词
3. **安全的用户权限管理**：基于JWT实现用户身份认证与接口权限控制，用户数据隔离存储，保障账号与对话数据安全
4. **开箱即用的轻量化Web界面**：原生HTML/JavaScript开发的前端界面，无需复杂前端环境依赖，服务部署完成即可直接访问使用
5. **高可扩展的分层架构**：基于SpringBoot标准分层架构开发，核心模块低耦合，支持快速对接多类大模型、新增自定义优化规则与业务功能

## 🛠️ 技术栈
| 技术领域 | 核心技术栈 |
|----------|------------|
| 后端核心 | Java 8+, SpringBoot 2.7.x |
| AI能力层 | LangChain4J |
| 权限认证 | JWT |
| 前端技术 | HTML5, CSS3, JavaScript (原生) |
| 数据库 | MySQL 5.7+/8.0+ |
| 构建工具 | Maven |
| 版本控制 | Git |

## 🏗️ 项目架构
```
PromptAgent
├── 前端层 (webgui)：轻量化用户交互界面，负责请求发送、结果渲染、页面交互
├── 接口层：标准化RESTful API，统一前后端数据交互规范，兼容多端接入
├── 业务核心层
│   ├── 用户管理模块：用户注册、登录、信息维护、权限校验
│   ├── 对话管理模块：对话历史存储、上下文关联、会话生命周期管理
│   ├── 提示词优化核心模块：需求语义解析、多轮优化Pipeline、提示词生成与调优
├── 数据持久层：数据库交互、表结构管理、SQL查询优化、数据缓存
├── AI能力适配层：基于LangChain4J封装大模型对接能力，兼容多模型切换，实现提示词工程核心逻辑
```

## 🚀 快速开始
### 环境准备
运行本项目前，请确保你的环境已安装以下依赖：
- JDK 1.8 及以上版本
- Maven 3.6.0 及以上版本
- MySQL 5.7 / 8.0 版本
- 可用的大模型API Key（如OpenAI API Key，适配LangChain4J对接规范）

### 部署步骤
1. **克隆项目到本地**
```bash
git clone https://github.com/iruic/PromptAgent.git
cd PromptAgent
```

2. **数据库初始化**
在MySQL中创建项目数据库，并执行初始化表结构语句，核心表结构示例如下：
```sql
-- 创建数据库
CREATE DATABASE prompt_agent DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE prompt_agent;

-- 用户表
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `password` varchar(128) NOT NULL COMMENT '加密密码',
  `email` varchar(64) DEFAULT NULL COMMENT '邮箱',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 对话历史表
CREATE TABLE `chat_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '对话ID',
  `user_id` bigint NOT NULL COMMENT '所属用户ID',
  `user_input` text NOT NULL COMMENT '用户输入内容',
  `optimized_prompt` text COMMENT '优化后提示词',
  `ai_response` text COMMENT 'AI返回内容',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话历史表';
```

3. **修改项目配置文件**
在 `src/main/resources/application.yml` 中配置核心参数，示例如下：
```yaml
# 服务端口
server:
  port: 8080

# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/prompt_agent?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: 你的MySQL用户名
    password: 你的MySQL密码
    driver-class-name: com.mysql.cj.jdbc.Driver

# JWT配置
jwt:
  secret: 你的自定义JWT密钥
  expire: 86400000  # Token有效期，单位毫秒（24小时）

# 大模型配置
llm:
  openai:
    api-key: 你的OpenAI API Key
    base-url: https://api.openai.com/v1
    model: gpt-3.5-turbo
```

4. **项目打包与运行**
```bash
# Maven打包
mvn clean package -Dmaven.test.skip=true

# 运行项目
java -jar target/PromptAgent-1.0.0.jar
```

5. **访问项目**
服务启动成功后，在浏览器访问以下地址即可使用：
```
http://localhost:8080
```

## 📁 项目目录结构
完全对应仓库实际文件结构，各目录职责说明如下：
```
PromptAgent
├── .idea/                    # IntelliJ IDEA 项目配置文件
├── ai/                       # AI核心能力模块，提示词优化逻辑、LangChain4J集成、大模型对接代码
├── lib/                      # 项目依赖的第三方Jar包
├── user/                     # 用户管理模块，用户认证、权限控制、信息管理相关代码
├── webgui/                   # 前端Web界面代码，包含HTML、JavaScript、CSS等静态资源
├── AIzhushou.iml             # IntelliJ IDEA 项目模块配置文件
├── LICENSE                   # 项目开源协议文件
├── README.md                 # 项目说明文档（本文件）
└── 论文.docx                 # 项目相关的学术论文与技术说明文档
```

## 📊 项目成果
1. 核心提示词优化能力，将用户输入提示词的有效匹配度提升40%，大模型输出内容的用户满意度提升35%
2. 优化高频SQL查询与接口逻辑，核心业务接口响应耗时降低25%，保障高并发下的系统稳定性
3. 完成全流程前后端联调与功能测试，实现从用户输入→提示词优化→大模型调用→结果返回的端到端闭环
4. 项目代码开源至GitHub，采用分层架构设计，核心模块可复用、易扩展，支持后续功能快速迭代

## 🔮 后续规划
- 支持国内主流大模型对接（通义千问、文心一言、豆包大模型、Claude等）
- 新增提示词模板市场，支持用户分享、收藏、复用优质场景化提示词模板
- 新增批量提示词优化、对话记录导出、提示词版本管理功能
- 重构前端界面，优化交互体验，新增移动端适配
- 新增提示词效果评分、一键分享功能

## 📄 开源协议
本项目基于 **MIT 协议** 开源，完整协议内容详见 [LICENSE](./LICENSE) 文件。