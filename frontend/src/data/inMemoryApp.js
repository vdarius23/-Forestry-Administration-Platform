import { REQUEST_STATUS, ROLES } from "../types/domain";
import { clearStoredSession, getStoredSession } from "../utils/storage";

function clone(value) {
  return JSON.parse(JSON.stringify(value));
}

function createError(message, status = 400) {
  const error = new Error(message);
  error.response = {
    status,
    data: {
      message,
    },
  };
  return error;
}

function isoDate(daysOffset, hoursOffset = 0) {
  const date = new Date();
  date.setDate(date.getDate() + daysOffset);
  date.setHours(date.getHours() + hoursOffset);
  return date.toISOString();
}

function isoDay(daysOffset) {
  return isoDate(daysOffset).slice(0, 10);
}

function createSeedState() {
  return {
    users: [
      {
        id: 1,
        name: "Mihai Contractor",
        email: "contractor@forestapp.ro",
        password: "Password123!",
        role: ROLES.CONTRACTOR,
      },
      {
        id: 2,
        name: "Irina Ocol",
        email: "ocol@forestapp.ro",
        password: "Password123!",
        role: ROLES.OCOL,
      },
      {
        id: 3,
        name: "Andrei Authority",
        email: "authority@forestapp.ro",
        password: "Password123!",
        role: ROLES.AUTHORITY,
      },
    ],
    forests: [
      {
        id: 1,
        code: "RO-BV-001",
        name: "Padurea Ciucas",
        county: "Brasov",
        locality: "Sacele",
        area: 185.4,
        protectionStatus: "Managed production forest",
        ownerId: 1,
        responsibleOcolId: 2,
        stands: [
          {
            id: 11,
            species: "Molid",
            age: 65,
            area: 42.5,
            allowedVolume: 320,
            interventionType: "Conservation thinning",
          },
          {
            id: 12,
            species: "Brad",
            age: 55,
            area: 28.1,
            allowedVolume: 190,
            interventionType: "Sanitation cut",
          },
        ],
      },
      {
        id: 2,
        code: "RO-CJ-008",
        name: "Padurea Apuseni Est",
        county: "Cluj",
        locality: "Huedin",
        area: 132.75,
        protectionStatus: "Mixed protection area",
        ownerId: 1,
        responsibleOcolId: 2,
        stands: [
          {
            id: 21,
            species: "Fag",
            age: 80,
            area: 36,
            allowedVolume: 240,
            interventionType: "Progressive regeneration",
          },
          {
            id: 22,
            species: "Gorun",
            age: 72,
            area: 24.8,
            allowedVolume: 160,
            interventionType: "Selective cut",
          },
        ],
      },
      {
        id: 3,
        code: "RO-TM-010",
        name: "Padurea Banat Sud",
        county: "Timis",
        locality: "Faget",
        area: 98.2,
        protectionStatus: "Biodiversity corridor",
        ownerId: 1,
        responsibleOcolId: 2,
        stands: [
          {
            id: 31,
            species: "Stejar",
            age: 91,
            area: 18.2,
            allowedVolume: 120,
            interventionType: "Habitat restoration",
          },
        ],
      },
    ],
    requests: [
      {
        id: 1001,
        forestId: 1,
        standId: 11,
        requesterId: 1,
        requestedVolume: 150,
        reason: "Selective thinning after pest stress observations in the upper parcel.",
        status: REQUEST_STATUS.SUBMITTED,
        submittedAt: isoDate(-8),
        updatedAt: isoDate(-8),
        reviewerNotes: "",
      },
      {
        id: 1002,
        forestId: 2,
        standId: 21,
        requesterId: 1,
        requestedVolume: 110,
        reason: "Controlled extraction for trail corridor safety and visitor access.",
        status: REQUEST_STATUS.APPROVED,
        submittedAt: isoDate(-14),
        updatedAt: isoDate(-9),
        reviewerNotes: "Volume adjusted after field review.",
      },
      {
        id: 1003,
        forestId: 1,
        standId: 12,
        requesterId: 1,
        requestedVolume: 95,
        reason: "Storm damage recovery intervention after winter crown breakage.",
        status: REQUEST_STATUS.MARKING_SCHEDULED,
        submittedAt: isoDate(-10),
        updatedAt: isoDate(-3),
        reviewerNotes: "Marking required before final authorization.",
      },
      {
        id: 1004,
        forestId: 2,
        standId: 22,
        requesterId: 1,
        requestedVolume: 88,
        reason: "Progressive cleanup for erosion control beside the service road.",
        status: REQUEST_STATUS.UNDER_REVIEW,
        submittedAt: isoDate(-6),
        updatedAt: isoDate(-2),
        reviewerNotes: "Awaiting final district comments.",
      },
      {
        id: 1005,
        forestId: 3,
        standId: 31,
        requesterId: 1,
        requestedVolume: 40,
        reason: "Habitat corridor opening near the restored wet meadow edge.",
        status: REQUEST_STATUS.REJECTED,
        submittedAt: isoDate(-20),
        updatedAt: isoDate(-18),
        reviewerNotes: "Rejected because the protected buffer is too narrow.",
      },
      {
        id: 1006,
        forestId: 2,
        standId: 21,
        requesterId: 1,
        requestedVolume: 60,
        reason: "Remove windfall pockets and rebalance access around the lower ridge.",
        status: REQUEST_STATUS.SUBMITTED,
        submittedAt: isoDate(-4),
        updatedAt: isoDate(-4),
        reviewerNotes: "",
      },
      {
        id: 1007,
        forestId: 1,
        standId: 11,
        requesterId: 1,
        requestedVolume: 70,
        reason: "Finalize sanitation cut already approved in the district plan.",
        status: REQUEST_STATUS.CUTTING_AUTHORIZED,
        submittedAt: isoDate(-30),
        updatedAt: isoDate(-25),
        reviewerNotes: "Authorization mirrored into exploitation workspace.",
      },
    ],
    markingVisits: [
      {
        id: 5001,
        requestId: 1003,
        officialId: 2,
        scheduledAt: isoDate(4),
        status: "SCHEDULED",
      },
    ],
    exploitationLots: [
      {
        id: 7001,
        requestId: 1002,
        forestId: 2,
        contractorId: 1,
        approvedVolume: 110,
        startDate: isoDay(5),
        deadline: isoDay(70),
        status: "PLANNED",
        sourceType: "REQUEST_APPROVAL",
      },
      {
        id: 7002,
        requestId: 1007,
        forestId: 1,
        contractorId: 1,
        approvedVolume: 70,
        startDate: isoDay(-20),
        deadline: isoDay(35),
        status: "ACTIVE",
        sourceType: "CUTTING_AUTHORIZATION",
      },
    ],
    alerts: [
      {
        id: 8001,
        forestId: 1,
        county: "Brasov",
        changeArea: 4.2,
        confidence: 0.81,
        status: "NEW",
        createdAt: isoDate(-2),
      },
      {
        id: 8002,
        forestId: 2,
        county: "Cluj",
        changeArea: 2.8,
        confidence: 0.67,
        status: "UNDER_ANALYSIS",
        createdAt: isoDate(-6),
      },
      {
        id: 8003,
        forestId: 3,
        county: "Timis",
        changeArea: 1.9,
        confidence: 0.73,
        status: "NEW",
        createdAt: isoDate(-1),
      },
    ],
    alertSettings: {
      3: {
        notificationsEnabled: true,
        counties: ["Brasov", "Cluj"],
      },
    },
  };
}

