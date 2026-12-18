/**
 * Βοηθητικές συναρτήσεις μορφοποίησης ημερομηνιών και ποσών (στα ελληνικά).
 * Το backend στέλνει LocalDateTime ως "2026-12-21T18:00:00" και LocalDate ως "2026-12-21".
 */

const pad = (n) => String(n).padStart(2, "0");

/** "2026-12-21T18:00:00" → "Δευ 21/12, 18:00" (24ωρη μορφή, όπως συνηθίζεται στην Ελλάδα) */
export function formatDateTime(value) {
  if (!value) return "";
  return new Date(value).toLocaleString("el-GR", {
    weekday: "short", day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit", hourCycle: "h23",
  });
}

/** "2026-12-21T18:00:00" → "18:00" */
export function formatTime(value) {
  if (!value) return "";
  return new Date(value).toLocaleTimeString("el-GR", { hour: "2-digit", minute: "2-digit", hourCycle: "h23" });
}

/** "2026-12-21T18:00:00" → "Δευτέρα 21 Δεκεμβρίου" */
export function formatDayHeading(value) {
  return new Date(value).toLocaleDateString("el-GR", { weekday: "long", day: "numeric", month: "long" });
}

/** "2026-12-21" → "21/12/2026" (χωρίς new Date, για να μη «μετακινηθεί» η μέρα λόγω ζώνης ώρας) */
export function formatDate(value) {
  if (!value) return "";
  const [y, m, d] = value.split("-");
  return `${d}/${m}/${y}`;
}

/** 39.9 → "39,90 €" */
export function formatPrice(value) {
  return Number(value).toLocaleString("el-GR", { style: "currency", currency: "EUR" });
}

/** Date → "2026-12-21T00:00:00" (τοπική ώρα, όπως το LocalDateTime της Java) */
export function toLocalDateTimeString(date) {
  return `${toLocalDateString(date)}T${pad(date.getHours())}:${pad(date.getMinutes())}:00`;
}

/** Date → "2026-12-21" */
export function toLocalDateString(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

/** Ελληνικές ετικέτες για τις τιμές των enums του backend. */
export const ROLE_LABELS = { ADMIN: "Διαχειριστής", TRAINER: "Trainer", MEMBER: "Μέλος" };
export const BOOKING_STATUS_LABELS = { BOOKED: "Ενεργή", CANCELLED: "Ακυρωμένη", ATTENDED: "Παρών" };
export const MEMBERSHIP_STATUS_LABELS = { ACTIVE: "Ενεργή", CANCELLED: "Ακυρωμένη" };
