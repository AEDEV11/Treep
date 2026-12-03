export function formatDate(value: number | null): string {
  if (!value) return "Not submitted";
  return new Intl.DateTimeFormat("en-PH", { day: "numeric", month: "short", year: "numeric", timeZone: "Asia/Manila" }).format(new Date(value));
}

export function formatDateTime(value: number): string {
  return new Intl.DateTimeFormat("en-PH", { day: "numeric", month: "short", year: "numeric", hour: "numeric", minute: "2-digit", timeZone: "Asia/Manila" }).format(new Date(value));
}

export function initialsFor(value: string): string {
  const parts = value.trim().split(/\s+/).filter(Boolean);
  return (parts.length > 1 ? `${parts[0][0]}${parts[1][0]}` : parts[0]?.slice(0, 2) || "AP").toUpperCase();
}

export function normalizeCategory(value: string): string {
  return value.toLowerCase().replace(/[^a-z0-9]/g, "");
}

export function formatBytes(value: number): string {
  return value >= 1024 * 1024 ? `${(value / 1024 / 1024).toFixed(1)} MB` : `${Math.max(1, Math.round(value / 1024))} KB`;
}