let state = createSeedState();

function userById(id) {
  return state.users.find((user) => user.id === Number(id));
}

function getSessionUser() {
  const session = getStoredSession();
  if (!session) {
    throw createError("You need to sign in first.", 401);
  }
  const user = userById(session.userId);
  if (!user) {
    clearStoredSession();
    throw createError("The active session is no longer valid.", 401);
  }
  return user;
}

function forestById(id) {
  return state.forests.find((forest) => forest.id === Number(id));
}

function standForForest(forest, standId) {
  return forest?.stands.find((stand) => stand.id === Number(standId));
}

function requestById(id) {
  return state.requests.find((request) => request.id === Number(id));
}

function canSeeForest(forest, user) {
  if (user.role === ROLES.AUTHORITY) return true;
  if (user.role === ROLES.CONTRACTOR) return forest.ownerId === user.id;
  return forest.responsibleOcolId === user.id;
}

function visibleForestsFor(user) {
  return state.forests.filter((forest) => canSeeForest(forest, user));
}

function canSeeRequest(request, user) {
  const forest = forestById(request.forestId);
  if (!forest) return false;
  if (user.role === ROLES.AUTHORITY) return true;
  if (user.role === ROLES.CONTRACTOR) return request.requesterId === user.id;
  return forest.responsibleOcolId === user.id;
}

