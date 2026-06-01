const ACTIVITY_COOKIE = "forestapp_activity";
const PREFERENCES_COOKIE = "forestapp_preferences";
const COOKIE_MAX_AGE_SECONDS = 60 * 60 * 24 * 30;

function canUseCookies() {
  return typeof document !== "undefined";
}

function readCookie(name) {
  if (!canUseCookies()) return null;
  const prefix = `${name}=`;
  const cookie = document.cookie
    .split("; ")
    .find((item) => item.startsWith(prefix));
  return cookie ? cookie.slice(prefix.length) : null;
}

function readCookieJson(name, fallback) {
  const raw = readCookie(name);
  if (!raw) return fallback;
  try {
    return JSON.parse(decodeURIComponent(raw));
  } catch (error) {
    return fallback;
  }
}

function writeCookieJson(name, value) {
  if (!canUseCookies()) return;
  document.cookie = `${name}=${encodeURIComponent(JSON.stringify(value))}; path=/; max-age=${COOKIE_MAX_AGE_SECONDS}; SameSite=Lax`;
}

export function getActivitySnapshot() {
  const activity = readCookieJson(ACTIVITY_COOKIE, {
    visitCount: 0,
    routes: {},
    lastRoute: "N/A",
    firstSeenAt: null,
    lastSeenAt: null,
  });
  const preferences = readCookieJson(PREFERENCES_COOKIE, {
    preferredRole: "N/A",
    preferredLandingSection: "N/A",
    lastLoginEmail: "N/A",
  });

  return {
    activity,
    preferences,
  };
}

export function recordPageVisit(pathname, user) {
  const current = getActivitySnapshot().activity;
  const now = new Date().toISOString();
  const next = {
    ...current,
    visitCount: Number(current.visitCount || 0) + 1,
    routes: {
      ...(current.routes || {}),
      [pathname]: Number(current.routes?.[pathname] || 0) + 1,
    },
    lastRoute: pathname,
    firstSeenAt: current.firstSeenAt || now,
    lastSeenAt: now,
    activeRole: user?.role || "ANONYMOUS",
  };

  writeCookieJson(ACTIVITY_COOKIE, next);
  return next;
}

export function recordRolePreference(session) {
  const current = getActivitySnapshot().preferences;
  const next = {
    ...current,
    preferredRole: session.role,
    lastLoginEmail: session.email,
    lastLoginAt: new Date().toISOString(),
  };

  writeCookieJson(PREFERENCES_COOKIE, next);
  return next;
}

export function recordLandingPreference(section) {
  const current = getActivitySnapshot().preferences;
  const next = {
    ...current,
    preferredLandingSection: section,
    preferredLandingSectionAt: new Date().toISOString(),
  };

  writeCookieJson(PREFERENCES_COOKIE, next);
  return next;
}

export function clearActivityCookies() {
  if (!canUseCookies()) return;
  document.cookie = `${ACTIVITY_COOKIE}=; path=/; max-age=0; SameSite=Lax`;
  document.cookie = `${PREFERENCES_COOKIE}=; path=/; max-age=0; SameSite=Lax`;
}

export const ACTIVITY_COOKIE_NAME = ACTIVITY_COOKIE;
export const PREFERENCES_COOKIE_NAME = PREFERENCES_COOKIE;
