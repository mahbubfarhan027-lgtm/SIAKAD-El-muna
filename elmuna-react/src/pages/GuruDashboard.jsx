import { useCallback, useEffect, useMemo, useState } from "react";
import AppLayout from "../components/AppLayout";
import ChangePasswordCard from "../components/ChangePasswordCard";
import EmptyState from "../components/EmptyState";
import ToastContainer from "../components/ToastContainer";
import GuruPresensiPanel from "../components/guru/GuruPresensiPanel";
import GuruNilaiPanel from "../components/guru/GuruNilaiPanel";
import GuruWaliKelasPanel from "../components/guru/GuruWaliKelasPanel";
import {
  IconAlert,
  IconAward,
  IconBook,
  IconCalendar,
  IconCheckSquare,
  IconHome,
  IconUser,
  IconUsers,
} from "../components/Icons";
import { apiFetch, getUser } from "../lib/api";
import { useToast } from "../lib/useToast";

export default function GuruDashboard() {
  const currentUser = getUser();
  const { toasts, showToast, dismiss } = useToast();
  const [activeTab, setActiveTab] = useState("ringkasan");

  const [guru, setGuru] = useState(null);
  const [jadwalList, setJadwalList] = useState([]);
  const [waliData, setWaliData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [profileErr, setProfileErr] = useState("");
  const [jadwalErr, setJadwalErr] = useState("");

  const loadWaliRekap = useCallback(async () => {
    try {
      const data = await apiFetch("/akademik/guru/wali-kelas/rekap");
      setWaliData(data);
    } catch (err) {
      showToast(err.message, "error");
    }
  }, [showToast]);

  useEffect(() => {
    let active = true;
    async function loadInitial() {
      setLoading(true);
      const [rGuru, rJadwal, rWali] = await Promise.allSettled([
        apiFetch("/guru/me"),
        apiFetch("/akademik/guru/jadwal"),
        apiFetch("/akademik/guru/wali-kelas/rekap"),
      ]);
      if (!active) return;

      if (rGuru.status === "fulfilled") setGuru(rGuru.value);
      else setProfileErr(rGuru.reason.message);

      if (rJadwal.status === "fulfilled") setJadwalList(rJadwal.value || []);
      else setJadwalErr(rJadwal.reason.message);

      if (rWali.status === "fulfilled") setWaliData(rWali.value);
      setLoading(false);
    }
    loadInitial();
    return () => {
      active = false;
    };
  }, []);

  const kelasCount = useMemo(
    () => new Set(jadwalList.map((j) => `${j.jenjang}-${j.kelas}`)).size,
    [jadwalList]
  );
  const mapelCount = useMemo(
    () => new Set(jadwalList.map((j) => j.mapelId)).size,
    [jadwalList]
  );

  const navGroups = [
    {
      label: "Utama",
      items: [{ id: "ringkasan", label: "Ringkasan", icon: IconHome }],
    },
    {
      label: "Akademik",
      items: [
        { id: "jadwal", label: "Jadwal Mengajar", icon: IconCalendar },
        { id: "presensi", label: "Input Presensi", icon: IconCheckSquare },
        { id: "nilai", label: "Input Nilai", icon: IconAward },
      ],
    },
    ...(waliData?.isWaliKelas
      ? [
          {
            label: "Perwalian",
            items: [
              {
                id: "wali",
                label: "Wali Kelas & SK",
                icon: IconUsers,
                badge: waliData.jumlahPerluSk || 0,
              },
            ],
          },
        ]
      : []),
    {
      label: "Akun",
      items: [{ id: "profil", label: "Profil & Keamanan", icon: IconUser }],
    },
  ];

  return (
    <AppLayout
      roleLabel={waliData?.isWaliKelas ? "Wali Kelas & Guru" : "Guru Mapel"}
      userName={guru?.namaLengkap || currentUser?.username}
      groups={navGroups}
      activeTab={activeTab}
      onSelectTab={setActiveTab}
    >
      <ToastContainer toasts={toasts} onDismiss={dismiss} />

      {/* RINGKASAN */}
      {activeTab === "ringkasan" && (
        <>
          <section className="card hero-card">
            <div className="hero-kicker">
              {waliData?.isWaliKelas
                ? `Wali Kelas ${waliData.jenjang} ${waliData.kelas}`
                : "Portal Guru"}
            </div>
            <h2>
              {loading
                ? "Menyiapkan dashboard guru..."
                : `Assalamu'alaikum, ${guru?.namaLengkap || currentUser?.username}`}
            </h2>
            <p>
              Kelola presensi kehadiran, penilaian siswa, serta monitoring perwalian
              dengan lebih cepat dan teratur.
            </p>
          </section>

          {waliData?.isWaliKelas && waliData.jumlahPerluSk > 0 && (
            <div className="alert alert-warning">
              <span>
                Ada <strong>{waliData.jumlahPerluSk} siswa</strong> perwalian dengan
                Alpa lebih dari 3 yang perlu diterbitkan SK.
              </span>
              <button
                type="button"
                className="btn-danger"
                onClick={() => setActiveTab("wali")}
              >
                Tindak Lanjuti
              </button>
            </div>
          )}

          {loading ? (
            <div className="kpi-grid">
              <div className="skeleton skeleton-card" />
              <div className="skeleton skeleton-card" />
              <div className="skeleton skeleton-card" />
            </div>
          ) : (
            <div className="kpi-grid">
              <div className="kpi-card">
                <div className="kpi-icon">
                  <IconCalendar size={21} />
                </div>
                <div>
                  <div className="kpi-label">Jadwal Mengajar</div>
                  <div className="kpi-value">{jadwalList.length} Sesi</div>
                </div>
              </div>
              <div className="kpi-card">
                <div className="kpi-icon success">
                  <IconUsers size={21} />
                </div>
                <div>
                  <div className="kpi-label">Kelas Diampu</div>
                  <div className="kpi-value">{kelasCount} Kelas</div>
                </div>
              </div>
              <div className="kpi-card">
                <div className="kpi-icon">
                  <IconBook size={21} />
                </div>
                <div>
                  <div className="kpi-label">Mata Pelajaran</div>
                  <div className="kpi-value">{mapelCount} Mapel</div>
                </div>
              </div>
              {waliData?.isWaliKelas && (
                <div className="kpi-card">
                  <div
                    className={`kpi-icon ${
                      waliData.jumlahPerluSk > 0 ? "danger" : "success"
                    }`}
                  >
                    <IconAlert size={21} />
                  </div>
                  <div>
                    <div className="kpi-label">Siswa Perlu SK</div>
                    <div
                      className={`kpi-value ${
                        waliData.jumlahPerluSk > 0 ? "danger" : "success"
                      }`}
                    >
                      {waliData.jumlahPerluSk} Siswa
                    </div>
                  </div>
                </div>
              )}
            </div>
          )}

          <section className="card">
            <div className="card-header">
              <div>
                <h2>Akses Cepat</h2>
                <p className="card-subtitle">Pilih aktivitas akademik yang ingin dikerjakan.</p>
              </div>
            </div>
            <div className="quick-grid">
              <button type="button" className="quick-btn" onClick={() => setActiveTab("presensi")}>
                <IconCheckSquare size={20} />
                <span>
                  <span className="quick-btn-title">Input Presensi</span>
                  <span className="quick-btn-desc">Catat kehadiran pertemuan</span>
                </span>
              </button>
              <button type="button" className="quick-btn" onClick={() => setActiveTab("nilai")}>
                <IconAward size={20} />
                <span>
                  <span className="quick-btn-title">Input Nilai</span>
                  <span className="quick-btn-desc">Tugas, UTS, dan UAS</span>
                </span>
              </button>
              <button type="button" className="quick-btn" onClick={() => setActiveTab("jadwal")}>
                <IconCalendar size={20} />
                <span>
                  <span className="quick-btn-title">Jadwal Mengajar</span>
                  <span className="quick-btn-desc">{jadwalList.length} jadwal aktif</span>
                </span>
              </button>
              {waliData?.isWaliKelas && (
                <button type="button" className="quick-btn" onClick={() => setActiveTab("wali")}>
                  <IconUsers size={20} />
                  <span>
                    <span className="quick-btn-title">Wali Kelas & SK</span>
                    <span className="quick-btn-desc">
                      {waliData.totalSiswa} siswa perwalian
                    </span>
                  </span>
                </button>
              )}
            </div>
          </section>
        </>
      )}

      {/* JADWAL */}
      {activeTab === "jadwal" && (
        <section className="card">
          <div className="card-header">
            <div>
              <h2>Jadwal Mengajar Saya</h2>
              <p className="card-subtitle">
                Daftar hari, jam, mata pelajaran, dan ruang kelas mengajar.
              </p>
            </div>
          </div>
          {jadwalErr && <div className="alert alert-error">{jadwalErr}</div>}
          {jadwalList.length === 0 ? (
            <EmptyState
              title="Belum ada jadwal mengajar"
              description="Jadwal akan muncul setelah ditetapkan bagian kurikulum."
            />
          ) : (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Hari</th>
                    <th>Jam</th>
                    <th>Mata Pelajaran</th>
                    <th>Kelas</th>
                    <th>Ruang</th>
                    <th>Semester</th>
                  </tr>
                </thead>
                <tbody>
                  {jadwalList.map((j) => (
                    <tr key={j.id}>
                      <td><strong>{j.hari}</strong></td>
                      <td className="mono">{j.jamMulai} – {j.jamSelesai}</td>
                      <td>{j.namaMapel} ({j.kodeMapel})</td>
                      <td>{j.jenjang} {j.kelas}</td>
                      <td>{j.ruangan}</td>
                      <td>{j.semester}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {/* Tetap terpasang di DOM agar input belum tersimpan tidak hilang saat ganti menu */}
      <div className={activeTab === "presensi" ? "" : "tab-hidden"}>
        <GuruPresensiPanel
          jadwalList={jadwalList}
          onSaved={loadWaliRekap}
          onToast={showToast}
        />
      </div>

      <div className={activeTab === "nilai" ? "" : "tab-hidden"}>
        <GuruNilaiPanel jadwalList={jadwalList} onToast={showToast} />
      </div>

      <div className={activeTab === "wali" ? "" : "tab-hidden"}>
        <GuruWaliKelasPanel
          waliData={waliData}
          onReload={loadWaliRekap}
          onToast={showToast}
        />
      </div>

      {/* PROFIL & KEAMANAN */}
      {activeTab === "profil" && (
        <>
          <section className="card">
            <div className="card-header">
              <div>
                <h2>Profil Guru</h2>
                <p className="card-subtitle">Data kepegawaian dan kontak terdaftar Anda.</p>
              </div>
            </div>
            {profileErr && <div className="alert alert-error">{profileErr}</div>}
            <div className="info-grid">
              <div className="info-item">
                <div className="info-label">NIP</div>
                <div className="info-value mono">{guru?.nip || "-"}</div>
              </div>
              <div className="info-item">
                <div className="info-label">Nama Lengkap</div>
                <div className="info-value">{guru?.namaLengkap || "-"}</div>
              </div>
              <div className="info-item">
                <div className="info-label">Bidang Studi</div>
                <div className="info-value">{guru?.bidangStudi || "-"}</div>
              </div>
              <div className="info-item">
                <div className="info-label">Jenis Kelamin</div>
                <div className="info-value">
                  {guru?.jenisKelamin === "L"
                    ? "Laki-laki"
                    : guru?.jenisKelamin === "P"
                    ? "Perempuan"
                    : "-"}
                </div>
              </div>
              <div className="info-item">
                <div className="info-label">Email</div>
                <div className="info-value">{guru?.email || "-"}</div>
              </div>
              <div className="info-item">
                <div className="info-label">No. HP</div>
                <div className="info-value mono">{guru?.noHp || "-"}</div>
              </div>
            </div>
          </section>

          <ChangePasswordCard onToast={showToast} />
        </>
      )}
    </AppLayout>
  );
}