function visibleRequestsFor(user) {
  return state.requests.filter((request) => canSeeRequest(request, user));
}

function toForestSummary(forest) {
  const owner = userById(forest.ownerId);
  const responsibleOcol = userById(forest.responsibleOcolId);
  const totalAllowedVolume = forest.stands.reduce(
    (sum, stand) => sum + Number(stand.allowedVolume),
    0
  );

  return {
    id: forest.id,
    code: forest.code,
    name: forest.name,
    county: forest.county,
    locality: forest.locality,
    area: forest.area,
    protectionStatus: forest.protectionStatus,
    ownerName: owner?.name || "Unknown owner",
    responsibleOcolName: responsibleOcol?.name || "Unknown ocol",
    standCount: forest.stands.length,
    totalAllowedVolume,
    stands: clone(forest.stands),
  };
}

function toRequestResponse(request) {
  const forest = forestById(request.forestId);
  const stand = standForForest(forest, request.standId);
  const requester = userById(request.requesterId);
  const responsibleOcol = userById(forest?.responsibleOcolId);

  return {
    id: request.id,
    forestId: request.forestId,
    forestName: forest?.name || "Unknown forest",
    standId: request.standId,
    standSpecies: stand?.species || "Unknown stand",
    requesterName: requester?.name || "Unknown requester",
    responsibleOcolName: responsibleOcol?.name || "Unknown ocol",
    requestedVolume: request.requestedVolume,
    allowedVolume: stand?.allowedVolume || 0,
    reason: request.reason,
    status: request.status,
    submittedAt: request.submittedAt,
    updatedAt: request.updatedAt,
    reviewerNotes: request.reviewerNotes || "",
  };
}

function toMarkingVisitResponse(visit) {
  const request = requestById(visit.requestId);
  const official = userById(visit.officialId);
  return {
    id: visit.id,
    requestId: visit.requestId,
    officialName: official?.name || "Unknown official",
    scheduledAt: visit.scheduledAt,
    status: visit.status,
    forestName: request ? toRequestResponse(request).forestName : "Unknown forest",
  };
}

function toExploitationLotResponse(lot) {
  const forest = forestById(lot.forestId);
  const contractor = userById(lot.contractorId);
  return {
    id: lot.id,
    requestId: lot.requestId,
    forestName: forest?.name || "Unknown forest",
    contractorName: contractor?.name || "Unknown contractor",
    approvedVolume: lot.approvedVolume,
    startDate: lot.startDate,
    deadline: lot.deadline,
    status: lot.status,
    sourceType: lot.sourceType,
  };
}

function toAlertResponse(alert) {
  const forest = forestById(alert.forestId);
  return {
    id: alert.id,
    forestName: forest?.name || "Unknown forest",
    county: alert.county,
    changeArea: alert.changeArea,
    confidence: alert.confidence,
    status: alert.status,
    createdAt: alert.createdAt,
  };
}

function assertContractor(user) {
  if (user.role !== ROLES.CONTRACTOR) {
    throw createError("Only contractor users can modify cutting requests.", 403);
  }
}

function assertOcol(user) {
  if (user.role !== ROLES.OCOL) {
    throw createError("Only Ocol users can review cutting requests.", 403);
  }
}

function validateRequestPayload(forest, stand, requestedVolume, reason) {
  if (!forest) {
    throw createError("Please choose a forest.");
  }
  if (!stand) {
    throw createError("Please choose a stand.");
  }
  if (!Number.isFinite(requestedVolume) || requestedVolume <= 0) {
    throw createError("Requested volume must be greater than zero.");
  }
  if (requestedVolume > Number(stand.allowedVolume)) {
    throw createError("Requested volume cannot exceed the selected stand limit.");
  }
  if (!reason || reason.trim().length < 10) {
    throw createError("Reason must contain at least 10 characters.");
  }
}

