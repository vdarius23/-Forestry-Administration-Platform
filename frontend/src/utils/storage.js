const STORAGE_PREFIX = "forestapp.final";
const SESSION_KEY = `${STORAGE_PREFIX}.session`;
const NOTICE_KEY = `${STORAGE_PREFIX}.notice`;
const LAST_ACTIVITY_KEY = `${STORAGE_PREFIX}.lastActivity`;

let sessionMemory = null;
let noticeMemory = "";
let lastActivityMemory = null;

function readSessionStorage(key) {
  if (typeof window === "undefined" || !window.sessionStorage) {
    return null;
  }
  return window.sessionStorage.getItem(key);
}

function writeSessionStorage(key, value) {
  if (typeof window === "undefined" || !window.sessionStorage) {
    return;
  }
  if (value == null || value === "") {
    window.sessionStorage.removeItem(key);
    return;
  }
  window.sessionStorage.setItem(key, value);
}

export function getStoredSession() {
  if (sessionMemory) {
    return sessionMemory;
  }
  const raw = readSessionStorage(SESSION_KEY);
  if (!raw) {
    return null;
  }
  try {
    sessionMemory = JSON.parse(raw);
    return sessionMemory;
  } catch {
    clearStoredSession();
    return null;
  }
}

export function setStoredSession(session) {
  sessionMemory = session;
  writeSessionStorage(SESSION_KEY, JSON.stringify(session));
  touchSessionActivity();
}

export function clearStoredSession() {
  sessionMemory = null;
  writeSessionStorage(SESSION_KEY, null);
  clearSessionActivity();
}

export function getStoredNotice() {
  if (noticeMemory) {
    return noticeMemory;
  }
  noticeMemory = readSessionStorage(NOTICE_KEY) || "";
  return noticeMemory;
}

export function setStoredNotice(notice) {
  noticeMemory = notice || "";
  writeSessionStorage(NOTICE_KEY, noticeMemory);
}

export function clearStoredNotice() {
  noticeMemory = "";
  writeSessionStorage(NOTICE_KEY, null);
}

export function touchSessionActivity() {
  const timestamp = Date.now();
  lastActivityMemory = timestamp;
  writeSessionStorage(LAST_ACTIVITY_KEY, String(timestamp));
  return timestamp;
}

export function getLastSessionActivity() {
  if (lastActivityMemory) {
    return lastActivityMemory;
  }
  const raw = readSessionStorage(LAST_ACTIVITY_KEY);
  if (!raw) {
    return null;
  }
  const parsed = Number(raw);
  if (!Number.isFinite(parsed)) {
    clearSessionActivity();
    return null;
  }
  lastActivityMemory = parsed;
  return parsed;
}

export function clearSessionActivity() {
  lastActivityMemory = null;
  writeSessionStorage(LAST_ACTIVITY_KEY, null);
}
