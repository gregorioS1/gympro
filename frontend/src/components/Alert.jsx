/**
 * Μήνυμα επιτυχίας ή σφάλματος.
 * Για σφάλματα δέχεται το ApiError: δείχνει το μήνυμα και, αν υπάρχουν, τα λάθη ανά πεδίο (400).
 */
export default function Alert({ type = "error", error, children, onClose }) {
  if (!error && !children) return null;

  return (
    <div className={`alert alert-${type}`} role={type === "error" ? "alert" : "status"}>
      <div>
        {children ?? error?.message}
        {error?.fieldErrors && (
          <ul className="alert-list">
            {Object.entries(error.fieldErrors).map(([field, message]) => (
              <li key={field}>{message}</li>
            ))}
          </ul>
        )}
      </div>
      {onClose && (
        <button type="button" className="alert-close" onClick={onClose} aria-label="Κλείσιμο">×</button>
      )}
    </div>
  );
}
