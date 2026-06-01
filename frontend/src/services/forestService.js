import {
  getForest as getForestFromMemory,
  getForests as getForestsFromMemory,
} from "../data/inMemoryApp";
import api from "./api";
import { paginateItems, isNetworkFailure } from "./serviceHelpers";
import { syncForestsFromServer } from "./serverMirror";

export async function getForests() {
  try {
    const response = await api.get("/forests", {
      params: { page: 1, size: 250 },
    });
    syncForestsFromServer().catch(() => {});
    return response.data.items;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return getForestsFromMemory();
    }
    throw error;
  }
}

export async function getForestsPage(page = 1, size = 6) {
  try {
    const response = await api.get("/forests", {
      params: { page, size },
    });
    syncForestsFromServer().catch(() => {});
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      const forests = await getForestsFromMemory();
      return paginateItems(forests, page, size);
    }
    throw error;
  }
}

export async function getForest(id) {
  try {
    const response = await api.get(`/forests/${id}`);
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return getForestFromMemory(id);
    }
    throw error;
  }
}
