import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function ProtectedRoute({
  children,
  adminOnly = false
}) {
  const { isAuthenticated, isAdmin } = useAuth();

  // Block users without a valid, unexpired session
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  // Block customers from accessing admin pages
  if (adminOnly && !isAdmin) {
    return <Navigate to="/" replace />;
  }

  // Allow authorized users
  return children;
}