function nextId(collectionName) {
  const currentIds = state[collectionName].map((item) => item.id);
  return currentIds.length ? Math.max(...currentIds) + 1 : 1;
}

export function resetInMemoryAppData() {
  state = createSeedState();
  clearStoredSession();
}

export function hydrateForestsFromServer(forests = []) {
  state.forests = forests.map((forest) => ({
    id: Number(forest.id),
    code: forest.code,
    name: forest.name,
    county: forest.county,
    locality: forest.locality,
    area: Number(forest.area),
    protectionStatus: forest.protectionStatus,
    ownerId: Number(forest.ownerId),
    responsibleOcolId: Number(forest.responsibleOcolId),
    stands: (forest.stands || []).map((stand) => ({
      id: Number(stand.id),
      species: stand.species,
      age: Number(stand.age),
      area: Number(stand.area),
      allowedVolume: Number(stand.allowedVolume),
      interventionType: stand.interventionType,
    })),
  }));
}

export function hydrateRequestsFromServer(requests = []) {
  const session = getStoredSession();
  state.requests = requests.map((request) => ({
    id: Number(request.id),
    forestId: Number(request.forestId),
    standId: Number(request.standId),
    requesterId: Number(request.requesterId || session?.userId || 1),
    requestedVolume: Number(request.requestedVolume),
    reason: request.reason,
    status: request.status,
    submittedAt: request.submittedAt,
    updatedAt: request.updatedAt,
    reviewerNotes: request.reviewerNotes || "",
  }));
}

export async function login(credentials) {
  const user = state.users.find(
    (item) =>
      item.email.toLowerCase() === credentials.email.trim().toLowerCase() &&
      item.password === credentials.password
  );

  if (!user) {
    throw createError("Login failed. Please verify the demo credentials.", 401);
  }

  return {
    userId: user.id,
    name: user.name,
    email: user.email,
    role: user.role,
    token: `demo-token-${user.id}-${Date.now()}`,
  };
}

export async function getForests() {
  const user = getSessionUser();
  return visibleForestsFor(user).map(toForestSummary);
}

export async function getForest(id) {
  const user = getSessionUser();
  const forest = forestById(id);
  if (!forest || !canSeeForest(forest, user)) {
    throw createError("Forest details could not be found.", 404);
  }
  return toForestSummary(forest);
}

export async function getRequests() {
  const user = getSessionUser();
  return visibleRequestsFor(user)
    .sort((left, right) => new Date(right.updatedAt) - new Date(left.updatedAt))
    .map(toRequestResponse);
}

export async function getRequest(id) {
  const user = getSessionUser();
  const request = requestById(id);
  if (!request || !canSeeRequest(request, user)) {
    throw createError("Request details could not be found.", 404);
  }
  return toRequestResponse(request);
}

export async function createRequest(payload) {
  const user = getSessionUser();
  assertContractor(user);

  const forest = forestById(payload.forestId);
  if (!forest || forest.ownerId !== user.id) {
    throw createError("Contractors can create requests only for their own forests.", 403);
  }
  const stand = standForForest(forest, payload.standId);
  const requestedVolume = Number(payload.requestedVolume);
  const reason = payload.reason?.trim() || "";
  validateRequestPayload(forest, stand, requestedVolume, reason);

  const now = new Date().toISOString();
  const request = {
    id: nextId("requests"),
    forestId: forest.id,
    standId: stand.id,
    requesterId: user.id,
    requestedVolume,
    reason,
    status: REQUEST_STATUS.SUBMITTED,
    submittedAt: now,
    updatedAt: now,
    reviewerNotes: "",
  };

  state.requests.push(request);
  return toRequestResponse(request);
}

