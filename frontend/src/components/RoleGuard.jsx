import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";

function defaultPathForRole(role) {
  if (role === "CONTRACTOR") return "/dashboard/contractor";
  if (role === "OCOL") return "/dashboard/ocol";
  if (role === "AUTHORITY") return "/dashboard/authority";
  return "/login";
}

function RoleGuard({ allowedRoles }) {
  const { isAuthenticated, user } = useAuth();
  const location = useLocation();

  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to={defaultPathForRole(user.role)} replace />;
  }

  return <Outlet />;
}

export default RoleGuard;

