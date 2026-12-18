import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { apiFetch } from "../api/client.js";
import { useAuth } from "../context/AuthContext.jsx";
import Alert from "../components/Alert.jsx";

const EMPTY_FORM = { username: "", email: "", password: "", firstName: "", lastName: "" };

/**
 * Εγγραφή νέου μέλους: POST /api/auth/register και μετά αυτόματη σύνδεση.
 * Οι κανόνες (π.χ. κωδικός με κεφαλαίο, πεζό, ψηφίο) ελέγχονται στο backend με @Valid,
 * και τα μηνύματά τους εμφανίζονται εδώ ανά πεδίο.
 */
export default function RegisterPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  if (user) return <Navigate to="/" replace />;

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await apiFetch("/api/auth/register", { method: "POST", body: form });
      await login(form.username, form.password);
      navigate("/plans", { replace: true });
    } catch (err) {
      setError(err);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-card card">
      <h1>Εγγραφή μέλους</h1>
      <p className="muted">Δημιουργήστε λογαριασμό για να κλείνετε θέσεις στα μαθήματα</p>

      <Alert error={error} />

      <form onSubmit={handleSubmit} className="form">
        <div className="form-row">
          <label>
            Όνομα
            <input name="firstName" value={form.firstName} onChange={handleChange} required />
          </label>
          <label>
            Επώνυμο
            <input name="lastName" value={form.lastName} onChange={handleChange} required />
          </label>
        </div>
        <label>
          Username
          <input name="username" value={form.username} onChange={handleChange} autoComplete="username" required />
        </label>
        <label>
          Email
          <input name="email" type="email" value={form.email} onChange={handleChange} autoComplete="email" required />
        </label>
        <label>
          Κωδικός
          <input name="password" type="password" value={form.password} onChange={handleChange}
                 autoComplete="new-password" required />
          <small className="hint">Τουλάχιστον 8 χαρακτήρες, με κεφαλαίο, πεζό και ψηφίο</small>
        </label>
        <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
          {submitting ? "Εγγραφή..." : "Εγγραφή"}
        </button>
      </form>

      <p className="auth-switch">
        Έχετε ήδη λογαριασμό; <Link to="/login">Σύνδεση</Link>
      </p>
    </div>
  );
}
