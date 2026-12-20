import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_BASE_URL || '';

export const STUDENT_TOKEN_KEY = 'rmq2026_student_token';
export const STUDENT_ATTEMPT_KEY = 'rmq2026_active_attempt';
export const ADMIN_TOKEN_KEY = 'rmq2026_admin_token';
export const ADMIN_PROFILE_KEY = 'rmq2026_admin_profile';

export const api = axios.create({
  baseURL: API_BASE,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export function getStudentToken() {
  return sessionStorage.getItem(STUDENT_TOKEN_KEY);
}

export function setStudentSession(token, attemptUid) {
  sessionStorage.setItem(STUDENT_TOKEN_KEY, token);
  sessionStorage.setItem(STUDENT_ATTEMPT_KEY, attemptUid || 'active');
}

export function clearActiveAttemptFlag() {
  sessionStorage.removeItem(STUDENT_ATTEMPT_KEY);
}

export function getAdminToken() {
  return sessionStorage.getItem(ADMIN_TOKEN_KEY);
}

export function setAdminAuth(loginRes) {
  sessionStorage.setItem(ADMIN_TOKEN_KEY, loginRes.token);
  sessionStorage.setItem(
    ADMIN_PROFILE_KEY,
    JSON.stringify({ username: loginRes.username, fullName: loginRes.fullName, role: loginRes.role })
  );
}

export function getAdminProfile() {
  try {
    return JSON.parse(sessionStorage.getItem(ADMIN_PROFILE_KEY) || 'null');
  } catch {
    return null;
  }
}

export function clearAdminAuth() {
  sessionStorage.removeItem(ADMIN_TOKEN_KEY);
  sessionStorage.removeItem(ADMIN_PROFILE_KEY);
}

export function studentHeaders() {
  const token = getStudentToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export function adminHeaders() {
  const token = getAdminToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
}

/**
 * Reliable fire-and-forget submission using navigator.sendBeacon for pagehide / tab close.
 * Falls back to fetch(keepalive: true) when sendBeacon is unavailable.
 */
export function beaconSubmitQuiz(reason = 'NAVIGATION') {
  const token = getStudentToken();
  if (!token) return false;

  const url = `${API_BASE}/api/quiz/submit`;
  const payload = JSON.stringify({ reason, attemptToken: token });

  try {
    if (navigator.sendBeacon) {
      const blob = new Blob([payload], { type: 'application/json' });
      const queued = navigator.sendBeacon(url, blob);
      if (queued) return true;
    }
  } catch {
    // Fall through to keepalive fetch
  }

  try {
    fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: payload,
      keepalive: true,
    }).catch(() => {});
    return true;
  } catch {
    return false;
  }
}

export function extractErrorMessage(err, fallback = 'Something went wrong. Please try again.') {
  return err?.response?.data?.message || err?.message || fallback;
}

export function getApiBaseUrl() {
  return API_BASE;
}
