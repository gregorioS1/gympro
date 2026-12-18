import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { apiFetch } from "../../api/client.js";
import Alert from "../../components/Alert.jsx";
import StatusBadge from "../../components/StatusBadge.jsx";
import { formatDate, toLocalDateString } from "../../utils/format.js";

/** Οι συνδρομές του μέλους (GET /api/memberships/me). */
export default function MyMembershipsPage() {
  const [memberships, setMemberships] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    apiFetch("/api/memberships/me").then(setMemberships).catch(setError);
  }, []);

  // Οι ημερομηνίες "YYYY-MM-DD" συγκρίνονται σωστά και ως κείμενο
  const today = toLocalDateString(new Date());
  const current = memberships?.find(
    (m) => m.status === "ACTIVE" && m.startDate <= today && m.endDate >= today);

  return (
    <section>
      <div className="page-header">
        <h1>Η συνδρομή μου</h1>
      </div>

      <Alert error={error} />
      {!memberships && !error && <p className="muted">Φόρτωση...</p>}

      {memberships && (
        <div className={`card membership-status${current ? " is-active" : ""}`}>
          {current ? (
            <>
              <h2>Ενεργή συνδρομή: {current.planName}</h2>
              <p>Ισχύει έως <strong>{formatDate(current.endDate)}</strong></p>
            </>
          ) : (
            <>
              <h2>Δεν έχετε ενεργή συνδρομή σήμερα</h2>
              <p className="muted">
                Δείτε τα <Link to="/plans">πακέτα</Link> και επικοινωνήστε με τη γραμματεία για ενεργοποίηση.
              </p>
            </>
          )}
        </div>
      )}

      {memberships?.length > 0 && (
        <div className="card">
          <h2 className="card-title">Ιστορικό</h2>
          <table className="table">
            <thead>
              <tr>
                <th>Πακέτο</th>
                <th>Από</th>
                <th>Έως</th>
                <th>Κατάσταση</th>
              </tr>
            </thead>
            <tbody>
              {memberships.map((m) => (
                <tr key={m.id}>
                  <td>{m.planName}</td>
                  <td>{formatDate(m.startDate)}</td>
                  <td>{formatDate(m.endDate)}</td>
                  <td><StatusBadge status={m.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
