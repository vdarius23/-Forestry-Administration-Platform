import api from "./api";

export async function getRequestSimulationStatus() {
  const response = await api.get("/simulation/requests/status");
  return response.data;
}

export async function startRequestSimulation(payload) {
  const response = await api.post("/simulation/requests/start", payload);
  return response.data;
}

export async function stopRequestSimulation() {
  const response = await api.post("/simulation/requests/stop");
  return response.data;
}
