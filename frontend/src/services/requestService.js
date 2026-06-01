import {
  approveRequest as approveRequestFromMemory,
  createRequest as createRequestFromMemory,
  deleteRequest as deleteRequestFromMemory,
  getRequest as getRequestFromMemory,
  getRequests as getRequestsFromMemory,
  rejectRequest as rejectRequestFromMemory,
  reviewRequest as reviewRequestFromMemory,
  updateRequest as updateRequestFromMemory,
} from "../data/inMemoryApp";
import api from "./api";
import { isNetworkFailure, paginateItems } from "./serviceHelpers";
import { syncForestsFromServer, syncRequestsFromServer } from "./serverMirror";

const syncListeners = new Set();
let pendingOperations = [];
let flushPromise = null;
let browserEventsBound = false;
let syncState = {
  isOfflineMode: typeof navigator !== "undefined" ? !navigator.onLine : false,
  serverReachable: true,
  pendingCount: 0,
  syncInProgress: false,
  lastSyncAt: null,
  lastError: "",
};

function emitSyncState() {
  const snapshot = { ...syncState };
  syncListeners.forEach((listener) => listener(snapshot));
}

function patchSyncState(patch) {
  syncState = {
    ...syncState,
    ...patch,
    pendingCount: pendingOperations.length,
  };
  emitSyncState();
}

function bindBrowserEvents() {
  if (browserEventsBound || typeof window === "undefined") {
    return;
  }

  window.addEventListener("online", () => {
    patchSyncState({
      isOfflineMode: false,
      serverReachable: true,
    });
    flushPendingOperations().catch(() => {});
  });

  window.addEventListener("offline", () => {
    patchSyncState({
      isOfflineMode: true,
      serverReachable: false,
      lastError: "The network is down. New request changes will stay in client memory.",
    });
  });

  browserEventsBound = true;
}

function isBrowserOffline() {
  return typeof navigator !== "undefined" && !navigator.onLine;
}

function replaceCreatePayloadIfPresent(localId, payload) {
  const existingCreate = pendingOperations.find(
    (operation) => operation.type === "create" && operation.localId === Number(localId)
  );
  if (!existingCreate) {
    return false;
  }
  existingCreate.payload = payload;
  return true;
}

function queueCreate(localId, payload) {
  pendingOperations.push({
    type: "create",
    localId: Number(localId),
    payload,
  });
  patchSyncState({
    isOfflineMode: true,
    serverReachable: false,
    lastError: "Request stored in client memory until the server is reachable again.",
  });
}

function queueUpdate(targetId, payload) {
  if (replaceCreatePayloadIfPresent(targetId, payload)) {
    patchSyncState({});
    return;
  }

  const existingUpdate = pendingOperations.find(
    (operation) => operation.type === "update" && operation.targetId === Number(targetId)
  );
  if (existingUpdate) {
    existingUpdate.payload = payload;
  } else {
    pendingOperations.push({
      type: "update",
      targetId: Number(targetId),
      payload,
    });
  }

  patchSyncState({
    isOfflineMode: true,
    serverReachable: false,
    lastError: "Request changes are queued locally until reconnection.",
  });
}

function queueDelete(targetId) {
  const numericId = Number(targetId);
  const hasPendingCreate = pendingOperations.some(
    (operation) => operation.type === "create" && operation.localId === numericId
  );

  if (hasPendingCreate) {
    pendingOperations = pendingOperations.filter((operation) => {
      if (operation.type === "create" && operation.localId === numericId) return false;
      return !(operation.targetId === numericId);
    });
  } else {
    pendingOperations = pendingOperations.filter(
      (operation) => !(operation.type === "update" && operation.targetId === numericId)
    );
    pendingOperations.push({
      type: "delete",
      targetId: numericId,
    });
  }

  patchSyncState({
    isOfflineMode: true,
    serverReachable: false,
    lastError: "Deletion queued locally until the server is reachable again.",
  });
}

async function fallbackPage(page, size, status = "") {
  const rows = await getRequestsFromMemory();
  const filteredRows = status ? rows.filter((row) => row.status === status) : rows;
  return paginateItems(filteredRows, page, size);
}

async function refreshLocalMirror() {
  await syncForestsFromServer();
  await syncRequestsFromServer();
}

