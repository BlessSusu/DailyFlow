const baseUrl = import.meta.env.VITE_API_BASE_URL ?? '';

export function getApiBaseUrl(): string {
  return baseUrl;
}

export async function parseApiError(res: Response): Promise<string> {
  const text = await res.text();
  if (!text) {
    return `HTTP ${res.status}`;
  }
  try {
    const data = JSON.parse(text) as { message?: string };
    if (data.message) {
      return data.message;
    }
  } catch {
    // not json
  }
  return text;
}

export async function fetchJson<T>(path: string, init?: RequestInit): Promise<T> {
  const headers: Record<string, string> = {
    ...(init?.headers as Record<string, string>),
  };
  if (init?.body && !(init.body instanceof FormData)) {
    headers['Content-Type'] = headers['Content-Type'] ?? 'application/json';
  }
  const res = await fetch(`${baseUrl}${path}`, { ...init, headers });
  if (!res.ok) {
    throw new Error(await parseApiError(res));
  }
  if (res.status === 204) {
    return undefined as T;
  }
  return res.json() as Promise<T>;
}
