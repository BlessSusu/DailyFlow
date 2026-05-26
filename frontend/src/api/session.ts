const SESSION_KEY = 'dailyflow_session_id';

export function getOrCreateSessionId(): string {
  let id = localStorage.getItem(SESSION_KEY);
  if (!id) {
    id = crypto.randomUUID();
    localStorage.setItem(SESSION_KEY, id);
  }
  return id;
}

export function getSessionHeaders(): Record<string, string> {
  return { 'X-Session-Id': getOrCreateSessionId() };
}
