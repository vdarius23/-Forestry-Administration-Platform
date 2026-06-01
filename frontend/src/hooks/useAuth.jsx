import {
  createContext,
  useContext,
  useEffect,
  useRef,
  useState,
} from "react";
import {
  getCurrentSession,
  login as loginRequest,
  logoutSession,
  registerAccount,
  requestPasswordRecovery,
  resetPassword,
  startLogin as startLoginRequest,
  verifyLogin as verifyLoginRequest,
} from "../services/authService";
import { primeServerMirror, resetServerMirror } from "../services/serverMirror";
import { recordRolePreference } from "../utils/activityCookies";
import {
  clearStoredNotice,
  clearStoredSession,
  getLastSessionActivity,
  getStoredNotice,
  getStoredSession,
  setStoredNotice,
  setStoredSession,
  touchSessionActivity,
} from "../utils/storage";

const AuthContext = createContext(null);
const ACTIVITY_EVENTS = [
  "click",
  "keydown",
  "mousemove",
  "scroll",
  "touchstart",
];

export function AuthProvider({ children }) {
  const [session, setSession] = useState(getStoredSession());
  const [authNotice, setAuthNotice] = useState(getStoredNotice());
  const [bootstrapped, setBootstrapped] = useState(false);
  const logoutRef = useRef(null);

  async function login(credentials) {
    clearStoredNotice();
    setAuthNotice("");
    const data = await loginRequest(credentials);
    setStoredSession(data);
    touchSessionActivity();
    recordRolePreference(data);
    setSession(data);
    return data;
  }

  async function startLogin(credentials) {
    clearStoredNotice();
    setAuthNotice("");
    return startLoginRequest(credentials);
  }

  async function completeLogin(payload) {
    const data = await verifyLoginRequest(payload);
    setStoredSession(data);
    touchSessionActivity();
    recordRolePreference(data);
    setSession(data);
    primeServerMirror().catch(() => {});
    return data;
  }

  async function register(payload) {
    return registerAccount(payload);
  }

  async function beginPasswordRecovery(payload) {
    return requestPasswordRecovery(payload);
  }

  async function finishPasswordRecovery(payload) {
    return resetPassword(payload);
  }

  async function syncCurrentSession() {
    const data = await getCurrentSession();
    setStoredSession(data);
    setSession(data);
    return data;
  }

  async function performLogout(reason = "", options = {}) {
    const { remote = true } = options;
    if (remote && session?.token) {
      try {
        await logoutSession();
      } catch {
        // ignore remote logout failures and still clear the local session
      }
    }
    clearStoredSession();
    resetServerMirror();
    setSession(null);
    if (reason) {
      setStoredNotice(reason);
      setAuthNotice(reason);
    } else {
      clearStoredNotice();
      setAuthNotice("");
    }
  }

  function logout(reason = "") {
    return performLogout(reason);
  }

  logoutRef.current = performLogout;

  useEffect(() => {
    if (!session?.token) {
      setBootstrapped(true);
      return;
    }

    syncCurrentSession()
      .catch(() =>
        performLogout("Your previous secure session is no longer valid.", {
          remote: false,
        }),
      )
      .finally(() => setBootstrapped(true));
  }, []);

  useEffect(() => {
    function handleUnauthorized(event) {
      if (logoutRef.current && getStoredSession()?.token) {
        logoutRef.current(
          event.detail || "Your secure session expired. Please sign in again.",
          { remote: false },
        );
      }
    }

    window.addEventListener("forestapp:unauthorized", handleUnauthorized);
    return () =>
      window.removeEventListener("forestapp:unauthorized", handleUnauthorized);
  }, []);

  useEffect(() => {
    if (!session?.token) {
      return undefined;
    }

    function handleActivity() {
      touchSessionActivity();
    }

    ACTIVITY_EVENTS.forEach((eventName) =>
      window.addEventListener(eventName, handleActivity, { passive: true }),
    );
    touchSessionActivity();

    const interval = window.setInterval(() => {
      const lastActivity = getLastSessionActivity();
      if (!lastActivity) {
        touchSessionActivity();
        return;
      }
      if (Date.now() - lastActivity > (session.idleTimeoutMs || 300000)) {
        if (logoutRef.current) {
          logoutRef.current(
            "Your secure session expired because of inactivity.",
            { remote: false },
          );
        }
      }
    }, 10000);

    return () => {
      ACTIVITY_EVENTS.forEach((eventName) =>
        window.removeEventListener(eventName, handleActivity),
      );
      window.clearInterval(interval);
    };
  }, [session?.token, session?.idleTimeoutMs]);

  const value = {
    session,
    user: session
      ? {
          id: session.userId,
          name: session.name,
          email: session.email,
          role: session.role,
          accessRoles: session.accessRoles || [],
          permissions: session.permissions || [],
        }
      : null,
    token: session?.token || null,
    permissions: session?.permissions || [],
    authNotice,
    isAuthenticated: Boolean(session?.token),
    bootstrapped,
    login,
    startLogin,
    completeLogin,
    register,
    beginPasswordRecovery,
    finishPasswordRecovery,
    syncCurrentSession,
    logout,
    clearAuthNotice: () => {
      clearStoredNotice();
      setAuthNotice("");
    },
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return context;
}
