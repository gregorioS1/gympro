import { useEffect, useState } from "react";
import { apiFetch } from "../api/client.js";
import Alert from "./Alert.jsx";
import StatusBadge from "./StatusBadge.jsx";
import { formatDateTime } from "../utils/format.js";

/**
 * Η λίστα κρατήσεων ενός μαθήματος, με κουμπί «Παρών» (για trainer και admin).
 * GET /api/bookings/session/{id} και PATCH /api/bookings/{id}/attend
 */
export default function SessionBookings({ session }) {
  const [bookings, setBookings] = useState(null);
  const [error, setError] = useState(null);

  const sessionStarted = new Date(session.startTime) <= new Date();

  useEffect(() => {
    apiFetch(`/api/bookings/session/${session.id}`)
      .then(setBookings)
      .catch(setError);
  }, [session.id]);

  const markAttended = async (bookingId) => {
    setError(null);
    try {
      const updated = await apiFetch(`/api/bookings/${bookingId}/attend`, { method: "PATCH" });
      // Αντικαθιστούμε μόνο την κράτηση που άλλαξε
      setBookings((current) => current.map((b) => (b.id === updated.id ? updated : b)));
    } catch (err) {
      setError(err);
    }
  };

  if (!bookings && !error) return <p className="muted">Φόρτωση κρατήσεων...</p>;

  return (
    <div className="session-bookings">
      <Alert error={error} onClose={() => setError(null)} />
      {bookings?.length === 0 && <p className="muted">Δεν υπάρχουν κρατήσεις.</p>}
      {bookings?.length > 0 && (
        <table className="table">
          <thead>
            <tr>
              <th>Μέλος</th>
              <th>Κράτηση</th>
              <th>Κατάσταση</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {bookings.map((booking) => (
              <tr key={booking.id}>
                <td>{booking.memberFullName}</td>
                <td>{formatDateTime(booking.bookedAt)}</td>
                <td><StatusBadge status={booking.status} /></td>
                <td className="text-right">
                  {booking.status === "BOOKED" && (
                    <button
                      type="button"
                      className="btn btn-small"
                      onClick={() => markAttended(booking.id)}
                      disabled={!sessionStarted}
                      title={sessionStarted ? "" : "Η παρουσία σημειώνεται αφού ξεκινήσει το μάθημα"}
                    >
                      Παρών
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
