import { useEffect, useState } from 'react';
import { listHistory } from '../api/client';
import type { HistoryItemResponse } from '../api/types';

interface Props {
  onReuse: (item: HistoryItemResponse) => void;
}

export default function HistoryPanel({ onReuse }: Props) {
  const [items, setItems] = useState<HistoryItemResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    listHistory(20)
      .then(setItems)
      .catch((e) => setError(e instanceof Error ? e.message : '加载失败'));
  }, []);

  if (error) {
    return <p className="meta">{error}</p>;
  }

  if (items.length === 0) {
    return <p className="meta">暂无历史记录，生成后会自动保存。</p>;
  }

  return (
    <ul className="history-list">
      {items.map((item) => (
        <li key={item.id}>
          <button type="button" className="history-item" onClick={() => onReuse(item)}>
            <span className="history-title">
              {item.role} · {item.reportType} · {item.engineUsed}
            </span>
            <span className="history-meta">{item.createdAt}</span>
            <span className="history-kw">{item.keywords.join('，')}</span>
          </button>
        </li>
      ))}
    </ul>
  );
}
