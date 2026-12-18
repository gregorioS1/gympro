/**
 * Ο «ταχυδρόμος» της εφαρμογής: όλες οι κλήσεις προς το backend περνούν από εδώ.
 * - Προσθέτει αυτόματα το header "Authorization: Bearer <token>" αν ο χρήστης είναι συνδεδεμένος
 * - Μετατρέπει το JSON της απάντησης σε αντικείμενο JavaScript
 * - Αν η απάντηση είναι σφάλμα, πετάει ApiError με το code/message του GlobalExceptionHandler
 */

const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

/** Το κλειδί στο localStorage όπου κρατάμε τα στοιχεία σύνδεσης. */
export const AUTH_STORAGE_KEY = "gympro.auth";

/** Σφάλμα από το API, με τα στοιχεία του ErrorResponseDTO / ValidationErrorResponseDTO. */
export class ApiError extends Error {
  constructor(status, body) {
    super(body?.message ?? `Σφάλμα ${status}`);
    this.status = status;                       // π.χ. 401, 403, 409
    this.code = body?.code ?? null;             // π.χ. "BookingRuleViolation"
    this.fieldErrors = body?.errors ?? null;    // ανά πεδίο, μόνο στο ValidationError (400)
  }
}

/** Διαβάζει το token από το localStorage (ή null). */
function getStoredToken() {
  try {
    return JSON.parse(localStorage.getItem(AUTH_STORAGE_KEY))?.token ?? null;
  } catch {
    return null;
  }
}

/** Τι γίνεται όταν το backend απαντήσει 401 (π.χ. έληξε το token): το ορίζει το AuthContext. */
let unauthorizedHandler = null;
export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler;
}

/**
 * Κάνει ένα αίτημα στο backend.
 *
 * @param {string} path   π.χ. "/api/bookings/me"
 * @param {object} options { method, body }
 * @returns τα δεδομένα της απάντησης (ή null για 204 No Content)
 */
export async function apiFetch(path, { method = "GET", body } = {}) {
  const headers = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";

  const token = getStoredToken();
  if (token) headers["Authorization"] = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(API_URL + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    // Δεν απάντησε καθόλου ο server (π.χ. δεν τρέχει το Spring Boot)
    throw new ApiError(0, { message: "Δεν υπάρχει σύνδεση με τον server. Τρέχει το backend;" });
  }

  if (response.status === 204) return null;              // π.χ. DELETE
  const data = await response.json().catch(() => null);  // κάποιες απαντήσεις δεν έχουν σώμα

  if (!response.ok) {
    // 401 με token σημαίνει ότι το token έληξε ή είναι άκυρο: αποσύνδεση
    if (response.status === 401 && token && !path.startsWith("/api/auth") && unauthorizedHandler) {
      unauthorizedHandler();
    }
    throw new ApiError(response.status, data);
  }
  return data;
}
