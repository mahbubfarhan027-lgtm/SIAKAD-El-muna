import { useState } from "react";
import { Navigate, useNavigate } from "react-router";
import { apiFetch, getToken, getUser, saveSession } from "../lib/api";
import { IconBrand, IconCheck, IconEye, IconEyeOff } from "../components/Icons";

export default function LoginPage() {
  const navigate = useNavigate();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const existingToken = getToken();
  const existingUser = getUser();
  if (existingToken && existingUser) {
    if (existingUser.role === "GURU") return <Navigate to="/guru" replace />;
    if (existingUser.role === "SISWA") return <Navigate to="/siswa" replace />;
  }

  function fillDemo(userVal, passVal) {
    setUsername(userVal);
    setPassword(passVal);
    setError("");
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const data = await apiFetch("/auth/login", {
        method: "POST",
        body: JSON.stringify({ username: username.trim(), password }),
      });

      const role = data?.user?.role;
      if (role !== "GURU" && role !== "SISWA") {
        setError(
          "Akun ADMIN_TU dikelola melalui aplikasi kasir desktop (elmuna-Desktop)."
        );
        return;
      }

      saveSession(data.token, data.user);
      navigate(role === "GURU" ? "/guru" : "/siswa", { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-split">
      <section className="login-hero">
        <div className="login-hero-brand">
          <div className="login-hero-mark">
            <IconBrand size={22} />
          </div>
          <span>SIAKAD El-muna</span>
        </div>

        <div className="login-hero-body">
          <h1>Portal Akademik & Layanan Siswa Terpadu</h1>
          <p>
            Akses jadwal, presensi, nilai rapor, serta status pembayaran SPP
            secara langsung dalam satu tempat.
          </p>
          <ul className="login-features">
            <li>
              <IconCheck size={17} /> Sinkronisasi pembayaran real-time dari kasir TU
            </li>
            <li>
              <IconCheck size={17} /> Rekap presensi & tindak lanjut Surat Peringatan (SK)
            </li>
            <li>
              <IconCheck size={17} /> Cetak kuitansi dan dokumen SK siap simpan PDF
            </li>
          </ul>
        </div>

        <div className="login-hero-foot">
          Yayasan Pendidikan El-muna
        </div>
      </section>

      <main className="login-panel">
        <section className="login-form-card">
          <h2>Masuk ke Akun</h2>
          <p className="card-subtitle" style={{ marginBottom: 20 }}>
            Gunakan NIS untuk siswa atau NIP untuk guru dan wali kelas.
          </p>

          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="username">Username (NIS / NIP)</label>
              <input
                id="username"
                type="text"
                placeholder="Masukkan NIS atau NIP"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                autoComplete="username"
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="password">Password</label>
              <div className="password-input-wrap">
                <input
                  id="password"
                  type={showPassword ? "text" : "password"}
                  placeholder="Masukkan password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                />
                <button
                  type="button"
                  className="password-toggle"
                  onClick={() => setShowPassword((v) => !v)}
                  aria-label="Tampilkan atau sembunyikan password"
                >
                  {showPassword ? <IconEyeOff size={17} /> : <IconEye size={17} />}
                </button>
              </div>
            </div>

            <button type="submit" className="btn-primary btn-full" disabled={loading}>
              {loading ? "Memproses..." : "Masuk"}
            </button>
          </form>

          <div className="demo-box">
            <div className="demo-title">Klik Cepat Akun Uji Coba</div>
            <div className="demo-chips">
              <button
                type="button"
                className="demo-chip"
                onClick={() => fillDemo("2026001", "siswa123")}
              >
                <span>Siswa</span>
                <code>2026001 / siswa123</code>
              </button>
              <button
                type="button"
                className="demo-chip"
                onClick={() => fillDemo("198705122020011001", "guru123")}
              >
                <span>Wali Kelas</span>
                <code>198705122020011001</code>
              </button>
              <button
                type="button"
                className="demo-chip"
                onClick={() => fillDemo("198903182021022002", "guru123")}
              >
                <span>Guru Mapel</span>
                <code>198903182021022002</code>
              </button>
            </div>
          </div>
        </section>
      </main>
    </div>
  );
}