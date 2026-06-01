import axios from "axios";
import { getStoredSession } from "../utils/storage";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 4000,
});

api.interceptors.request.use((config) => {
  const session = getStoredSession();
  if (session?.token) {
    config.headers.Authorization = `Bearer ${session.token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      typeof window !== "undefined" &&
      error?.response?.status === 401
    ) {
      window.dispatchEvent(
        new CustomEvent("forestapp:unauthorized", {
          detail:
            error.response?.data?.message ||
            "Your secure session is no longer valid.",
        }),
      );
    }
    return Promise.reject(error);
  },
);

export default api;
