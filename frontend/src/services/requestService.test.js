import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";

const apiMock = {
  get: vi.fn(),
  post: vi.fn(),
  put: vi.fn(),
  delete: vi.fn(),
};

const memoryMock = {
  approveRequest: vi.fn(),
  createRequest: vi.fn(),
  deleteRequest: vi.fn(),
  getRequest: vi.fn(),
  getRequests: vi.fn(),
  rejectRequest: vi.fn(),
  reviewRequest: vi.fn(),
  updateRequest: vi.fn(),
};

const mirrorMock = {
  syncForestsFromServer: vi.fn(),
  syncRequestsFromServer: vi.fn(),
};

vi.mock("./api", () => ({
  default: apiMock,
}));

vi.mock("../data/inMemoryApp", () => memoryMock);

vi.mock("./serverMirror", () => mirrorMock);

describe("requestService", () => {
  beforeEach(() => {
    vi.resetModules();
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("falls back to client memory and queues request creation when the server is unreachable", async () => {
    apiMock.post.mockRejectedValueOnce(new Error("network down"));
    memoryMock.createRequest.mockResolvedValueOnce({
      id: 4001,
      forestId: 1,
      standId: 11,
      requestedVolume: 80,
      reason: "Offline queued request for silver support.",
      status: "SUBMITTED",
    });

    const { createRequest, getRequestSyncState } = await import("./requestService");

    const result = await createRequest({
      forestId: 1,
      standId: 11,
      requestedVolume: 80,
      reason: "Offline queued request for silver support.",
    });

    expect(result.id).toBe(4001);
    expect(memoryMock.createRequest).toHaveBeenCalledTimes(1);
    expect(getRequestSyncState()).toMatchObject({
      isOfflineMode: true,
      serverReachable: false,
      pendingCount: 1,
    });
  });

  it("returns the server page when the API is reachable", async () => {
    apiMock.get.mockResolvedValueOnce({
      data: {
        items: [{ id: 1001, forestName: "Padurea Ciucas" }],
        page: 1,
        size: 6,
        totalItems: 7,
        totalPages: 2,
      },
    });
    mirrorMock.syncForestsFromServer.mockResolvedValueOnce([]);
    mirrorMock.syncRequestsFromServer.mockResolvedValueOnce([]);

    const { getRequestsPage } = await import("./requestService");
    const result = await getRequestsPage(1, 6);

    expect(result.totalItems).toBe(7);
    expect(result.items).toHaveLength(1);
    expect(apiMock.get).toHaveBeenCalledWith("/requests", {
      params: { page: 1, size: 6 },
    });
  });
});
