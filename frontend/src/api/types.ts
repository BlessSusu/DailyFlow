export type RoleType = 'RD' | 'PM' | 'OPS';
export type ReportType = 'DAILY' | 'WEEKLY';
export type ToneType = 'OBJECTIVE' | 'POSITIVE' | 'BLOCKED';
export type StyleType = 'PROFESSIONAL' | 'NEUTRAL' | 'FACTUAL';
export type EngineType = 'RULE' | 'LLM' | 'HYBRID';

export interface AiStatusResponse {
  enabled: boolean;
  available: boolean;
  provider: string;
  message: string;
}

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
  historyId?: string;
  fallbackFromLlm?: boolean;
}

export interface HistoryItemResponse {
  id: string;
  role: RoleType;
  reportType: ReportType;
  keywords: string[];
  tone: ToneType;
  style: StyleType;
  busyLevel: number;
  engine: EngineType;
  engineUsed: EngineType;
  markdown: string;
  createdAt: string;
}

export interface AnalyticsEventRequest {
  event: string;
  sessionId?: string;
  payload?: Record<string, unknown>;
}

export interface UserPreferenceResponse {
  role?: RoleType;
  reportType?: ReportType;
  tone?: ToneType;
  style?: StyleType;
  busyLevel?: number;
  engine?: EngineType;
  modelProfile?: string;
}

export interface UserPreferenceUpdateRequest {
  role?: RoleType;
  reportType?: ReportType;
  tone?: ToneType;
  style?: StyleType;
  busyLevel?: number;
  engine?: EngineType;
  modelProfile?: string;
}

export interface TranscriptionResponse {
  text: string;
}

export interface GitCredentialRequest {
  provider: string;
  token: string;
  username?: string;
  baseUrl?: string;
}

export interface GitActivityItem {
  id: string;
  type: string;
  title: string;
  createdAt: string;
}

export interface GitDraftRequest {
  selectedActivities: GitActivityItem[];
  role?: RoleType;
  reportType?: ReportType;
  tone?: ToneType;
  style?: StyleType;
  busyLevel?: number;
  engine?: EngineType;
}

export interface GitDraftResponse {
  markdown: string;
  engineUsed: EngineType;
  historyId?: string;
}

export interface JiraIssueItem {
  key: string;
  summary: string;
  status: string;
}

export interface ReminderSubscriptionRequest {
  email: string;
  enabled?: boolean;
  remindHour?: number;
  remindMinute?: number;
}

export interface ReminderSubscriptionResponse {
  email: string;
  enabled: boolean;
  remindHour: number;
  remindMinute: number;
}
