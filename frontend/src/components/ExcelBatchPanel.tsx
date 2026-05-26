import { useRef, useState } from 'react';
import { downloadExcelTemplate, uploadExcelBatch } from '../api/excel';
import type { EngineType, ReportType, RoleType, StyleType, ToneType } from '../api/types';

interface ExcelBatchPanelProps {
  role: RoleType;
  reportType: ReportType;
  tone: ToneType;
  style: StyleType;
  busyLevel: number;
  engine: EngineType;
}

export default function ExcelBatchPanel({
  role,
  reportType,
  tone,
  style,
  busyLevel,
  engine,
}: ExcelBatchPanelProps) {
  const fileRef = useRef<HTMLInputElement>(null);
  const [file, setFile] = useState<File | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [hint, setHint] = useState<string | null>(null);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selected = e.target.files?.[0] ?? null;
    setFile(selected);
    setError(null);
    setHint(selected ? `已选择：${selected.name}` : null);
  };

  const handleDownloadTemplate = async () => {
    setError(null);
    setLoading(true);
    try {
      await downloadExcelTemplate();
      setHint('模板已下载');
    } catch (e) {
      setError(e instanceof Error ? e.message : '下载失败');
    } finally {
      setLoading(false);
    }
  };

  const handleBatchGenerate = async () => {
    if (!file) {
      setError('请先选择 Excel 文件');
      return;
    }
    setError(null);
    setLoading(true);
    try {
      await uploadExcelBatch(file, { role, reportType, tone, style, busyLevel, engine });
      setHint('已生成并下载填充后的 Excel');
    } catch (e) {
      setError(e instanceof Error ? e.message : '批量生成失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="panel">
      <h2>Excel 批量</h2>
      <p className="panel-desc">
        下载模板 → 填写每行「关键词」（可选填角色、汇报类型）→ 上传后自动写入「生成内容」列并导出。
      </p>
      <div className="excel-format">
        <strong>表头列：</strong>姓名、角色(RD/PM/OPS)、汇报类型(DAILY/WEEKLY)、关键词、语气、风格、生成内容、备注
      </div>
      <div className="actions">
        <button type="button" className="secondary" disabled={loading} onClick={handleDownloadTemplate}>
          下载 Excel 模板
        </button>
      </div>
      <div className="field file-field">
        <label>上传已填写的 Excel（.xlsx）</label>
        <input
          ref={fileRef}
          type="file"
          accept=".xlsx,.xls,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
          onChange={handleFileChange}
        />
      </div>
      {hint && <p className="meta">{hint}</p>}
      {error && <p className="error">{error}</p>}
      <div className="actions">
        <button
          type="button"
          className="primary"
          disabled={loading || !file}
          onClick={handleBatchGenerate}
        >
          {loading ? '处理中…' : '批量生成并导出 Excel'}
        </button>
      </div>
    </section>
  );
}
