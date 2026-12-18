import { createContext, useCallback, useContext, useEffect, useState } from "react";
import { apiFetch, AUTH_STORAGE_KEY, setUnauthorizedHandler } from "../api/client.js";

/**
 * Το «κοινό κουτί» με τα στοιχεία του συνδεδεμένου χρήστη.
 * Οποιοδήποτε component μπορεί να γράψει: const { user, login, logout } = useAuth();
 *
 * user = { token, userId, username, role }  (όπως το LoginResponseDTO του backend)
 *        ή null αν δεν είναι κανείς συνδεδεμένος.
 */
const AuthContext = createContext(null);

/** Διαβάζει από το token (payload) πότε λήγει. Το payload είναι Base64URL JSON. */
function isTokenExpired(token) {
  try {
    const payload = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    const { exp } = JSON.parse(atob(payload));
    return exp * 1000 < Date.now();     // το exp είναι σε δευτερόλεπτα
  } catch {
    return true;                        // χαλασμένο token: το θεωρούμε ληγμένο
  }
}

/** Φορτώνει τον χρήστη από το localStorage, αν υπάρχει και το token δεν έχει λήξει. */
function loadStoredUser() {
  try {
    const stored = JSON.parse(localStorage.getItem(AUTH_STORAGE_KEY));
    if (stored?.token && !isTokenExpired(stored.token)) return stored;
  } catch {
    /* αγνοούμε χαλασμένα δεδομένα */
  }
  localStorage.removeItem(AUTH_STORAGE_KEY);
  return null;
}

export function AuthProvider({ children }) {
  // Η αρχική τιμή έρχεται από το localStorage: έτσι ο χρήστης μένει συνδεδεμένος και μετά από F5
  const [user, setUser] = useState(loadStoredUser);

  /** Σύνδεση: καλεί το POST /api/auth/login και κρατά την απάντηση. */
  const login = async (username, password) => {
    const data = await apiFetch("/api/auth/login", { method: "POST", body: { username, password } });
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(data));
    setUser(data);
    return data;
  };

  /** Αποσύνδεση: αρκεί να «ξεχάσουμε» το token (ο server δεν κρατά sessions: stateless). */
  const logout = useCallback(() => {
    localStorage.removeItem(AUTH_STORAGE_KEY);
    setUser(null);
  }, []);

  // Αν το backend απαντήσει 401 (έληξε το token), αποσυνδέουμε αυτόματα
  useEffect(() => {
    setUnauthorizedHandler(logout);
  }, [logout]);

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

/** Hook για εύκολη πρόσβαση στο AuthContext. */
// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext);
}