async function flushPendingOperations() {
  bindBrowserEvents();

  if (!pendingOperations.length) {
    return;
  }

  if (isBrowserOffline()) {
    patchSyncState({
      isOfflineMode: true,
      serverReachable: false,
      lastError: "The network is down. Pending changes are still only on the client.",
    });
    return;
  }

  if (flushPromise) {
    return flushPromise;
  }

  flushPromise = (async () => {
    const idMap = new Map();
    patchSyncState({
      syncInProgress: true,
      lastError: "",
    });

    try {
      for (const operation of pendingOperations) {
        if (operation.type === "create") {
          const response = await api.post("/requests", operation.payload);
          idMap.set(operation.localId, response.data.id);
        }

        if (operation.type === "update") {
          const targetId = idMap.get(operation.targetId) || operation.targetId;
          await api.put(`/requests/${targetId}`, operation.payload);
        }

        if (operation.type === "delete") {
          const targetId = idMap.get(operation.targetId) || operation.targetId;
          await api.delete(`/requests/${targetId}`);
        }
      }

      pendingOperations = [];
      await refreshLocalMirror();
      patchSyncState({
        syncInProgress: false,
        isOfflineMode: false,
        serverReachable: true,
        lastSyncAt: new Date().toISOString(),
        lastError: "",
      });
    } catch (error) {
      if (isNetworkFailure(error)) {
        patchSyncState({
          syncInProgress: false,
          isOfflineMode: true,
          serverReachable: false,
          lastError: "Server still unreachable. Pending changes remain in client memory.",
        });
        return;
      }
      patchSyncState({
        syncInProgress: false,
        lastError: error.response?.data?.message || "Synchronization failed.",
      });
      throw error;
    } finally {
      flushPromise = null;
    }
  })();

  return flushPromise;
}

export async function flushPendingRequestSync() {
  return flushPendingOperations();
}

export async function refreshRequestMirror() {
  await refreshLocalMirror();
}

export function subscribeToRequestSync(listener) {
  bindBrowserEvents();
  syncListeners.add(listener);
  listener({ ...syncState });
  return () => {
    syncListeners.delete(listener);
  };
}

export function getRequestSyncState() {
  bindBrowserEvents();
  return { ...syncState };
}

export async function getRequestsPage(page = 1, size = 6, status = "") {
  bindBrowserEvents();

  if (pendingOperations.length) {
    return fallbackPage(page, size, status);
  }

  try {
    const response = await api.get("/requests", {
      params: {
        page,
        size,
        ...(status ? { status } : {}),
      },
    });
    patchSyncState({
      isOfflineMode: false,
      serverReachable: true,
      lastError: "",
    });
    refreshLocalMirror().catch(() => {});
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      patchSyncState({
        isOfflineMode: true,
        serverReachable: false,
        lastError: "Server unreachable. Showing the client-memory request list instead.",
      });
      return fallbackPage(page, size, status);
    }
    throw error;
  }
}

export async function getRequests(options = {}) {
  const page = await getRequestsPage(1, options.size || 250, options.status || "");
  return page.items;
}

export async function getRequest(id) {
  bindBrowserEvents();

  if (pendingOperations.length) {
    return getRequestFromMemory(id);
  }

  try {
    await flushPendingOperations();
    const response = await api.get(`/requests/${id}`);
    patchSyncState({
      isOfflineMode: false,
      serverReachable: true,
      lastError: "",
    });
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      patchSyncState({
        isOfflineMode: true,
        serverReachable: false,
        lastError: "Server unreachable. Showing the locally cached request details.",
      });
      return getRequestFromMemory(id);
    }
    throw error;
  }
}

export async function createRequest(payload) {
  bindBrowserEvents();

  try {
    const response = await api.post("/requests", payload);
    await refreshLocalMirror();
    patchSyncState({
      isOfflineMode: false,
      serverReachable: true,
      lastSyncAt: new Date().toISOString(),
      lastError: "",
    });
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      const local = await createRequestFromMemory(payload);
      queueCreate(local.id, payload);
      return local;
    }
    throw error;
  }
}

export async function updateRequest(id, payload) {
  bindBrowserEvents();

  try {
    const response = await api.put(`/requests/${id}`, payload);
    await refreshLocalMirror();
    patchSyncState({
      isOfflineMode: false,
      serverReachable: true,
      lastSyncAt: new Date().toISOString(),
      lastError: "",
    });
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      const local = await updateRequestFromMemory(id, payload);
      queueUpdate(local.id, {
        standId: local.standId,
        requestedVolume: local.requestedVolume,
        reason: local.reason,
      });
      return local;
    }
    throw error;
  }
}

export async function cancelRequest(id) {
  bindBrowserEvents();

  try {
    await api.delete(`/requests/${id}`);
    await refreshLocalMirror();
    patchSyncState({
      isOfflineMode: false,
      serverReachable: true,
      lastSyncAt: new Date().toISOString(),
      lastError: "",
    });
  } catch (error) {
    if (isNetworkFailure(error)) {
      await deleteRequestFromMemory(id);
      queueDelete(id);
      return;
    }
    throw error;
  }
}

export async function reviewRequest(id, payload) {
  try {
    const response = await api.put(`/requests/${id}/review`, payload);
    await refreshLocalMirror();
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return reviewRequestFromMemory(id, payload);
    }
    throw error;
  }
}

export async function approveRequest(id, payload) {
  try {
    const response = await api.put(`/requests/${id}/approve`, payload);
    await refreshLocalMirror();
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return approveRequestFromMemory(id, payload);
    }
    throw error;
  }
}

export async function rejectRequest(id, payload) {
  try {
    const response = await api.put(`/requests/${id}/reject`, payload);
    await refreshLocalMirror();
    return response.data;
  } catch (error) {
    if (isNetworkFailure(error)) {
      return rejectRequestFromMemory(id, payload);
    }
    throw error;
  }
}
