import { useCallback, useEffect, useState } from "react";
import { apiFetch } from "../../api/client.js";
import Alert from "../../components/Alert.jsx";
import { formatPrice } from "../../utils/format.js";

const EMPTY_FORM = { name: "", description: "", durationDays: 30, price: "" };

/**
 * Πακέτα συνδρομής (admin): λίστα όλων (και ανενεργών), νέο πακέτο, απενεργοποίηση (soft delete).
 */
export default function AdminPlansPage() {
  const [plans, setPlans] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState(null);

  const loadPlans = useCallback(() => apiFetch("/api/plans").then(setPlans).catch(setError), []);

  useEffect(() => {
    loadPlans();
  }, [loadPlans]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await apiFetch("/api/plans", {
        method: "POST",
        body: { ...form, durationDays: Number(form.durationDays), price: Number(form.price) },
      });
      setForm(EMPTY_FORM);
      await loadPlans();
    } catch (err) {
      setError(err);
    }
  };

  const deactivate = async (plan) => {
    if (!window.confirm(`Απενεργοποίηση του πακέτου «${plan.name}»; Οι υπάρχουσες συνδρομές δεν επηρεάζονται.`)) return;
    setError(null);
    try {
      await apiFetch(`/api/plans/${plan.id}/deactivate`, { method: "PATCH" });
      await loadPlans();
    } catch (err) {
      setError(err);
    }
  };

  return (
    <section>
      <div className="page-header">
        <h1>Πακέτα συνδρομής</h1>
      </div>

      <Alert error={error} onClose={() => setError(null)} />

      <div className="card">
        <h2 className="card-title">Νέο πακέτο</h2>
        <form onSubmit={handleSubmit} className="form form-grid">
          <label>Όνομα<input name="name" value={form.name} onChange={handleChange} maxLength={50} required /></label>
          <label>Διάρκεια (ημέρες)
            <input type="number" name="durationDays" min="1" value={form.durationDays} onChange={handleChange} required />
          </label>
          <label>Τιμή (€)
            <input type="number" name="price" min="0" step="0.01" value={form.price} onChange={handleChange} required />
          </label>
          <label className="span-2">Περιγραφή
            <input name="description" value={form.description} onChange={handleChange} maxLength={255} />
          </label>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary">Δημιουργία</button>
          </div>
        </form>
      </div>

      <div className="card">
        {!plans && <p className="muted">Φόρτωση...</p>}
        {plans && (
          <table className="table">
            <thead>
              <tr><th>Όνομα</th><th>Διάρκεια</th><th>Τιμή</th><th>Κατάσταση</th><th></th></tr>
            </thead>
            <tbody>
              {plans.map((plan) => (
                <tr key={plan.id} className={plan.active ? "" : "row-muted"}>
                  <td><strong>{plan.name}</strong><div className="muted">{plan.description}</div></td>
                  <td>{plan.durationDays} ημέρες</td>
                  <td>{formatPrice(plan.price)}</td>
                  <td>
                    <span className={`badge ${plan.active ? "badge-active" : "badge-cancelled"}`}>
                      {plan.active ? "Ενεργό" : "Ανενεργό"}
                    </span>
                  </td>
                  <td className="text-right">
                    {plan.active && (
                      <button type="button" className="btn btn-danger btn-small" onClick={() => deactivate(plan)}>
                        Απενεργοποίηση
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </section>
  );
}
