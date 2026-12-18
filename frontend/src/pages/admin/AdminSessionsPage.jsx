import { useCallback, useEffect, useState } from "react";
import { apiFetch } from "../../api/client.js";
import Alert from "../../components/Alert.jsx";
import SessionBookings from "../../components/SessionBookings.jsx";
import { formatDateTime, toLocalDateTimeString } from "../../utils/format.js";

const EMPTY_FORM = { classTypeId: "", trainerId: "", startTime: "", capacity: 15, room: "" };

/**
 * Διαχείριση μαθημάτων (admin):
 * - νέο μάθημα: POST /api/sessions (το backend ελέγχει ότι ο trainer δεν έχει άλλο μάθημα την ίδια ώρα)
 * - πρόγραμμα 30 ημερών με τις κρατήσεις κάθε μαθήματος
 */
export default function AdminSessionsPage() {
  const [sessions, setSessions] = useState(null);
  const [classTypes, setClassTypes] = useState([]);
  const [trainers, setTrainers] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [openSessionId, setOpenSessionId] = useState(null);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  const loadSessions = useCallback(async () => {
    const from = new Date();
    from.setHours(0, 0, 0, 0);
    const to = new Date(from);
    to.setDate(to.getDate() + 30);
    try {
      setSessions(await apiFetch(
        `/api/sessions?from=${toLocalDateTimeString(from)}&to=${toLocalDateTimeString(to)}`));
    } catch (err) {
      setError(err);
    }
  }, []);

  useEffect(() => {
    loadSessions();
    // Οι λίστες για τα dropdowns της φόρμας
    Promise.all([apiFetch("/api/class-types"), apiFetch("/api/users?role=TRAINER")])
      .then(([types, trainerList]) => {
        setClassTypes(types);
        setTrainers(trainerList);
      })
      .catch(setError);
  }, [loadSessions]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    try {
      const created = await apiFetch("/api/sessions", {
        method: "POST",
        body: {
          classTypeId: Number(form.classTypeId),
          trainerId: Number(form.trainerId),
          startTime: `${form.startTime}:00`,     // "2026-12-22T10:00" → "2026-12-22T10:00:00"
          capacity: Number(form.capacity),
          room: form.room,
        },
      });
      setSuccess(`Δημιουργήθηκε: ${created.classTypeName}, ${formatDateTime(created.startTime)}`);
      setForm(EMPTY_FORM);
      await loadSessions();
    } catch (err) {
      setError(err);
    }
  };

  return (
    <section>
      <div className="page-header">
        <h1>Μαθήματα</h1>
      </div>

      <Alert error={error} onClose={() => setError(null)} />
      <Alert type="success" onClose={() => setSuccess(null)}>{success}</Alert>

      <div className="card">
        <h2 className="card-title">Νέο μάθημα</h2>
        <form onSubmit={handleSubmit} className="form form-grid">
          <label>
            Είδος
            <select name="classTypeId" value={form.classTypeId} onChange={handleChange} required>
              <option value="">Επιλέξτε...</option>
              {classTypes.map((t) => (
                <option key={t.id} value={t.id}>{t.name} ({t.durationMinutes}')</option>
              ))}
            </select>
          </label>
          <label>
            Trainer
            <select name="trainerId" value={form.trainerId} onChange={handleChange} required>
              <option value="">Επιλέξτε...</option>
              {trainers.map((t) => (
                <option key={t.id} value={t.id}>{t.firstName} {t.lastName}</option>
              ))}
            </select>
          </label>
          <label>
            Έναρξη
            <input type="datetime-local" name="startTime" value={form.startTime} onChange={handleChange} required />
          </label>
          <label>
            Θέσεις
            <input type="number" name="capacity" min="1" max="100" value={form.capacity}
                   onChange={handleChange} required />
          </label>
          <label>
            Αίθουσα
            <input name="room" value={form.room} onChange={handleChange} maxLength={50} />
          </label>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary">Δημιουργία</button>
          </div>
        </form>
      </div>

      <h2 className="section-title">Πρόγραμμα 30 ημερών</h2>
      {!sessions && !error && <p className="muted">Φόρτωση...</p>}
      {sessions?.length === 0 && <p className="muted">Δεν υπάρχουν μαθήματα.</p>}
      <div className="stack">
        {sessions?.map((session) => (
          <div key={session.id} className="card">
            <button type="button" className="session-row"
                    onClick={() => setOpenSessionId(openSessionId === session.id ? null : session.id)}>
              <span>
                <strong>{session.classTypeName}</strong>
                <span className="muted"> · {formatDateTime(session.startTime)} · {session.trainerFullName}
                  {session.room ? ` · ${session.room}` : ""}</span>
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
