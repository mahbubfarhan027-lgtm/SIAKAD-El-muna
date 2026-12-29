import { Navigate } from "react-router";
import { getToken, getUser } from "../lib/api";

export default function ProtectedRoute({ allowedRole, children }) {
  const token = getToken();
  const user = getUser();

  if (!token || !user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRole && user.role !== allowedRole) {
    const target =
      user.role === "GURU"
        ? "/guru"
        : user.role === "SISWA"
        ? "/siswa"
        : "/login";
    return <Navigate to={target} replace />;
  }

  return children;
}