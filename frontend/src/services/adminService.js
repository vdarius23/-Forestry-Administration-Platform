import api from "./api";

export async function getAdminUsers() {
  const response = await api.get("/admin/users");
  return response.data;
}

export async function saveAdminUser(payload, userId) {
  const response = userId
    ? await api.put(`/admin/users/${userId}`, payload)
    : await api.post("/admin/users", payload);
  return response.data;
}

export async function deleteAdminUser(userId) {
  await api.delete(`/admin/users/${userId}`);
}

export async function getAdminReferenceData() {
  const response = await api.get("/admin/reference-data");
  return response.data;
}

export async function updateForestRecord(forestId, payload) {
  const response = forestId
    ? await api.put(`/admin/forests/${forestId}`, payload)
    : await api.post("/forests", payload);
  return response.data;
}

export async function deleteForestRecord(forestId) {
  await api.delete(`/admin/forests/${forestId}`);
}

export async function saveStandRecord(payload, standId) {
  const response = standId
    ? await api.put(`/admin/stands/${standId}`, payload)
    : await api.post("/admin/stands", payload);
  return response.data;
}

export async function deleteStandRecord(standId) {
  await api.delete(`/admin/stands/${standId}`);
}

export async function saveMarkingVisitRecord(payload, visitId) {
  const response = visitId
    ? await api.put(`/admin/marking-visits/${visitId}`, payload)
    : await api.post("/marking-visits", payload);
  return response.data;
}

export async function deleteMarkingVisitRecord(visitId) {
  await api.delete(`/admin/marking-visits/${visitId}`);
}

export async function saveExploitationLotRecord(payload, lotId) {
  const response = lotId
    ? await api.put(`/admin/exploitation-lots/${lotId}`, payload)
    : await api.post("/admin/exploitation-lots", payload);
  return response.data;
}

export async function deleteExploitationLotRecord(lotId) {
  await api.delete(`/admin/exploitation-lots/${lotId}`);
}

export async function saveAlertRecord(payload, alertId) {
  const response = alertId
    ? await api.put(`/admin/alerts/${alertId}`, payload)
    : await api.post("/admin/alerts", payload);
  return response.data;
}

export async function deleteAlertRecord(alertId) {
  await api.delete(`/admin/alerts/${alertId}`);
}

export async function getAdminAlertSettings() {
  const response = await api.get("/admin/alert-settings");
  return response.data;
}

export async function updateAdminAlertSettings(userId, payload) {
  const response = await api.put(`/admin/alert-settings/${userId}`, payload);
  return response.data;
}
