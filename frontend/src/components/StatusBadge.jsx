import { BOOKING_STATUS_LABELS, MEMBERSHIP_STATUS_LABELS } from "../utils/format.js";

/** Χρωματιστή «ετικέτα» για την κατάσταση κράτησης ή συνδρομής. */
export default function StatusBadge({ status }) {
  const label = BOOKING_STATUS_LABELS[status] ?? MEMBERSHIP_STATUS_LABELS[status] ?? status;
  return <span className={`badge badge-${status.toLowerCase()}`}>{label}</span>;
}
