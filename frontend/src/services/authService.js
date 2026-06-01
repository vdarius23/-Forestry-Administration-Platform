import api from "./api";

export async function login(credentials) {
  const response = await api.post("/auth/login", credentials);
  return response.data;
}

export async function startLogin(credentials) {
  const response = await api.post("/auth/login", credentials);
  return response.data;
}

export async function verifyLogin(payload) {
  const response = await api.post("/auth/login/verify", payload);
  return response.data;
}

export async function registerAccount(payload) {
  const response = await api.post("/auth/register", payload);
  return response.data;
}

export async function requestPasswordRecovery(payload) {
  const response = await api.post("/auth/password-recovery/request", payload);
  return response.data;
}

export async function resetPassword(payload) {
  const response = await api.post("/auth/password-recovery/reset", payload);
  return response.data;
}

export async function getCurrentSession() {
  const response = await api.get("/auth/session");
  return response.data;
}

export async function logoutSession() {
  const response = await api.post("/auth/logout");
  return response.data;
}
