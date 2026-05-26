export type RoleType = 'RD' | 'PM' | 'OPS';
export type ReportType = 'DAILY' | 'WEEKLY';
export type ToneType = 'OBJECTIVE' | 'POSITIVE' | 'BLOCKED';
export type StyleType = 'PROFESSIONAL' | 'NEUTRAL' | 'FACTUAL';
export type EngineType = 'RULE' | 'LLM' | 'HYBRID';

export interface RoleResponse {
  code: RoleType;
  label: string;
  defaultTemplateId: string;
}

export interface TemplateResponse {
  id: string;
  role: RoleType;
  reportType: ReportType;
  title: string;
  quickPhrases: string[];
}

export interface GenerateReportRequest {
  role: RoleType;
  reportType: ReportType;
  keywords: string[];
  tone?: ToneType;
  style?: StyleType;
  busyLevel?: number;
  engine?: EngineType;
}

export interface GenerateReportResponse {
  markdown: string;
  plainText: string;
  engineUsed: EngineType;
  durationMs: number;
}
