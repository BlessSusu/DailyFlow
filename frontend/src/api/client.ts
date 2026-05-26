import { fetchJson } from './http';
import { getSessionHeaders } from './session';
import type {
  AiStatusResponse,
  AnalyticsEventRequest,
  GenerateReportRequest,
  GenerateReportResponse,
  GitActivityItem,
  GitCredentialRequest,
  GitDraftRequest,
  GitDraftResponse,
  HistoryItemResponse,
  JiraIssueItem,
  ReminderSubscriptionRequest,
  ReminderSubscriptionResponse,
  ReportType,
  RoleResponse,
  RoleType,
  TemplateResponse,
  TranscriptionResponse,
  UserPreferenceResponse,
  UserPreferenceUpdateRequest,
} from './types';

function withSession(init?: RequestInit): RequestInit {
  return {
    ...init,
    headers: {
      ...getSessionHeaders(),
      ...(init?.headers as Record<string, string>),
    },
  };
}

export function getAiStatus(): Promise<AiStatusResponse> {
  return fetchJson('/api/v1/ai/status');
}

export function listRoles(): Promise<RoleResponse[]> {
  return fetchJson('/api/v1/roles', withSession());
}

export function listTemplates(role: RoleType, type: ReportType): Promise<TemplateResponse[]> {
  return fetchJson(`/api/v1/templates?role=${role}&type=${type}`, withSession());
}

export function generateReport(body: GenerateReportRequest): Promise<GenerateReportResponse> {
  return fetchJson('/api/v1/reports/generate', withSession({
    method: 'POST',
    body: JSON.stringify(body),
  }));
}

export function regenerateReport(body: GenerateReportRequest): Promise<GenerateReportResponse> {
  return fetchJson('/api/v1/reports/regenerate', withSession({
    method: 'POST',
    body: JSON.stringify(body),
  }));
}

export function listHistory(limit = 20): Promise<HistoryItemResponse[]> {
  return fetchJson(`/api/v1/history?limit=${limit}`, withSession());
}

export function getPreferences(): Promise<UserPreferenceResponse> {
  return fetchJson('/api/v1/preferences', withSession());
}

export function updatePreferences(body: UserPreferenceUpdateRequest): Promise<UserPreferenceResponse> {
  return fetchJson('/api/v1/preferences', withSession({
    method: 'PUT',
    body: JSON.stringify(body),
  }));
}

export function trackAnalyticsEvent(body: AnalyticsEventRequest): Promise<void> {
  return fetchJson('/api/v1/analytics/events', {
    method: 'POST',
    body: JSON.stringify(body),
  });
}

export function transcribeAudio(file: Blob): Promise<TranscriptionResponse> {
  const form = new FormData();
  form.append('file', file, 'recording.webm');
  return fetchJson('/api/v1/audio/transcribe', withSession({
    method: 'POST',
    body: form,
  }));
}

export function exportReport(historyId: string, format: 'pdf' | 'md'): Promise<Blob> {
  const base = import.meta.env.VITE_API_BASE_URL ?? '';
  return fetch(`${base}/api/v1/reports/${historyId}/export?format=${format}`, withSession())
    .then(async (res) => {
      if (!res.ok) {
        throw new Error(`导出失败 HTTP ${res.status}`);
      }
      return res.blob();
    });
}

export function saveGitCredentials(body: GitCredentialRequest): Promise<void> {
  return fetchJson('/api/v1/integrations/git/credentials', withSession({
    method: 'POST',
    body: JSON.stringify(body),
  }));
}

export function listGitActivities(provider: string): Promise<GitActivityItem[]> {
  return fetchJson(`/api/v1/integrations/git/activities?provider=${provider}`, withSession());
}

export function generateGitDraft(body: GitDraftRequest): Promise<GitDraftResponse> {
  return fetchJson('/api/v1/integrations/git/draft', withSession({
    method: 'POST',
    body: JSON.stringify(body),
  }));
}

export function saveJiraCredentials(body: {
  baseUrl: string;
  email: string;
  apiToken: string;
}): Promise<void> {
  return fetchJson('/api/v1/integrations/jira/credentials', withSession({
    method: 'POST',
    body: JSON.stringify(body),
  }));
}

export function listJiraIssuesToday(): Promise<JiraIssueItem[]> {
  return fetchJson('/api/v1/integrations/jira/issues/today', withSession());
}

export function subscribeReminder(body: ReminderSubscriptionRequest): Promise<ReminderSubscriptionResponse> {
  return fetchJson('/api/v1/reminders/subscribe', withSession({
    method: 'POST',
    body: JSON.stringify(body),
  }));
}

export function getFeishuAuthorizeUrl(): Promise<{ url: string }> {
  return fetchJson('/api/v1/integrations/feishu/authorize-url', withSession());
}

export function sendFeishuMessage(text: string, receiveId?: string): Promise<void> {
  return fetchJson('/api/v1/integrations/feishu/messages', withSession({
    method: 'POST',
    body: JSON.stringify({ text, receiveId }),
  }));
}
