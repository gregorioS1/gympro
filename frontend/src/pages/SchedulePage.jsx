import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import Alert from "../components/Alert.jsx";
import { formatDayHeading, formatTime, toLocalDateTimeString } from "../utils/format.js";

const DAYS_AHEAD = 14;

/** Ομαδοποιεί τα μαθήματα ανά μέρα: { "2026-12-21": [...], ... } */
function groupByDay(sessions) {
  return sessions.reduce((groups, session) => {
    const day = session.startTime.slice(0, 10);
    (groups[day] ??= []).push(session);
    return groups;
  }, {});
}

/**
 * Το πρόγραμμα μαθημάτων των επόμενων 14 ημερών (δημόσιο: GET /api/sessions).
 * Ένα συνδεδεμένο μέλος βλέπει και κουμπί «Κράτηση» (POST /api/bookings).
 */
export default function SchedulePage() {
  const { user } = useAuth();
  const isMember = user?.role === "MEMBER";

  const [sessions, setSessions] = useState(null);
  const [bookedSessionIds, setBookedSessionIds] = useState(new Set());
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  const [busyId, setBusyId] = useState(null);

  /** Φέρνει το πρόγραμμα και (για μέλος) τις ενεργές κρατήσεις του. */
  const loadData = useCallback(async () => {
    const from = new Date();
    from.setHours(0, 0, 0, 0);
    const to = new Date(from);
    to.setDate(to.getDate() + DAYS_AHEAD);

    try {
      const query = `from=${toLocalDateTimeString(from)}&to=${toLocalDateTimeString(to)}`;
      const [sessionList, myBookings] = await Promise.all([
        apiFetch(`/api/sessions?${query}`),
        isMember ? apiFetch("/api/bookings/me") : Promise.resolve([]),
      ]);
      setSessions(sessionList);
      setBookedSessionIds(new Set(
        myBookings.filter((b) => b.status === "BOOKED").map((b) => b.sessionId)));
    } catch (err) {
      setError(err);
    }
  }, [isMember]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const bookSession = async (session) => {
    setError(null);
    setSuccess(null);
    setBusyId(session.id);
    try {
      await apiFetch("/api/bookings", { method: "POST", body: { sessionId: session.id } });
      setSuccess(`Η θέση σας στο ${session.classTypeName} κλείστηκε!`);
      await loadData();     // ανανέωση των ελεύθερων θέσεων
    } catch (err) {
      setError(err);        // π.χ. «Το μάθημα είναι γεμάτο» ή «Δεν υπάρχει ενεργή συνδρομή»
    } finally {
      setBusyId(null);
    }
  };

  const now = new Date();
  const days = sessions ? Object.entries(groupByDay(sessions)) : [];

  return (
    <section>
      <div className="page-header">
        <h1>Πρόγραμμα μαθημάτων</h1>
        <p className="muted">Οι επόμενες {DAYS_AHEAD} μέρες</p>
      </div>

      <Alert error={error} onClose={() => setError(null)} />
      <Alert type="success" onClose={() => setSuccess(null)}>{success}</Alert>

      {!user && (
        <div className="callout">
          <Link to="/login">Συνδεθείτε</Link> ή <Link to="/register">κάντε εγγραφή</Link> για να κλείσετε θέση.
        </div>
      )}

      {!sessions && !error && <p className="muted">Φόρτωση...</p>}
      {sessions?.length === 0 && <p className="muted">Δεν υπάρχουν προγραμματισμένα μαθήματα.</p>}

      {days.map(([day, daySessions]) => (
        <div key={day} className="day-group">
          <h2 className="day-heading">{formatDayHeading(day)}</h2>
          <div className="session-grid">
            {daySessions.map((session) => {
              const isBooked = bookedSessionIds.has(session.id);
              const isFull = session.availableSpots <= 0;
              const hasStarted = new Date(session.startTime) <= now;

              return (
                <article key={session.id} className={`card session-card${isBooked ? " is-booked" : ""}`}>
                  <div className="session-time">
                    {formatTime(session.startTime)} – {formatTime(session.endTime)}
                  </div>
                  <h3>{session.classTypeName}</h3>
                  <p className="muted">{session.trainerFullName} · {session.room}</p>
                  <div className="session-footer">
                    <span className={`spots${isFull ? " spots-full" : ""}`}>
                      {isFull ? "Γεμάτο" : `${session.availableSpots}/${session.capacity} θέσεις`}
                    </span>
                    {isMember && (
                      isBooked ? (
                        <span className="badge badge-booked">Έχετε κράτηση</span>
                      ) : (
                        <button
                          type="button"
                          className="btn btn-primary btn-small"
                          onClick={() => bookSession(session)}
                          disabled={isFull || hasStarted || busyId === session.id}
                        >
                          {busyId === session.id ? "..." : "Κράτηση"}
                        </button>
                      )
                    )}
                  </div>
                </article>
              );
            })}
          </div>
        </div>
      ))}
    </section>
  );
}
