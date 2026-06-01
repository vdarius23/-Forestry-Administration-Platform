import {
  createMarkingVisit as createMarkingVisitFromMemory,
  getMarkingVisits as getMarkingVisitsFromMemory,
} from "../data/inMemoryApp";
import api from "./api";
import { isNetworkFailure } from "./serviceHelpers";
import { syncRequestsFromServer } from "./serverMirror";

export async function getMarkingVisits() {
  try {
    const response = await api.get("/marking-visits");
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return getMarkingVisitsFromMemory();
    }
    throw error;
  }
}

export async function createMarkingVisit(payload) {
  try {
    const response = await api.post("/marking-visits", payload);
    syncRequestsFromServer().catch(() => {});
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return createMarkingVisitFromMemory(payload);
    }
    throw error;
  }
}
