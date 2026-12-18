import { useEffect, useState } from "react";
import { apiFetch } from "../api/client.js";
import Alert from "../components/Alert.jsx";
import { formatPrice } from "../utils/format.js";

/** Τα διαθέσιμα πακέτα συνδρομής (δημόσιο: GET /api/plans?activeOnly=true). */
export default function PlansPage() {
  const [plans, setPlans] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    apiFetch("/api/plans?activeOnly=true").then(setPlans).catch(setError);
  }, []);

  return (
    <section>
      <div className="page-header">
        <h1>Πακέτα συνδρομής</h1>
        <p className="muted">Για ενεργοποίηση συνδρομής επικοινωνήστε με τη γραμματεία του γυμναστηρίου.</p>
      </div>

      <Alert error={error} />
      {!plans && !error && <p className="muted">Φόρτωση...</p>}

      <div className="plan-grid">
        {plans?.map((plan) => (
          <article key={plan.id} className="card plan-card">
            <h3>{plan.name}</h3>
            <div className="plan-price">{formatPrice(plan.price)}</div>
            <p className="muted">{plan.durationDays} ημέρες</p>
            {plan.description && <p>{plan.description}</p>}
          </article>
        ))}
      </div>
    </section>
  );
}
