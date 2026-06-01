import {
  hydrateForestsFromServer,
  hydrateRequestsFromServer,
} from "../data/inMemoryApp";
import api from "./api";

let primed = false;

async function fetchAllPages(path, size = 100) {
  const firstResponse = await api.get(path, {
    params: { page: 1, size },
  });
  const firstPage = firstResponse.data;
  const items = [...(firstPage.items || [])];

  for (let page = 2; page <= (firstPage.totalPages || 1); page += 1) {
    const response = await api.get(path, {
      params: { page, size },
    });
    items.push(...(response.data.items || []));
  }

  return items;
}

export function resetServerMirror() {
  primed = false;
}

export async function syncForestsFromServer() {
  const forests = (await fetchAllPages("/forests", 50)).sort(
    (left, right) => Number(left.id) - Number(right.id),
  );
  hydrateForestsFromServer(forests);
  return forests;
}

export async function syncRequestsFromServer() {
  const requests = await fetchAllPages("/requests", 250);
  hydrateRequestsFromServer(requests);
  return requests;
}

export async function primeServerMirror() {
  if (primed) {
    return;
  }
  await syncForestsFromServer();
  await syncRequestsFromServer();
  primed = true;
}