export async function updateRequest(id, payload) {
  const user = getSessionUser();
  assertContractor(user);

  const request = requestById(id);
  if (!request || request.requesterId !== user.id) {
    throw createError("The request could not be found for editing.", 404);
  }
  if (
    ![REQUEST_STATUS.SUBMITTED, REQUEST_STATUS.UNDER_REVIEW].includes(request.status)
  ) {
    throw createError("Only submitted or under-review requests can be updated.", 400);
  }

  const forest = forestById(request.forestId);
  const stand = standForForest(forest, payload.standId);
  const requestedVolume = Number(payload.requestedVolume);
  const reason = payload.reason?.trim() || "";
  validateRequestPayload(forest, stand, requestedVolume, reason);

  request.standId = stand.id;
  request.requestedVolume = requestedVolume;
  request.reason = reason;
  request.updatedAt = new Date().toISOString();

  return toRequestResponse(request);
}

export async function deleteRequest(id) {
  const user = getSessionUser();
  assertContractor(user);

  const request = requestById(id);
  if (!request || request.requesterId !== user.id) {
    throw createError("The request could not be found for deletion.", 404);
  }

  state.requests = state.requests.filter((item) => item.id !== Number(id));
  state.markingVisits = state.markingVisits.filter(
    (visit) => visit.requestId !== Number(id)
  );
  state.exploitationLots = state.exploitationLots.filter(
    (lot) => lot.requestId !== Number(id)
  );
}

export async function reviewRequest(id, payload) {
  const user = getSessionUser();
  assertOcol(user);

  const request = requestById(id);
  if (!request || !canSeeRequest(request, user)) {
    throw createError("The request could not be loaded for review.", 404);
  }
  const forest = forestById(request.forestId);
  const stand = standForForest(forest, request.standId);
  const adjustedVolume = Number(payload.adjustedVolume);

  validateRequestPayload(forest, stand, adjustedVolume, payload.reviewerNotes || "review");
  request.requestedVolume = adjustedVolume;
  request.reviewerNotes = payload.reviewerNotes?.trim() || "";
  request.status = REQUEST_STATUS.UNDER_REVIEW;
  request.updatedAt = new Date().toISOString();

  return toRequestResponse(request);
}

export async function approveRequest(id, payload) {
  const user = getSessionUser();
  assertOcol(user);

  const request = requestById(id);
  if (!request || !canSeeRequest(request, user)) {
    throw createError("The request could not be approved.", 404);
  }
  const forest = forestById(request.forestId);
  const stand = standForForest(forest, request.standId);
  const adjustedVolume = Number(payload.adjustedVolume);

  validateRequestPayload(forest, stand, adjustedVolume, payload.reviewerNotes || "approval");
  request.requestedVolume = adjustedVolume;
  request.reviewerNotes = payload.reviewerNotes?.trim() || "";
  request.status = REQUEST_STATUS.APPROVED;
  request.updatedAt = new Date().toISOString();

  const existingLot = state.exploitationLots.find((lot) => lot.requestId === request.id);
  if (!existingLot) {
    state.exploitationLots.push({
      id: nextId("exploitationLots"),
      requestId: request.id,
      forestId: request.forestId,
      contractorId: request.requesterId,
      approvedVolume: adjustedVolume,
      startDate: isoDay(5),
      deadline: isoDay(60),
      status: "PLANNED",
      sourceType: "REQUEST_APPROVAL",
    });
  }

  return toRequestResponse(request);
}

export async function rejectRequest(id, payload) {
  const user = getSessionUser();
  assertOcol(user);

  const request = requestById(id);
  if (!request || !canSeeRequest(request, user)) {
    throw createError("The request could not be rejected.", 404);
  }

  request.status = REQUEST_STATUS.REJECTED;
  request.reviewerNotes = payload.reviewerNotes?.trim() || "";
  request.updatedAt = new Date().toISOString();

  return toRequestResponse(request);
}

export async function getMarkingVisits() {
  const user = getSessionUser();
  let visits = state.markingVisits;

  if (user.role === ROLES.CONTRACTOR) {
    visits = visits.filter((visit) => {
      const request = requestById(visit.requestId);
      return request?.requesterId === user.id;
    });
  } else if (user.role === ROLES.OCOL) {
    visits = visits.filter((visit) => visit.officialId === user.id);
  }

  return visits
    .slice()
    .sort((left, right) => new Date(left.scheduledAt) - new Date(right.scheduledAt))
    .map(toMarkingVisitResponse);
}

