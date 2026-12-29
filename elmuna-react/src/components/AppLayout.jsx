import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import { clearSession } from "../lib/api";
import { IconBrand, IconLogout, IconMenu, IconX } from "./Icons";

function getInitials(name) {
  if (!name) return "EM";
  const parts = String(name).trim().split(/\s+/);
  return (parts[0][0] + (parts[1]?.[0] || "")).toUpperCase();
}

export default function AppLayout({
  roleLabel,
  userName,
  groups,
  activeTab,
  onSelectTab,
  children,
}) {
  const navigate = useNavigate();
  const [drawerOpen, setDrawerOpen] = useState(false);

  const flatItems = groups.flatMap((g) => g.items);
  const currentItem = flatItems.find((i) => i.id === activeTab) || flatItems[0];
  const todayLabel = new Date().toLocaleDateString("id-ID", {
    weekday: "long",
    day: "numeric",
    month: "long",
    year: "numeric",
  });

  useEffect(() => {
    function onKeyDown(e) {
      if (e.key === "Escape") setDrawerOpen(false);
    }
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, []);

  function handleSelect(tabId) {
    onSelectTab(tabId);
    setDrawerOpen(false);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function handleLogout() {
    clearSession();
    navigate("/login", { replace: true });
  }

  return (
    <div className="app-shell">
      {drawerOpen && (
        <div
          className="sidebar-backdrop"
          onClick={() => setDrawerOpen(false)}
          aria-hidden="true"
        />
      )}

      <aside className={`sidebar ${drawerOpen ? "open" : ""}`}>
        <div className="sidebar-brand">
          <div className="brand-mark-wrap">
            <div className="brand-mark">
              <IconBrand size={19} />
            </div>
            <div>
              <div className="brand-title">SIAKAD El-muna</div>
              <div className="brand-sub">Portal Akademik</div>
            </div>
          </div>
          <button
            type="button"
            className="sidebar-close"
            onClick={() => setDrawerOpen(false)}
            aria-label="Tutup menu"
          >
            <IconX size={18} />
          </button>
        </div>

        <div className="sidebar-profile">
          <div className="avatar">{getInitials(userName)}</div>
          <div className="sidebar-profile-meta">
            <div className="sidebar-profile-name">{userName || "Pengguna"}</div>
            <div className="sidebar-profile-role">{roleLabel}</div>
          </div>
        </div>

        <nav className="sidebar-nav" aria-label="Menu utama">
          {groups.map((group) => (
            <div key={group.label}>
              <div className="nav-group-label">{group.label}</div>
              {group.items.map((item) => {
                const Icon = item.icon;
                const isActive = item.id === activeTab;
                return (
                  <button
                    key={item.id}
                    type="button"
                    className={`nav-item ${isActive ? "active" : ""}`}
                    onClick={() => handleSelect(item.id)}
                  >
                    <Icon size={17} />
                    <span className="nav-item-text">{item.label}</span>
                    {item.badge > 0 && (
                      <span className="nav-badge">{item.badge}</span>
                    )}
                  </button>
                );
              })}
            </div>
          ))}
        </nav>

        <div className="sidebar-footer">
          <button type="button" className="nav-logout" onClick={handleLogout}>
            <IconLogout size={17} />
            <span>Keluar</span>
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              type="button"
              className="menu-toggle"
              onClick={() => setDrawerOpen(true)}
              aria-label="Buka menu"
            >
              <IconMenu size={18} />
            </button>
            <div className="topbar-title">{currentItem?.label || "Dashboard"}</div>
          </div>
          <div className="topbar-date">{todayLabel}</div>
        </header>

        <main className="content-wrap">{children}</main>
      </div>
    </div>
  );
}