# DailyFlow 技术架构

## 模块结构

| 模块 | 职责 |
|------|------|
| `dailyflow-core` | 领域枚举与 `GenerationRequest` / `GenerationResult` |
| `dailyflow-engine` | 规则引擎、YAML 词库、Markdown 模板 |
| `dailyflow-api` | REST DTO |
| `dailyflow-ai` | Spring AI `ChatClient` + OpenAI 兼容 API（小米 MiMo） |
| `dailyflow-boot` | Spring Boot 启动、Controller、编排服务 |

## API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/roles` | 角色列表 |
| GET | `/api/v1/templates?role=RD&type=DAILY` | 模板与快捷短语 |
| POST | `/api/v1/reports/generate` | 生成汇报 |
| POST | `/api/v1/reports/regenerate` | 重新生成 |
| GET | `/api/v1/reports/excel/template` | 下载 Excel 批量模板 |
| POST | `/api/v1/reports/excel/batch` | 上传 Excel，批量生成并下载回填文件 |

### 生成请求示例

```json
{
  "role": "RD",
  "reportType": "DAILY",
  "keywords": ["修复支付bug", "联调订单接口"],
  "tone": "OBJECTIVE",
  "busyLevel": 80,
  "style": "NEUTRAL",
  "engine": "RULE"
}
```

`engine` 可选值：`RULE` | `LLM` | `HYBRID`（Phase 2，需启用 AI）。

## 规则引擎

1. 按 `role` 加载 `lexicon/{role}.yaml` 做口语 → 书面语替换。
2. 按 `role × reportType` 选择 Markdown 模板。
3. 关键词拆分为「今日完成 / 进行中」列表，语气由 `tone` 与 `busyLevel` 调节。

## Phase 2：大模型接入（Spring AI + 小米 MiMo）

使用 **Spring AI 官方** `OpenAiApi` / `OpenAiChatModel` / `ChatClient`（见 `SpringAiConfiguration`），对接 MiMo OpenAI 兼容端点。

配置项（`application.yml`）：

- `spring.ai.openai.api-key`：MiMo API Key
- `spring.ai.openai.base-url`：`https://api.xiaomimimo.com`（勿带 `/v1` 重复路径）
- `spring.ai.openai.chat.completions-path`：`/v1/chat/completions`
- `spring.ai.openai.chat.options.model`：如 `mimo-v2.5-pro`

`dailyflow.ai.enabled=true` 时，请求 `engine=LLM|HYBRID` 会调用 LLM；失败则降级规则引擎。

**降级链：** LLM 不可用或调用失败 → 自动回退 `TemplateRuleEngine` 输出。

**HYBRID 模式：** 规则引擎生成骨架 → `ChatClientPolishLlmAdapter` 润色 → 返回 `engineUsed=HYBRID`。

## 本地启动

```bash
# 后端
mvn -pl dailyflow-boot spring-boot:run

# 前端
cd frontend && npm install && npm run dev
```

## Docker

```bash
docker compose up --build
```
