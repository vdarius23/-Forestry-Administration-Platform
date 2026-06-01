import {
  getAlertSettings as getAlertSettingsFromMemory,
  getAlerts as getAlertsFromMemory,
  updateAlertSettings as updateAlertSettingsFromMemory,
} from "../data/inMemoryApp";
import api from "./api";
import { isNetworkFailure } from "./serviceHelpers";

export async function getAlerts(counties = []) {
  try {
    const response = await api.get("/alerts", {
      params: counties.length ? { counties: counties.join(",") } : undefined,
    });
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return getAlertsFromMemory(counties);
    }
    throw error;
  }
}

export async function getAlertSettings() {
  try {
    const response = await api.get("/alerts/settings");
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return getAlertSettingsFromMemory();
    }
    throw error;
  }
}

export async function updateAlertSettings(payload) {
  try {
    const response = await api.put("/alerts/settings", payload);
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return updateAlertSettingsFromMemory(payload);
    }
    throw error;
  }
}
