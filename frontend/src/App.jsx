import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "./context/AuthContext.jsx";
import Navbar from "./components/Navbar.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import RegisterPage from "./pages/RegisterPage.jsx";
import SchedulePage from "./pages/SchedulePage.jsx";
import PlansPage from "./pages/PlansPage.jsx";
import NotFoundPage from "./pages/NotFoundPage.jsx";
import MyBookingsPage from "./pages/member/MyBookingsPage.jsx";
import MyMembershipsPage from "./pages/member/MyMembershipsPage.jsx";
import TrainerSessionsPage from "./pages/trainer/TrainerSessionsPage.jsx";
import AdminSessionsPage from "./pages/admin/AdminSessionsPage.jsx";
import AdminMembersPage from "./pages/admin/AdminMembersPage.jsx";
import AdminPlansPage from "./pages/admin/AdminPlansPage.jsx";
import AdminClassTypesPage from "./pages/admin/AdminClassTypesPage.jsx";

/** Η αρχική σελίδα εξαρτάται από τον ρόλο. */
function HomeRedirect() {
  const { user } = useAuth();
  if (user?.role === "ADMIN") return <Navigate to="/admin/sessions" replace />;
  if (user?.role === "TRAINER") return <Navigate to="/trainer" replace />;
  return <Navigate to="/schedule" replace />;
}

/**
 * Ο «χάρτης» της εφαρμογής: ποια σελίδα αντιστοιχεί σε κάθε διεύθυνση (route)
 * και ποιοι ρόλοι έχουν πρόσβαση.
 */
export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<HomeRedirect />} />

          {/* Δημόσιες σελίδες */}
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/schedule" element={<SchedulePage />} />
          <Route path="/plans" element={<PlansPage />} />

          {/* Μέλος */}
          <Route path="/my/bookings" element={
            <ProtectedRoute roles={["MEMBER"]}><MyBookingsPage /></ProtectedRoute>} />
          <Route path="/my/memberships" element={
            <ProtectedRoute roles={["MEMBER"]}><MyMembershipsPage /></ProtectedRoute>} />

          {/* Trainer */}
          <Route path="/trainer" element={
            <ProtectedRoute roles={["TRAINER"]}><TrainerSessionsPage /></ProtectedRoute>} />

          {/* Διαχειριστής */}
          <Route path="/admin/sessions" element={
            <ProtectedRoute roles={["ADMIN"]}><AdminSessionsPage /></ProtectedRoute>} />
          <Route path="/admin/members" element={
            <ProtectedRoute roles={["ADMIN"]}><AdminMembersPage /></ProtectedRoute>} />
          <Route path="/admin/plans" element={
            <ProtectedRoute roles={["ADMIN"]}><AdminPlansPage /></ProtectedRoute>} />
          <Route path="/admin/class-types" element={
            <ProtectedRoute roles={["ADMIN"]}><AdminClassTypesPage /></ProtectedRoute>} />

          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  );
}
