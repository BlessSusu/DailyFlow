import { useCallback, useEffect, useMemo, useState } from 'react';
import ReactMarkdown from 'react-markdown';
import {
  generateReport,
  listRoles,
  listTemplates,
  regenerateReport,
} from './api/client';
import type {
  EngineType,
  GenerateReportResponse,
  ReportType,
  RoleResponse,
  RoleType,
  StyleType,
  ToneType,
} from './api/types';
import { track, trackSessionStart } from './analytics/tracker';
import ExcelBatchPanel from './components/ExcelBatchPanel';

type AppTab = 'single' | 'excel';

function parseKeywords(text: string, selectedPhrases: string[]): string[] {
  const fromText = text
    .split(/[,，;；\n]/)
    .map((s) => s.trim())
    .filter(Boolean);
  const merged = [...new Set([...selectedPhrases, ...fromText])];
  return merged.slice(0, 10);
}

export default function App() {
  const [roles, setRoles] = useState<RoleResponse[]>([]);
  const [role, setRole] = useState<RoleType>('RD');
  const [reportType, setReportType] = useState<ReportType>('DAILY');
  const [tone, setTone] = useState<ToneType>('OBJECTIVE');
  const [style, setStyle] = useState<StyleType>('NEUTRAL');
  const [busyLevel, setBusyLevel] = useState(70);
  const [engine, setEngine] = useState<EngineType>('RULE');
  const [quickPhrases, setQuickPhrases] = useState<string[]>([]);
  const [selectedPhrases, setSelectedPhrases] = useState<string[]>([]);
  const [keywordText, setKeywordText] = useState('');
  const [result, setResult] = useState<GenerateReportResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [copyHint, setCopyHint] = useState('');
  const [tab, setTab] = useState<AppTab>('single');

  useEffect(() => {
    trackSessionStart();
    listRoles()
      .then(setRoles)
      .catch((e) => setError(String(e)));
  }, []);

  useEffect(() => {
    listTemplates(role, reportType)
      .then((templates) => {
        const phrases = templates.flatMap((t) => t.quickPhrases);
        setQuickPhrases([...new Set(phrases)]);
      })
      .catch(() => setQuickPhrases([]));
    setSelectedPhrases([]);
  }, [role, reportType]);

  const keywords = useMemo(
    () => parseKeywords(keywordText, selectedPhrases),
    [keywordText, selectedPhrases],
  );

  const buildRequest = useCallback(
    () => ({
      role,
      reportType,
      keywords,
      tone,
      style,
      busyLevel,
      engine,
    }),
    [role, reportType, keywords, tone, style, busyLevel, engine],
  );

  const handleGenerate = async (regen = false) => {
    if (keywords.length === 0) {
      setError('请至少输入一个关键词或选择快捷短语');
      return;
    }
    setError(null);
    setLoading(true);
    setCopyHint('');
    try {
      const body = buildRequest();
      const res = regen ? await regenerateReport(body) : await generateReport(body);
      setResult(res);
      track(regen ? 'regenerate' : 'generate_success', {
        role,
        reportType,
        engineUsed: res.engineUsed,
        durationMs: res.durationMs,
        keywordCount: keywords.length,
      });
    } catch (e) {
      setError(e instanceof Error ? e.message : '生成失败');
    } finally {
      setLoading(false);
    }
  };

  const togglePhrase = (phrase: string) => {
    setSelectedPhrases((prev) =>
      prev.includes(phrase) ? prev.filter((p) => p !== phrase) : [...prev, phrase],
    );
  };

  const handleCopy = async () => {
    if (!result) return;
    try {
      await navigator.clipboard.writeText(result.markdown);
      setCopyHint('已复制到剪贴板');
      track('copy_click', { engineUsed: result.engineUsed });
    } catch {
      setCopyHint('复制失败，请手动选择文本');
    }
  };

  const handleExportMd = () => {
    if (!result) return;
    const blob = new Blob([result.markdown], { type: 'text/markdown;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `dailyflow-${role.toLowerCase()}-${reportType.toLowerCase()}.md`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <>
      <header className="app-header">
        <h1>DailyFlow</h1>
        <p>极简输入，结构化日报 / 周报</p>
      </header>

      <nav className="tabs">
        <button
          type="button"
          className={`tab ${tab === 'single' ? 'active' : ''}`}
          onClick={() => setTab('single')}
        >
          单条录入
        </button>
        <button
          type="button"
          className={`tab ${tab === 'excel' ? 'active' : ''}`}
          onClick={() => setTab('excel')}
        >
          Excel 批量
        </button>
      </nav>

      <section className="panel">
        <h2>配置</h2>
        <div className="row">
          <div className="field">
            <label>角色</label>
            <select value={role} onChange={(e) => setRole(e.target.value as RoleType)}>
              {roles.map((r) => (
                <option key={r.code} value={r.code}>
                  {r.label}
                </option>
              ))}
              {roles.length === 0 && (
                <>
                  <option value="RD">研发</option>
                  <option value="PM">产品经理</option>
                  <option value="OPS">运营</option>
                </>
              )}
            </select>
          </div>
          <div className="field">
            <label>汇报类型</label>
            <select
              value={reportType}
              onChange={(e) => setReportType(e.target.value as ReportType)}
            >
              <option value="DAILY">日报</option>
              <option value="WEEKLY">周报</option>
            </select>
          </div>
          <div className="field">
            <label>语气</label>
            <select value={tone} onChange={(e) => setTone(e.target.value as ToneType)}>
              <option value="OBJECTIVE">严谨客观</option>
              <option value="POSITIVE">积极主动</option>
              <option value="BLOCKED">求助遇阻</option>
            </select>
          </div>
          <div className="field">
            <label>风格</label>
            <select value={style} onChange={(e) => setStyle(e.target.value as StyleType)}>
              <option value="NEUTRAL">中性客观</option>
              <option value="PROFESSIONAL">专业表述</option>
              <option value="FACTUAL">简洁事实</option>
            </select>
          </div>
        </div>
        <div className="row">
          <div className="field">
            <label>忙碌指数 ({busyLevel}%)</label>
            <input
              type="range"
              min={0}
              max={100}
              value={busyLevel}
              onChange={(e) => setBusyLevel(Number(e.target.value))}
            />
          </div>
          <div className="field">
            <label>引擎</label>
            <select value={engine} onChange={(e) => setEngine(e.target.value as EngineType)}>
              <option value="RULE">规则引擎</option>
              <option value="HYBRID">混合 (规则+LLM)</option>
              <option value="LLM">LLM</option>
            </select>
          </div>
        </div>
      </section>

      {tab === 'single' ? (
        <>
          <section className="panel">
            <h2>录入</h2>
            {quickPhrases.length > 0 && (
              <div className="chips">
                {quickPhrases.map((phrase) => (
                  <button
                    key={phrase}
                    type="button"
                    className={`chip ${selectedPhrases.includes(phrase) ? 'selected' : ''}`}
                    onClick={() => togglePhrase(phrase)}
                  >
                    {phrase}
                  </button>
                ))}
              </div>
            )}
            <textarea
              placeholder="输入关键词，用逗号或换行分隔，例如：修复支付bug，联调订单接口"
              value={keywordText}
              onChange={(e) => setKeywordText(e.target.value)}
            />
            {error && <p className="error">{error}</p>}
            <div className="actions">
              <button
                type="button"
                className="primary"
                disabled={loading}
                onClick={() => handleGenerate(false)}
              >
                {loading ? '生成中…' : '生成汇报'}
              </button>
              <button
                type="button"
                className="secondary"
                disabled={loading || !result}
                onClick={() => handleGenerate(true)}
              >
                重新生成
              </button>
            </div>
          </section>

          {result && (
            <section className="panel output">
              <h2>生成结果</h2>
              <div className="markdown-body">
                <ReactMarkdown>{result.markdown}</ReactMarkdown>
              </div>
              <p className="meta">
                引擎: {result.engineUsed} · 耗时: {result.durationMs}ms
              </p>
              <div className="actions">
                <button type="button" className="primary" onClick={handleCopy}>
                  复制到剪贴板
                </button>
                <button type="button" className="secondary" onClick={handleExportMd}>
                  导出 .md
                </button>
              </div>
              {copyHint && <p className="meta">{copyHint}</p>}
            </section>
          )}
        </>
      ) : (
        <ExcelBatchPanel
          role={role}
          reportType={reportType}
          tone={tone}
          style={style}
          busyLevel={busyLevel}
          engine={engine}
        />
      )}
    </>
  );
}
