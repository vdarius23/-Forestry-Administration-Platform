import { getDashboard as getDashboardFromMemory } from "../data/inMemoryApp";
import api from "./api";
import { isNetworkFailure } from "./serviceHelpers";

export async function getDashboard(role) {
  try {
    const response = await api.get("/dashboard", {
      params: role ? { role } : undefined,
    });
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return getDashboardFromMemory(role);
    }
    throw error;
  }
}
