import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

/**
 * «Φύλακας» σελίδων στο frontend (το αντίστοιχο του SecurityConfig στο backend).
 * - Μη συνδεδεμένος χρήστης → στη σελίδα σύνδεσης (και μετά επιστρέφει εδώ)
 * - Συνδεδεμένος με λάθος ρόλο → στην αρχική
 *
 * ΣΗΜΑΝΤΙΚΟ: αυτό είναι μόνο για την εμπειρία του χρήστη. Η πραγματική ασφάλεια είναι στο backend,
 * γιατί ο κώδικας του browser μπορεί να τον αλλάξει οποιοσδήποτε.
 */
export default function ProtectedRoute({ roles, children }) {
  const { user } = useAuth();
  const location = useLocation();

  if (!user) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  if (roles && !roles.includes(user.role)) {
    return <Navigate to="/" replace />;
  }
  return children;
}
