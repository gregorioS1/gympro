import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../../api/client.js";
import Alert from "../../components/Alert.jsx";
import StatusBadge from "../../components/StatusBadge.jsx";
import { formatDateTime } from "../../utils/format.js";

const TWO_HOURS_MS = 2 * 60 * 60 * 1000;

/**
 * Οι κρατήσεις του μέλους (GET /api/bookings/me), με ακύρωση (PATCH /api/bookings/{id}/cancel).
 * Το μέλος προκύπτει από το token: δεν στέλνουμε πουθενά id.
 */
export default function MyBookingsPage() {
  const [bookings, setBookings] = useState(null);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  useEffect(() => {
    apiFetch("/api/bookings/me").then(setBookings).catch(setError);
  }, []);

  const cancelBooking = async (booking) => {
    if (!window.confirm(`Ακύρωση της κράτησης για ${booking.classTypeName};`)) return;
    setError(null);
    setSuccess(null);
    try {
      const updated = await apiFetch(`/api/bookings/${booking.id}/cancel`, { method: "PATCH" });
      setBookings((current) => current.map((b) => (b.id === updated.id ? updated : b)));
      setSuccess("Η κράτηση ακυρώθηκε.");
    } catch (err) {
      setError(err);
    }
  };

  const now = Date.now();

  return (
    <section>
      <div className="page-header">
        <h1>Οι κρατήσεις μου</h1>
        <p className="muted">Η ακύρωση επιτρέπεται έως 2 ώρες πριν από την έναρξη του μαθήματος.</p>
      </div>

      <Alert error={error} onClose={() => setError(null)} />
      <Alert type="success" onClose={() => setSuccess(null)}>{success}</Alert>

      {!bookings && !error && <p className="muted">Φόρτωση...</p>}
      {bookings?.length === 0 && (
        <div className="card empty-state">
          <p>Δεν έχετε κάνει ακόμα κράτηση.</p>
          <Link to="/schedule" className="btn btn-primary">Δείτε το πρόγραμμα</Link>
        </div>
      )}

      {bookings?.length > 0 && (
        <div className="card">
          <table className="table">
            <thead>
              <tr>
                <th>Μάθημα</th>
                <th>Ημερομηνία</th>
                <th>Trainer</th>
                <th>Αίθουσα</th>
                <th>Κατάσταση</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {bookings.map((booking) => {
                const canCancel = booking.status === "BOOKED"
                    && new Date(booking.sessionStartTime).getTime() - now > TWO_HOURS_MS;
                return (
                  <tr key={booking.id}>
                    <td><strong>{booking.classTypeName}</strong></td>
                    <td>{formatDateTime(booking.sessionStartTime)}</td>
                    <td>{booking.trainerFullName}</td>
                    <td>{booking.room}</td>
                    <td><StatusBadge status={booking.status} /></td>
                    <td className="text-right">
                      {canCancel && (
                        <button type="button" className="btn btn-danger btn-small"
                                onClick={() => cancelBooking(booking)}>
                          Ακύρωση
                        </button>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
