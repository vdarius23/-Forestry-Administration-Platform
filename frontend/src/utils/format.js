export function formatStatus(status) {
  return status
    ?.toLowerCase()
    .split("_")
    .map((segment) => segment.charAt(0).toUpperCase() + segment.slice(1))
    .join(" ");
}

export function formatDateTime(value) {
  if (!value) return "N/A";
  return new Intl.DateTimeFormat("ro-RO", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(new Date(value));
}

export function formatDate(value) {
  if (!value) return "N/A";
  return new Intl.DateTimeFormat("ro-RO", { dateStyle: "medium" }).format(
    new Date(value)
  );
}

export function formatNumber(value, maximumFractionDigits = 2) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "0";
  }
  return new Intl.NumberFormat("ro-RO", {
    maximumFractionDigits,
  }).format(Number(value));
}

export function toChartData(record = {}) {
  return Object.entries(record).map(([name, value]) => ({ name, value }));
}

export function summarizeRole(role) {
  if (role === "CONTRACTOR") return "Contractor / Exploitant";
  if (role === "OCOL") return "Ocol Silvic";
  if (role === "AUTHORITY") return "Central Authority";
  return role;
}

