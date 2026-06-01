import { beforeEach, describe, expect, it } from "vitest";
import { setStoredSession } from "../utils/storage";
import {
  approveRequest,
  createMarkingVisit,
  createRequest,
  deleteRequest,
  getExploitationLots,
  getMarkingVisits,
  getRequest,
  getRequests,
  login,
  resetInMemoryAppData,
  reviewRequest,
  updateRequest,
} from "./inMemoryApp";

async function signInAs(email) {
  const session = await login({ email, password: "Password123!" });
  setStoredSession(session);
  return session;
}

describe("inMemoryApp", () => {
  beforeEach(() => {
    resetInMemoryAppData();
  });

  it("supports contractor CRUD entirely in memory", async () => {
    await signInAs("contractor@forestapp.ro");

    const before = await getRequests();
    const created = await createRequest({
      forestId: 1,
      standId: 11,
      requestedVolume: 90,
      reason: "Selective thinning along the roadside parcel for access safety.",
    });

    expect((await getRequests())).toHaveLength(before.length + 1);
    expect(created.status).toBe("SUBMITTED");

    await updateRequest(created.id, {
      standId: 12,
      requestedVolume: 80,
      reason: "Adjusted volume after the field crew refined the intervention area.",
    });

    const updated = await getRequest(created.id);
    expect(updated.standId).toBe(12);
    expect(updated.requestedVolume).toBe(80);

    await deleteRequest(created.id);
    expect((await getRequests()).some((request) => request.id === created.id)).toBe(false);
  });

  it("lets the ocol review, schedule, and approve contractor requests", async () => {
    await signInAs("ocol@forestapp.ro");

    await reviewRequest(1001, {
      adjustedVolume: 120,
      reviewerNotes: "Volume lowered after district validation.",
    });

    let reviewed = await getRequest(1001);
    expect(reviewed.status).toBe("UNDER_REVIEW");
    expect(reviewed.requestedVolume).toBe(120);

    await createMarkingVisit({
      requestId: 1001,
      scheduledAt: "2026-04-02T10:00",
      status: "SCHEDULED",
    });

    reviewed = await getRequest(1001);
    expect(reviewed.status).toBe("MARKING_SCHEDULED");
    expect((await getMarkingVisits()).some((visit) => visit.requestId === 1001)).toBe(true);

    const lotsBefore = await getExploitationLots();
    await approveRequest(1006, {
      adjustedVolume: 55,
      reviewerNotes: "Approved with a reduced extraction cap.",
    });

    const lotsAfter = await getExploitationLots();
    expect(lotsAfter).toHaveLength(lotsBefore.length + 1);
  });
});
