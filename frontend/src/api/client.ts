import type {
  GenerateReportRequest,
  GenerateReportResponse,
  ReportType,
  RoleResponse,
  RoleType,
  TemplateResponse,
} from './types';

const baseUrl = import.meta.env.VITE_API_BASE_URL ?? '';

async function fetchJson<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${baseUrl}${path}`, {
    headers: { 'Content-Type': 'application/json', ...init?.headers },
    ...init,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  return res.json() as Promise<T>;
}

export function listRoles(): Promise<RoleResponse[]> {
  return fetchJson('/api/v1/roles');
}

export function listTemplates(role: RoleType, type: ReportType): Promise<TemplateResponse[]> {
  return fetchJson(`/api/v1/templates?role=${role}&type=${type}`);
}

export function generateReport(body: GenerateReportRequest): Promise<GenerateReportResponse> {
  return fetchJson('/api/v1/reports/generate', {
    method: 'POST',
    body: JSON.stringify(body),
  });
}

export function regenerateReport(body: GenerateReportRequest): Promise<GenerateReportResponse> {
  return fetchJson('/api/v1/reports/regenerate', {
    method: 'POST',
    body: JSON.stringify(body),
  });
}
