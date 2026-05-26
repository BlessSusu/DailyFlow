type EventName = 'generate_success' | 'copy_click' | 'regenerate' | 'session_start';

const sessionStart = Date.now();

export function track(event: EventName, payload?: Record<string, unknown>) {
  const record = {
    event,
    timestamp: new Date().toISOString(),
    sessionDurationMs: Date.now() - sessionStart,
    ...payload,
  };
  console.info('[DailyFlow Analytics]', record);
}

export function trackSessionStart() {
  track('session_start');
}
