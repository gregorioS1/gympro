import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <div className="card empty-state">
      <h1>404</h1>
      <p className="muted">Η σελίδα δεν βρέθηκε.</p>
      <Link to="/" className="btn btn-primary">Αρχική</Link>
    </div>
  );
}
