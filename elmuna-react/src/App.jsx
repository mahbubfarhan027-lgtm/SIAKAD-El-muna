import { Navigate, Route, Routes } from "react-router";
import ProtectedRoute from "./components/ProtectedRoute";
import LoginPage from "./pages/LoginPage";
import SiswaDashboard from "./pages/SiswaDashboard";
import GuruDashboard from "./pages/GuruDashboard";
import PrintPage from "./pages/PrintPage";

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        path="/siswa"
        element={
          <ProtectedRoute allowedRole="SISWA">
            <SiswaDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/guru"
        element={
          <ProtectedRoute allowedRole="GURU">
            <GuruDashboard />
          </ProtectedRoute>
        }
      />
      <Route path="/print" element={<PrintPage />} />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}