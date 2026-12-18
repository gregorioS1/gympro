import { useEffect, useState } from "react";
import { apiFetch } from "../../api/client.js";
import Alert from "../../components/Alert.jsx";
import StatusBadge from "../../components/StatusBadge.jsx";
import { formatDate, toLocalDateString } from "../../utils/format.js";

const EMPTY_TRAINER = { username: "", email: "", password: "", firstName: "", lastName: "" };

/**
 * Μέλη και συνδρομές (admin):
 * - λίστα μελών (GET /api/users?role=MEMBER)
 * - συνδρομές του επιλεγμένου μέλους, νέα συνδρομή και ακύρωση
 * - δημιουργία λογαριασμού trainer (POST /api/users/trainers)
 */
export default function AdminMembersPage() {
  const [members, setMembers] = useState(null);
  const [plans, setPlans] = useState([]);
  const [selected, setSelected] = useState(null);
  const [memberships, setMemberships] = useState([]);
  const [newMembership, setNewMembership] = useState({ planId: "", startDate: toLocalDateString(new Date()) });
  const [trainerForm, setTrainerForm] = useState(EMPTY_TRAINER);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  useEffect(() => {
    Promise.all([apiFetch("/api/users?role=MEMBER"), apiFetch("/api/plans?activeOnly=true")])
      .then(([memberList, planList]) => {
        setMembers(memberList);
        setPlans(planList);
      })
      .catch(setError);
  }, []);

  const selectMember = async (member) => {
    setSelected(member);
    setError(null);
    try {
      setMemberships(await apiFetch(`/api/memberships/member/${member.id}`));
    } catch (err) {
      setError(err);
    }
  };

  const createMembership = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    try {
      await apiFetch("/api/memberships", {
        method: "POST",
        body: { memberId: selected.id, planId: Number(newMembership.planId), startDate: newMembership.startDate },
      });
      setSuccess(`Η συνδρομή για ${selected.firstName} ${selected.lastName} δημιουργήθηκε.`);
      await selectMember(selected);   // ανανέωση της λίστας
    } catch (err) {
      setError(err);                  // π.χ. επικάλυψη με ενεργή συνδρομή (κανόνας 7)
    }
  };

  const cancelMembership = async (membership) => {
    if (!window.confirm(`Ακύρωση της συνδρομής «${membership.planName}»;`)) return;
    setError(null);
    try {
      await apiFetch(`/api/memberships/${membership.id}/cancel`, { method: "PATCH" });
      await selectMember(selected);
    } catch (err) {
      setError(err);
    }
  };

  const createTrainer = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    try {
      const trainer = await apiFetch("/api/users/trainers", { method: "POST", body: trainerForm });
      setSuccess(`Δημιουργήθηκε ο λογαριασμός trainer «${trainer.username}».`);
      setTrainerForm(EMPTY_TRAINER);
    } catch (err) {
      setError(err);
    }
  };

  const handleTrainerChange = (e) => setTrainerForm({ ...trainerForm, [e.target.name]: e.target.value });

  return (
    <section>
      <div className="page-header">
        <h1>Μέλη & συνδρομές</h1>
      </div>

      <Alert error={error} onClose={() => setError(null)} />
      <Alert type="success" onClose={() => setSuccess(null)}>{success}</Alert>

      <div className="two-columns">
        {/* Αριστερά: λίστα μελών */}
        <div className="card">
          <h2 className="card-title">Μέλη</h2>
          {!members && <p className="muted">Φόρτωση...</p>}
          <ul className="select-list">
            {members?.map((member) => (
              <li key={member.id}>
                <button type="button" onClick={() => selectMember(member)}
                        className={selected?.id === member.id ? "active" : ""}>
                  <strong>{member.firstName} {member.lastName}</strong>
                  <span className="muted">{member.username} · {member.email}</span>
                </button>
              </li>
            ))}
          </ul>
        </div>

        {/* Δεξιά: συνδρομές του επιλεγμένου μέλους */}
        <div className="card">
          {!selected ? (
            <p className="muted">Επιλέξτε ένα μέλος για να δείτε τις συνδρομές του.</p>
          ) : (
            <>
              <h2 className="card-title">{selected.firstName} {selected.lastName}</h2>

              <form onSubmit={createMembership} className="form form-inline">
                <select value={newMembership.planId} required
                        onChange={(e) => setNewMembership({ ...newMembership, planId: e.target.value })}>
                  <option value="">Πακέτο...</option>
                  {plans.map((p) => (
                    <option key={p.id} value={p.id}>{p.name} ({p.durationDays} ημ.)</option>
                  ))}
                </select>
                <input type="date" value={newMembership.startDate} required
                       min={toLocalDateString(new Date())}
                       onChange={(e) => setNewMembership({ ...newMembership, startDate: e.target.value })} />
                <button type="submit" className="btn btn-primary">Νέα συνδρομή</button>
              </form>

              {memberships.length === 0 ? (
                <p className="muted">Δεν υπάρχουν συνδρομές.</p>
              ) : (
                <table className="table">
                  <thead>
                    <tr><th>Πακέτο</th><th>Από</th><th>Έως</th><th>Κατάσταση</th><th></th></tr>
                  </thead>
                  <tbody>
                    {memberships.map((m) => (
                      <tr key={m.id}>
                        <td>{m.planName}</td>
                        <td>{formatDate(m.startDate)}</td>
                        <td>{formatDate(m.endDate)}</td>
                        <td><StatusBadge status={m.status} /></td>
                        <td className="text-right">
                          {m.status === "ACTIVE" && (
                            <button type="button" className="btn btn-danger btn-small"
                                    onClick={() => cancelMembership(m)}>Ακύρωση</button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </>
          )}
        </div>
      </div>

      <div className="card">
        <h2 className="card-title">Νέος λογαριασμός trainer</h2>
        <form onSubmit={createTrainer} className="form form-grid">
          <label>Όνομα<input name="firstName" value={trainerForm.firstName} onChange={handleTrainerChange} required /></label>
          <label>Επώνυμο<input name="lastName" value={trainerForm.lastName} onChange={handleTrainerChange} required /></label>
          <label>Username<input name="username" value={trainerForm.username} onChange={handleTrainerChange} required /></label>
          <label>Email<input name="email" type="email" value={trainerForm.email} onChange={handleTrainerChange} required /></label>
          <label>Κωδικός<input name="password" type="password" value={trainerForm.password}
                               onChange={handleTrainerChange} autoComplete="new-password" required /></label>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary">Δημιουργία trainer</button>
          </div>
        </form>
      </div>
    </section>
  );
}
