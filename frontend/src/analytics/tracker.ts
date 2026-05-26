import { getOrCreateSessionId } from '../api/session';

type EventName =
  | 'generate_success'
  | 'copy_click'
  | 'regenerate'
  | 'session_start';

const sessionStart = Date.now();
const baseUrl = import.meta.env.VITE_API_BASE_URL ?? '';

export function track(event: EventName, payload?: Record<string, unknown>) {
  const record = {
    event,
    timestamp: new Date().toISOString(),
    sessionDurationMs: Date.now() - sessionStart,
    ...payload,
  };
  console.info('[DailyFlow Analytics]', record);

  fetch(`${baseUrl}/api/v1/analytics/events`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      event,
      sessionId: getOrCreateSessionId(),
      payload: record,
    }),
  }).catch(() => {
    // ignore network errors for analytics
  });
}

export function trackSessionStart() {
  track('session_start');
}
