import { useNavigate } from "react-router";
import { clearSession } from "../lib/api";

export default function Topbar({ role }) {
  const navigate = useNavigate();

  function handleLogout() {
    clearSession();
    navigate("/login", { replace: true });
  }

  return (
    <header className="topbar">
      <div className="topbar-brand">SIAKAD El-muna</div>
      <div className="topbar-right">
        <span className="role-badge">{role}</span>
        <button type="button" className="btn-outline btn-sm" onClick={handleLogout}>
          Keluar
        </button>
      </div>
    </header>
  );
}