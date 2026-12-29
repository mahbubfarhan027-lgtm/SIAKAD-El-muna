import { useState } from "react";
import { apiFetch } from "../lib/api";
import { IconEye, IconEyeOff } from "./Icons";

export default function ChangePasswordCard({ onToast }) {
  const [passwordLama, setPasswordLama] = useState("");
  const [passwordBaru, setPasswordBaru] = useState("");
  const [showLama, setShowLama] = useState(false);
  const [showBaru, setShowBaru] = useState(false);
  const [saving, setSaving] = useState(false);
  const [alert, setAlert] = useState(null);

  async function handleSubmit(e) {
    e.preventDefault();
    setAlert(null);
    setSaving(true);
    try {
      const res = await apiFetch("/auth/password", {
        method: "PUT",
        body: JSON.stringify({ passwordLama, passwordBaru }),
      });
      const msg = res?.message || "Password berhasil diperbarui.";
      setAlert({ type: "success", text: msg });
      if (onToast) onToast(msg, "success");
      setPasswordLama("");
      setPasswordBaru("");
    } catch (err) {
      setAlert({ type: "error", text: err.message });
      if (onToast) onToast(err.message, "error");
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="card">
      <div className="card-header">
        <div>
          <h2>Keamanan Akun</h2>
          <p className="card-subtitle">
            Perbarui password secara berkala (minimal 6 karakter).
          </p>
        </div>
      </div>

      {alert && (
        <div className={`alert alert-${alert.type}`} role="alert">
          {alert.text}
        </div>
      )}

      <form className="password-form" onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="passwordLama">Password Lama</label>
          <div className="password-input-wrap">
            <input
              id="passwordLama"
              type={showLama ? "text" : "password"}
              value={passwordLama}
              onChange={(e) => setPasswordLama(e.target.value)}
              required
            />
            <button
              type="button"
              className="password-toggle"
              onClick={() => setShowLama((v) => !v)}
              aria-label="Tampilkan atau sembunyikan password lama"
            >
              {showLama ? <IconEyeOff size={17} /> : <IconEye size={17} />}
            </button>
          </div>
        </div>
        <div className="form-group">
          <label htmlFor="passwordBaru">Password Baru</label>
          <div className="password-input-wrap">
            <input
              id="passwordBaru"
              type={showBaru ? "text" : "password"}
              minLength={6}
              value={passwordBaru}
              onChange={(e) => setPasswordBaru(e.target.value)}
              required
            />
            <button
              type="button"
              className="password-toggle"
              onClick={() => setShowBaru((v) => !v)}
              aria-label="Tampilkan atau sembunyikan password baru"
            >
              {showBaru ? <IconEyeOff size={17} /> : <IconEye size={17} />}
            </button>
          </div>
        </div>
        <button type="submit" className="btn-primary" disabled={saving}>
          {saving ? "Menyimpan..." : "Simpan Password Baru"}
        </button>
      </form>
    </section>
  );
}