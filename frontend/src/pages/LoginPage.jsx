import { useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import Alert from "../components/Alert.jsx";

/** Σελίδα σύνδεσης: στέλνει username/κωδικό στο POST /api/auth/login. */
export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  // Η «κατάσταση» (state) της φόρμας: κάθε αλλαγή ξαναζωγραφίζει τη σελίδα
  const [form, setForm] = useState({ username: "", password: "" });
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  // Αν είναι ήδη συνδεδεμένος, δεν έχει νόημα να δει τη φόρμα
  if (user) return <Navigate to="/" replace />;

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();               // να μην κάνει reload η σελίδα
    setError(null);
    setSubmitting(true);
    try {
      await login(form.username, form.password);
      // Επιστροφή στη σελίδα που ζήτησε (αν τον έστειλε εδώ το ProtectedRoute)
      navigate(location.state?.from ?? "/", { replace: true });
    } catch (err) {
      setError(err);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-card card">
      <h1>Σύνδεση</h1>
      <p className="muted">Καλώς ήρθατε στο GymPro</p>

      <Alert error={error} />

      <form onSubmit={handleSubmit} className="form">
        <label>
          Username
          <input name="username" value={form.username} onChange={handleChange} autoComplete="username" required />
        </label>
        <label>
          Κωδικός
          <input name="password" type="password" value={form.password} onChange={handleChange}
                 autoComplete="current-password" required />
        </label>
        <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
          {submitting ? "Σύνδεση..." : "Σύνδεση"}
        </button>
      </form>

      <p className="auth-switch">
        Δεν έχετε λογαριασμό; <Link to="/register">Εγγραφή</Link>
      </p>
    </div>
  );
}
