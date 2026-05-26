# DailyFlow

日报/周报智能助手 — 极简输入，结构化输出。

## 功能（MVP）

- 角色模板：研发 / 产品 / 运营
- 关键词录入 + 快捷短语
- 规则润色引擎（Phase 1）
- 一键复制 Markdown
- Excel 批量：导入模板 → 按行生成 → 回填「生成内容」列并导出
- LLM 状态自检、匿名历史记录、埋点、Git/Jira/飞书集成、语音转关键词、PDF 导出

## 快速开始

### 环境要求

- JDK 17
- Maven 3.9+（或使用项目自带的 `./mvnw` / `mvnw.cmd`）
- Node.js 20+（前端）

### 启动后端

```bash
./mvnw -pl dailyflow-boot spring-boot:run
# Windows: mvnw.cmd -pl dailyflow-boot spring-boot:run
```

默认使用 H2 文件库（`./data/dailyflow`）。使用 PostgreSQL 时：

```bash
docker compose up postgres -d
./mvnw -pl dailyflow-boot spring-boot:run -Dspring-boot.run.profiles=postgres
```

API：http://localhost:8080  
Swagger：http://localhost:8080/swagger-ui.html

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端：http://localhost:5173

### LLM（小米 MiMo）

密钥与模型在 [`dailyflow-boot/src/main/resources/application.yml`](dailyflow-boot/src/main/resources/application.yml) 中配置，启动即可用。

```bash
mvn -pl dailyflow-boot spring-boot:run
```

前端生成时将 `engine` 设为 `HYBRID` 或 `LLM`；仅用规则引擎时选 `RULE`，或将 `dailyflow.ai.enabled` 设为 `false`。

## 项目结构

```
dailyflow-core/      # 领域模型
dailyflow-engine/    # 规则引擎 + 词库/模板
dailyflow-api/       # DTO
dailyflow-ai/        # Spring AI（OpenAI 兼容 / 小米 MiMo）
dailyflow-boot/      # 应用入口
frontend/            # React + Vite
docs/                # 技术文档
```

详见 [docs/tech-architecture.md](docs/tech-architecture.md)、[product.md](product.md)、[docs/ROADMAP.md](docs/ROADMAP.md)。

## Docker Compose

```bash
docker compose up --build
```

- 后端：http://localhost:8080
- 前端：http://localhost:3000
