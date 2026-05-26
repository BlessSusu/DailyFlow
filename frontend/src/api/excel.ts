import { getSessionHeaders } from './session';
import type { EngineType, ReportType, RoleType, StyleType, ToneType } from './types';

const baseUrl = import.meta.env.VITE_API_BASE_URL ?? '';

export interface ExcelBatchParams {
  role?: RoleType;
  reportType?: ReportType;
  tone?: ToneType;
  style?: StyleType;
  busyLevel?: number;
  engine?: EngineType;
}

function downloadBlob(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  a.click();
  URL.revokeObjectURL(url);
}

async function parseError(res: Response): Promise<string> {
  try {
    const data = (await res.json()) as { message?: string };
    return data.message ?? `HTTP ${res.status}`;
  } catch {
    return `HTTP ${res.status}`;
  }
}

export async function downloadExcelTemplate(): Promise<void> {
  const res = await fetch(`${baseUrl}/api/v1/reports/excel/template`);
  if (!res.ok) {
    throw new Error(await parseError(res));
  }
  const blob = await res.blob();
  downloadBlob(blob, 'dailyflow-batch-template.xlsx');
}

export async function uploadExcelBatch(file: File, params: ExcelBatchParams): Promise<void> {
  const form = new FormData();
  form.append('file', file);
  if (params.role) form.append('role', params.role);
  if (params.reportType) form.append('reportType', params.reportType);
  if (params.tone) form.append('tone', params.tone);
  if (params.style) form.append('style', params.style);
  if (params.busyLevel != null) form.append('busyLevel', String(params.busyLevel));
  if (params.engine) form.append('engine', params.engine);

  const res = await fetch(`${baseUrl}/api/v1/reports/excel/batch`, {
    method: 'POST',
    headers: getSessionHeaders(),
    body: form,
  });
  if (!res.ok) {
    throw new Error(await parseError(res));
  }
  const blob = await res.blob();
  const disposition = res.headers.get('Content-Disposition');
  const match = disposition?.match(/filename="?([^";]+)"?/);
  const filename = match?.[1] ?? 'dailyflow-filled.xlsx';
  downloadBlob(blob, filename);
}
