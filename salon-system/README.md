# 时尚美发沙龙在线预约与发型师作品展示系统

基于 Spring Boot 3 + Vue 3 的前后端分离美发沙龙预约系统，支持顾客在线预约、发型师作品展示、全文检索、AI 智能推荐与 WebSocket 实时推送。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.2.5（Java 17） |
| ORM | MyBatis-Plus 3.5.5 |
| 数据库 | MySQL 8.0+ |
| 缓存 | Redis |
| 搜索引擎 | Elasticsearch 8.x |
| 实时通信 | Spring WebSocket |
| 认证 | JWT（jjwt 0.12.5） |
| 接口文档 | Knife4j 4.4.0（Swagger OpenAPI 3） |
| 工具库 | Hutool 5.8.27、Druid 连接池、BCrypt |

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Elasticsearch 8.x（需安装 IK 分词器）

## 快速启动

### 1. 初始化数据库

```bash
# 登录 MySQL 后执行
source sql/schema.sql;   -- 建库建表
source sql/data.sql;     -- 导入种子数据
```

### 2. 启动 Redis

```bash
redis-server
```

### 3. 启动 Elasticsearch（需安装 IK 分词器）

```bash
# 安装 IK 分词器（版本需与 ES 一致）
elasticsearch-plugin install https://release.infinilabs.com/analysis-ik/stable/elasticsearch-analysis-ik-8.13.4.zip

# 启动 ES
elasticsearch
```

> 默认 ES 地址为 `http://localhost:9200`，首次启动会自动创建 `stylist_index` 与 `portfolio_index` 索引。

### 4. 修改配置（按需）

配置文件：`src/main/resources/application.yml`

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `server.port` | 8080 | 服务端口 |
| `server.servlet.context-path` | /api | 接口前缀 |
| `spring.datasource` | root/root @ localhost:3306/salon_db | MySQL 连接 |
| `spring.data.redis` | localhost:6379 | Redis 连接 |
| `spring.elasticsearch.uris` | http://localhost:9200 | ES 连接 |

### 5. 运行项目

```bash
mvn spring-boot:run
```

启动成功后访问：

- 接口文档（Knife4j）：http://localhost:8080/api/doc.html
- 静态图片资源：http://localhost:8080/api/images/stylist/kevin.jpg

## 测试账号

所有账号密码均为 **`123456`**。

| 角色 | 用户名 | 说明 |
|------|--------|------|
| 管理员 | admin | 后台管理 |
| 发型师 | kevin / luna / mia / jack | 对应 4 位发型师 |
| 顾客 | alice / bob / carol | 普通顾客 |

## 核心功能模块

| 模块 | 接口前缀 | 说明 |
|------|----------|------|
| 认证 | `/auth/**` | 注册、登录、JWT 鉴权 |
| 发型师 | `/stylists/**` | 发型师列表、详情 |
| 服务 | `/services/**`、`/categories/**` | 服务分类与项目 |
| 作品 | `/portfolios/**` | 作品展示、点赞、上传 |
| 预约 | `/appointments/**` | 创建/支付/取消/完成预约（Redis 分布式锁防超卖） |
| 排期 | `/schedules/**` | 发型师档期管理 |
| 评价 | `/reviews/**` | 提交评价、发型师回复 |
| 搜索 | `/search/**` | Elasticsearch 全文检索（发型师 + 作品） |
| 推荐 | `/recommend/**` | 基于用户画像的混合推荐 |
| WebSocket | `/ws` | 实时消息推送（预约状态变更等） |

## 项目结构

```
src/main/java/com/salon/
├── common/            # 公共组件（统一响应、异常、JWT、Redis、拦截器、配置）
└── modules/
    ├── user/          # 用户认证
    ├── stylist/       # 发型师
    ├── service/       # 服务分类与项目
    ├── portfolio/     # 作品展示
    ├── appointment/   # 预约订单（分布式锁）
    ├── schedule/      # 排期
    ├── review/        # 评价
    ├── search/        # ES 全文检索
    ├── recommend/     # AI 智能推荐
    └── websocket/     # 实时推送
```

## 关键设计

- **分布式锁防超卖**：预约时使用 `lock:appointment:{stylistId}:{yyyyMMddHHmm}` 作为锁 key，10 秒过期，避免同一时段被重复预约。
- **JWT 鉴权**：登录后返回 Token，前端在请求头携带 `Authorization: Bearer <token>`，拦截器解析后存入 `UserContext`（ThreadLocal）。
- **用户画像推荐**：基于用户浏览/点赞行为构建 Redis Hash 画像，结合标签匹配与热度加权进行混合推荐，并通过 Redis Set 去重。
- **逻辑删除**：MyBatis-Plus 全局逻辑删除字段 `deleted`（0 未删 / 1 已删）。