export async function createMarkingVisit(payload) {
  const user = getSessionUser();
  assertOcol(user);

  const request = requestById(payload.requestId);
  if (!request || !canSeeRequest(request, user)) {
    throw createError("The related request was not found for marking.", 404);
  }
  if (!payload.scheduledAt) {
    throw createError("Please choose a marking visit date.");
  }

  const visit = {
    id: nextId("markingVisits"),
    requestId: request.id,
    officialId: user.id,
    scheduledAt: new Date(payload.scheduledAt).toISOString(),
    status: payload.status || "SCHEDULED",
  };

  state.markingVisits.push(visit);
  request.status = REQUEST_STATUS.MARKING_SCHEDULED;
  request.updatedAt = new Date().toISOString();

  return toMarkingVisitResponse(visit);
}

export async function getExploitationLots() {
  const user = getSessionUser();
  let lots = state.exploitationLots;

  if (user.role === ROLES.CONTRACTOR) {
    lots = lots.filter((lot) => lot.contractorId === user.id);
  } else if (user.role === ROLES.OCOL) {
    lots = lots.filter((lot) => {
      const forest = forestById(lot.forestId);
      return forest?.responsibleOcolId === user.id;
    });
  }

  return lots.map(toExploitationLotResponse);
}

export async function getAlerts(counties = []) {
  const user = getSessionUser();
  let alerts = state.alerts;

  if (user.role === ROLES.CONTRACTOR) {
    alerts = alerts.filter((alert) => {
      const forest = forestById(alert.forestId);
      return forest?.ownerId === user.id;
    });
  } else if (user.role === ROLES.OCOL) {
    alerts = alerts.filter((alert) => {
      const forest = forestById(alert.forestId);
      return forest?.responsibleOcolId === user.id;
    });
  }

  if (counties.length) {
    alerts = alerts.filter((alert) => counties.includes(alert.county));
  }

  return alerts.map(toAlertResponse);
}

export async function getAlertSettings() {
  const user = getSessionUser();
  const settings = state.alertSettings[user.id] || {
    notificationsEnabled: true,
    counties: [],
  };
  return clone(settings);
}

export async function updateAlertSettings(payload) {
  const user = getSessionUser();
  state.alertSettings[user.id] = {
    notificationsEnabled: Boolean(payload.notificationsEnabled),
    counties: clone(payload.counties || []),
  };
  return clone(state.alertSettings[user.id]);
}

function countBy(items, mapper) {
  return items.reduce((accumulator, item) => {
    const key = mapper(item);
    accumulator[key] = (accumulator[key] || 0) + 1;
    return accumulator;
  }, {});
}

function sumBy(items, mapper) {
  return items.reduce((sum, item) => sum + mapper(item), 0);
}

export async function getDashboard(role) {
  const user = getSessionUser();
  const activeRole = role || user.role;
  const forests = visibleForestsFor(user);
  const requests = visibleRequestsFor(user);
  const alerts = await getAlerts();
  const lots = await getExploitationLots();

  const requestsByStatus = countBy(requests, (request) => request.status);
  const volumeBySpecies = requests.reduce((accumulator, request) => {
    const forest = forestById(request.forestId);
    const stand = standForForest(forest, request.standId);
    const key = stand?.species || "Unknown";
    accumulator[key] = (accumulator[key] || 0) + Number(request.requestedVolume);
    return accumulator;
  }, {});

  return {
    role: activeRole,
    totalForests: forests.length,
    totalRequests: requests.length,
    pendingRequests: requests.filter((request) =>
      [
        REQUEST_STATUS.SUBMITTED,
        REQUEST_STATUS.UNDER_REVIEW,
        REQUEST_STATUS.MARKING_SCHEDULED,
      ].includes(request.status)
    ).length,
    totalApprovedVolume: sumBy(lots, (lot) => Number(lot.approvedVolume)),
    totalLots: lots.length,
    totalAlerts: alerts.length,
    approvedRequests: requests.filter((request) =>
      [REQUEST_STATUS.APPROVED, REQUEST_STATUS.CUTTING_AUTHORIZED].includes(
        request.status
      )
    ).length,
    requestsByStatus,
    alertsByCounty: countBy(alerts, (alert) => alert.county),
    volumeBySpecies,
  };
}
