export function isNetworkFailure(error) {
  return !error?.response;
}

export function paginateItems(items, page = 1, size = 6) {
  const totalItems = items.length;
  const totalPages = Math.max(1, Math.ceil(totalItems / size));
  const safePage = Math.min(Math.max(page, 1), totalPages);
  const start = (safePage - 1) * size;

  return {
    items: items.slice(start, start + size),
    page: safePage,
    size,
    totalItems,
    totalPages,
  };
}
