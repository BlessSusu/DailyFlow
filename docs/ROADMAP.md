# DailyFlow 后续开发规划

> 更新日期：2026-05-26  
> 当前基线：MVP（单条生成 + Excel 批量）+ Spring AI（小米 MiMo）已落地

## 一、当前已完成

| 模块 | 能力 |
|------|------|
| 规则引擎 | RD/PM/Ops × 日报/周报模板、词库润色 |
| LLM | Spring AI + MiMo，RULE / LLM / HYBRID，失败降级规则引擎 |
| 单条录入 | 关键词、语气、风格、Markdown 预览、复制/导出 |
| Excel 批量 | 模板下载、按行生成、回填「生成内容」列并导出 |
| 基础设施 | Docker Compose、Swagger、Actuator |

---

## 二、规划总览

```mermaid
flowchart TB
  subgraph done [已完成]
    MVP[MVP单条+规则引擎]
    Excel[Excel批量]
    LLM[Spring_AI_MiMo]
  end
  subgraph p1 [Phase_1.5 体验加固 2周]
    UX[生成进度与错误提示]
    Excel2[Excel预览与失败行标注]
    Metrics[埋点上报后端]
  end
  subgraph p2 [Phase_2 智能增强 3-4周]
    LLM2[LLM质量与Prompt迭代]
    History[可选登录与历史记录]
    Voice[语音转关键词]
  end
  subgraph p3 [Phase_3 工作流 1-2月]
    Feishu[飞书机器人]
    Git[GitLab/Git提交摘要]
    Jira[Jira任务同步]
  end
  MVP --> Excel
  MVP --> LLM
  Excel --> p1
  LLM --> p2
  p1 --> p2
  p2 --> p3
```

---

## 三、Phase 1.5 — 体验加固（建议优先，约 1–2 周）

目标：在不改架构的前提下，提高「能稳定用完」的比例。

| 优先级 | 功能 | 说明 | 工作量 |
|--------|------|------|--------|
| P0 | Excel 处理结果预览 | 上传后展示成功/失败行数，失败行写入「备注」列原因 | 2d |
| P0 | LLM 可用性自检 | 启动时或设置页检测 `MIMO_API_KEY`，前端提示 LLM 是否可用 | 1d |
| P1 | 忙碌度滑块恢复 | 单条页恢复 busyLevel 控件（后端已支持） | 0.5d |
| P1 | 批量异步任务 | Excel 行数 >20 时改为异步 Job + 轮询下载，避免 HTTP 超时 | 3d |
| P1 | 埋点持久化 | 前端事件 POST 到后端（无登录先落文件/内存统计） | 2d |
| P2 | 词库/模板热更新 | 词库 YAML 外置 configmap 或管理 API | 2d |

**验收：** Excel 100 行 P95 处理完成 &lt; 60s；LLM 失败有明确错误信息；复制转化率可统计。

---

## 四、Phase 2 — 智能增强（约 3–4 周）

目标：提升生成质量与复用效率，适度引入账号（可选）。

| 优先级 | 功能 | 说明 | 工作量 |
|--------|------|------|--------|
| P0 | Prompt / 词库 A/B | 对比 RULE vs HYBRID 复制转化率，迭代 System Prompt | 持续 |
| P0 | 历史生成记录 | PostgreSQL：用户匿名 ID + 生成快照，支持「复用上次」 | 5d |
| P1 | 简单登录 | 邮箱 magic link 或企业 SSO（二选一），关联历史 | 5d |
| P1 | 个人语气偏好 | 记住常用语气/风格，写入 ChatMemory 或用户配置 | 3d |
| P1 | 语音输入 | 接入 MiMo/通义 ASR，转关键词后走现有流水线 | 4d |
| P2 | 多模型切换 | 配置支持 DashScope / DeepSeek 等 OpenAI 兼容端点 | 2d |
| P2 | 导出 Word/PDF | 除 Excel/Markdown 外，支持汇报常用格式 | 3d |

**技术要点：**

- 数据库：PostgreSQL + Flyway
- 缓存：Redis 缓存相同关键词+参数的 LLM 结果（降本）
- 仍保留规则引擎作为默认与降级路径

---

## 五、Phase 3 — 工作流集成（约 1–2 月，按平台拆分）

目标：从「手填关键词」升级为「自动拉取事实 + 人工确认」。

| 优先级 | 功能 | 说明 | 工作量 |
|--------|------|------|--------|
| P1 | 飞书 | OAuth + 读取当日日程/群消息摘要（需企业应用审核） | 2–3w |
| P1 | GitLab / GitHub | 按用户 Token 拉取当日 Commit/MR 标题生成关键词 | 1–2w |
| P2 | Jira / 禅道 | 同步当日 Issue 状态变更 | 2w |
| P2 | 定时提醒 | 每日 17:30 飞书/邮件提醒写日报 | 1w |
| P3 | IM 一键发送 | 飞书消息卡片发送（需 bot 权限） | 2w |

**前置条件：** Phase 2 账号体系、密钥托管、企业合规说明。

---

## 六、技术债务与工程化

| 项 | 建议 |
|----|------|
| Maven Wrapper | 添加 `mvnw`，统一构建环境 |
| CI | GitHub Actions：`mvn test` + 前端 `npm run build` |
| 测试 | Excel 黄金文件测试；`ReportGenerationService` 集成测试 |
| 安全 | API Key 仅环境变量；生产 CORS 白名单 |
| 观测 | Micrometer：生成耗时、LLM Token、Excel 行数 |
| 部署 | 单机 Docker → 可选 K8s + 静态前端 CDN |

---

## 七、建议迭代节奏（Sprint）

| Sprint | 周期 | 交付 |
|--------|------|------|
| S1 | 第 1–2 周 | Phase 1.5：Excel 失败行、LLM 自检、busyLevel UI |
| S2 | 第 3–4 周 | 异步 Excel 批量 + 埋点 API |
| S3 | 第 5–7 周 | PostgreSQL 历史记录 + Prompt 迭代 |
| S4 | 第 8–10 周 | 可选登录 + 语音输入 MVP |
| S5+ | 按需 | Git 摘要 或 飞书 单独立项 |

---

## 八、成功指标（延续 product.md）

| 阶段 | 核心指标 |
|------|----------|
| 1.5 | Excel 批量完成率 &gt; 95%；错误行可定位 |
| 2 | 复制转化率 &gt; 65%；HYBRID 再生成率 &lt; 25% |
| 3 | 自动草稿采纳率（用户确认发送 / 自动生成）&gt; 40% |

---

## 九、相关文档

- [product.md](../product.md) — 产品定义与 MVP 边界
- [tech-architecture.md](./tech-architecture.md) — 技术架构与 API
