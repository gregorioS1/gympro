import { useEffect, useState } from "react";
import { apiFetch } from "../../api/client.js";
import { useAuth } from "../../context/AuthContext.jsx";
import Alert from "../../components/Alert.jsx";
import SessionBookings from "../../components/SessionBookings.jsx";
import { formatDateTime } from "../../utils/format.js";

/**
 * Τα μαθήματα του trainer (GET /api/sessions/trainer/{id}).
 * Με κλικ σε ένα μάθημα βλέπει τις κρατήσεις και σημειώνει παρουσίες.
 */
export default function TrainerSessionsPage() {
  const { user } = useAuth();
  const [sessions, setSessions] = useState(null);
  const [openSessionId, setOpenSessionId] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    apiFetch(`/api/sessions/trainer/${user.userId}`).then(setSessions).catch(setError);
  }, [user.userId]);

  const toggle = (id) => setOpenSessionId((current) => (current === id ? null : id));

  return (
    <section>
      <div className="page-header">
        <h1>Τα μαθήματά μου</h1>
        <p className="muted">Επιλέξτε ένα μάθημα για να δείτε τις κρατήσεις και να σημειώσετε παρουσίες.</p>
      </div>

      <Alert error={error} />
      {!sessions && !error && <p className="muted">Φόρτωση...</p>}
      {sessions?.length === 0 && <p className="muted">Δεν σας έχουν ανατεθεί μαθήματα.</p>}

      <div className="stack">
        {sessions?.map((session) => (
          <div key={session.id} className="card">
            <button type="button" className="session-row" onClick={() => toggle(session.id)}>
              <span>
                <strong>{session.classTypeName}</strong>
                <span className="muted"> · {formatDateTime(session.startTime)} · {session.room}</span>
              </span>
              <span className="spots">
                {session.capacity - session.availableSpots}/{session.capacity} κρατήσεις
                {openSessionId === session.id ? " ▲" : " ▼"}
              </span>
            </button>
            {openSessionId === session.id && <SessionBookings session={session} />}
          </div>
        ))}
      </div>
    </section>
  );
}
