import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext.jsx";
import App from "./App.jsx";
import "./index.css";

// Σημείο εκκίνησης: «κρεμάμε» την εφαρμογή React στο <div id="root"> του index.html.
// - BrowserRouter: πλοήγηση ανάμεσα σε σελίδες χωρίς reload (/login, /schedule, ...)
// - AuthProvider: κρατά τον συνδεδεμένο χρήστη και το JWT, διαθέσιμα σε όλα τα components
createRoot(document.getElementById("root")).render(
  <StrictMode>
    <BrowserRouter>
      <AuthProvider>
        <App />
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>
);
