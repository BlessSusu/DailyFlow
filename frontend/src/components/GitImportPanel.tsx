import { useState } from 'react';
import ReactMarkdown from 'react-markdown';
import {
  generateGitDraft,
  listGitActivities,
  saveGitCredentials,
} from '../api/client';
import type {
  EngineType,
  GitActivityItem,
  ReportType,
  RoleType,
  StyleType,
  ToneType,
} from '../api/types';

interface Props {
  role: RoleType;
  reportType: ReportType;
  tone: ToneType;
  style: StyleType;
  busyLevel: number;
  engine: EngineType;
}

export default function GitImportPanel({
  role,
  reportType,
  tone,
  style,
  busyLevel,
  engine,
}: Props) {
  const [provider, setProvider] = useState('github');
  const [token, setToken] = useState('');
  const [activities, setActivities] = useState<GitActivityItem[]>([]);
  const [selected, setSelected] = useState<Set<string>>(new Set());
  const [markdown, setMarkdown] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const loadActivities = async () => {
    setError(null);
    setLoading(true);
    try {
      await saveGitCredentials({ provider, token });
      const list = await listGitActivities(provider);
      setActivities(list);
      setSelected(new Set(list.map((a) => a.id)));
    } catch (e) {
      setError(e instanceof Error ? e.message : '加载失败');
    } finally {
      setLoading(false);
    }
  };

  const toggle = (id: string) => {
    setSelected((prev) => {
      const next = new Set(prev);
      if (next.has(id)) {
        next.delete(id);
      } else {
        next.add(id);
      }
      return next;
    });
  };

  const generate = async () => {
    const picked = activities.filter((a) => selected.has(a.id));
    if (picked.length === 0) {
      setError('请至少选择一项活动');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const res = await generateGitDraft({
        selectedActivities: picked,
        role,
        reportType,
        tone,
        style,
        busyLevel,
        engine,
      });
      setMarkdown(res.markdown);
    } catch (e) {
      setError(e instanceof Error ? e.message : '生成失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="panel">
      <h2>从 Git 导入</h2>
      <div className="row">
        <div className="field">
          <label>平台</label>
          <select value={provider} onChange={(e) => setProvider(e.target.value)}>
            <option value="github">GitHub</option>
            <option value="gitlab">GitLab</option>
          </select>
        </div>
        <div className="field" style={{ flex: 2 }}>
          <label>Personal Access Token</label>
          <input
            type="password"
            value={token}
            onChange={(e) => setToken(e.target.value)}
            placeholder="Token 仅存服务端，不会写入日志"
          />
        </div>
      </div>
      <div className="actions">
        <button type="button" className="secondary" disabled={loading || !token} onClick={loadActivities}>
          拉取今日活动
        </button>
        <button type="button" className="primary" disabled={loading || activities.length === 0} onClick={generate}>
          生成草稿
        </button>
      </div>
      {error && <p className="error">{error}</p>}
      {activities.length > 0 && (
        <ul className="git-activities">
          {activities.map((a) => (
            <li key={a.id}>
              <label>
                <input
                  type="checkbox"
                  checked={selected.has(a.id)}
                  onChange={() => toggle(a.id)}
                />
                [{a.type}] {a.title}
              </label>
            </li>
          ))}
        </ul>
      )}
      {markdown && (
        <div className="markdown-body">
          <ReactMarkdown>{markdown}</ReactMarkdown>
        </div>
      )}
    </section>
  );
}
