import { useCallback, useEffect, useState } from "react";
import { apiFetch } from "../../api/client.js";
import Alert from "../../components/Alert.jsx";

const EMPTY_FORM = { name: "", description: "", durationMinutes: 60 };

/**
 * Είδη μαθημάτων (admin): λίστα, νέο είδος, διαγραφή.
 * Το backend απαγορεύει τη διαγραφή είδους που χρησιμοποιείται ήδη σε μαθήματα (409).
 */
export default function AdminClassTypesPage() {
  const [classTypes, setClassTypes] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState(null);

  const load = useCallback(() => apiFetch("/api/class-types").then(setClassTypes).catch(setError), []);

  useEffect(() => {
    load();
  }, [load]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await apiFetch("/api/class-types", {
        method: "POST",
        body: { ...form, durationMinutes: Number(form.durationMinutes) },
      });
      setForm(EMPTY_FORM);
      await load();
    } catch (err) {
      setError(err);
    }
  };

  const remove = async (classType) => {
    if (!window.confirm(`Διαγραφή του είδους «${classType.name}»;`)) return;
    setError(null);
    try {
      await apiFetch(`/api/class-types/${classType.id}`, { method: "DELETE" });
      await load();
    } catch (err) {
      setError(err);
    }
  };

  return (
    <section>
      <div className="page-header">
        <h1>Είδη μαθημάτων</h1>
      </div>

      <Alert error={error} onClose={() => setError(null)} />

      <div className="card">
        <h2 className="card-title">Νέο είδος</h2>
        <form onSubmit={handleSubmit} className="form form-grid">
          <label>Όνομα<input name="name" value={form.name} onChange={handleChange} maxLength={50} required /></label>
          <label>Διάρκεια (λεπτά)
            <input type="number" name="durationMinutes" min="1" max="300" value={form.durationMinutes}
                   onChange={handleChange} required />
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
        {!classTypes && <p className="muted">Φόρτωση...</p>}
        {classTypes && (
          <table className="table">
            <thead>
              <tr><th>Όνομα</th><th>Διάρκεια</th><th>Περιγραφή</th><th></th></tr>
            </thead>
            <tbody>
              {classTypes.map((t) => (
                <tr key={t.id}>
                  <td><strong>{t.name}</strong></td>
                  <td>{t.durationMinutes} λεπτά</td>
                  <td className="muted">{t.description}</td>
                  <td className="text-right">
                    <button type="button" className="btn btn-danger btn-small" onClick={() => remove(t)}>
                      Διαγραφή
                    </button>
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
