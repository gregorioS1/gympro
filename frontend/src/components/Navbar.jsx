import { NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import { ROLE_LABELS } from "../utils/format.js";

/** Τα links του μενού ανά ρόλο: κάθε χρήστης βλέπει μόνο ό,τι τον αφορά. */
const LINKS = {
  GUEST: [
    { to: "/schedule", label: "Πρόγραμμα" },
    { to: "/plans", label: "Πακέτα" },
  ],
  MEMBER: [
    { to: "/schedule", label: "Πρόγραμμα" },
    { to: "/my/bookings", label: "Οι κρατήσεις μου" },
    { to: "/my/memberships", label: "Η συνδρομή μου" },
    { to: "/plans", label: "Πακέτα" },
  ],
  TRAINER: [
    { to: "/trainer", label: "Τα μαθήματά μου" },
    { to: "/schedule", label: "Πρόγραμμα" },
  ],
  ADMIN: [
    { to: "/admin/sessions", label: "Μαθήματα" },
    { to: "/admin/members", label: "Μέλη & συνδρομές" },
    { to: "/admin/plans", label: "Πακέτα" },
    { to: "/admin/class-types", label: "Είδη μαθημάτων" },
  ],
};

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const links = LINKS[user?.role ?? "GUEST"];

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to="/" className="brand">
          <img src="/favicon.svg" alt="" width="28" height="28" />
          GymPro
        </NavLink>

        <nav className="nav-links">
          {links.map((link) => (
            <NavLink key={link.to} to={link.to} className="nav-link">
              {link.label}
            </NavLink>
          ))}
        </nav>

        <div className="nav-user">
          {user ? (
            <>
              <span className="nav-username">
                {user.username} <span className="role-tag">{ROLE_LABELS[user.role]}</span>
              </span>
              <button type="button" className="btn btn-ghost" onClick={handleLogout}>Αποσύνδεση</button>
            </>
          ) : (
            <>
              <NavLink to="/login" className="btn btn-ghost">Σύνδεση</NavLink>
              <NavLink to="/register" className="btn btn-primary">Εγγραφή</NavLink>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
