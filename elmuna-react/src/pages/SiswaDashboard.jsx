import { useEffect, useMemo, useState } from "react";
import AppLayout from "../components/AppLayout";
import ChangePasswordCard from "../components/ChangePasswordCard";
import EmptyState from "../components/EmptyState";
import ToastContainer from "../components/ToastContainer";
import {
  IconAlert,
  IconAward,
  IconBook,
  IconCalendar,
  IconCheckSquare,
  IconHome,
  IconPrinter,
  IconUser,
  IconWallet,
} from "../components/Icons";
import { apiFetch, getUser, openPrintPreview } from "../lib/api";
import { formatRupiah, formatTanggal, getNamaTagihan } from "../lib/format";
import { useToast } from "../lib/useToast";

function PresensiBadge({ status }) {
  if (status === "HADIR") return <span className="status-badge status-lunas">Hadir</span>;
  if (status === "SAKIT") return <span className="status-badge status-cicil">Sakit</span>;
  if (status === "IZIN") return <span className="status-badge status-cicil">Izin</span>;
  return <span className="status-badge status-belum">Alpa</span>;
}

function TagihanBadge({ status }) {
  const s = (status || "").toUpperCase();
  if (s === "LUNAS") return <span className="status-badge status-lunas">Lunas</span>;
  if (s === "CICIL") return <span className="status-badge status-cicil">Cicil</span>;
  return <span className="status-badge status-belum">Belum Lunas</span>;
}

export default function SiswaDashboard() {
  const currentUser = getUser();
  const { toasts, showToast, dismiss } = useToast();
  const [activeTab, setActiveTab] = useState("ringkasan");

  const [profile, setProfile] = useState(null);
  const [skList, setSkList] = useState([]);
  const [jadwal, setJadwal] = useState([]);
  const [presensi, setPresensi] = useState({
    ringkasan: { hadir: 0, sakit: 0, izin: 0, alpa: 0, peringatanAlpa: false },
    riwayat: [],
  });
  const [nilai, setNilai] = useState([]);
  const [tagihan, setTagihan] = useState([]);
  const [pembayaran, setPembayaran] = useState([]);
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;

    async function loadAll() {
      setLoading(true);
      const [rProfile, rSk, rJadwal, rPresensi, rNilai, rTagihan, rBayar] =
        await Promise.allSettled([
          apiFetch("/siswa/me"),
          apiFetch("/akademik/siswa/sk"),
          apiFetch("/akademik/siswa/jadwal"),
          apiFetch("/akademik/siswa/presensi"),
          apiFetch("/akademik/siswa/nilai"),
          apiFetch("/tagihan/me"),
          apiFetch("/pembayaran/me"),
        ]);

      if (!active) return;

      const nextErrors = {};
      if (rProfile.status === "fulfilled") setProfile(rProfile.value);
      else nextErrors.profile = rProfile.reason.message;

      if (rSk.status === "fulfilled") setSkList(rSk.value || []);
      if (rJadwal.status === "fulfilled") setJadwal(rJadwal.value || []);
      else nextErrors.jadwal = rJadwal.reason.message;

      if (rPresensi.status === "fulfilled" && rPresensi.value) setPresensi(rPresensi.value);
      else if (rPresensi.status === "rejected") nextErrors.presensi = rPresensi.reason.message;

      if (rNilai.status === "fulfilled") setNilai(rNilai.value || []);
      else nextErrors.nilai = rNilai.reason.message;

      if (rTagihan.status === "fulfilled") setTagihan(rTagihan.value || []);
      else nextErrors.tagihan = rTagihan.reason.message;

      if (rBayar.status === "fulfilled") setPembayaran(rBayar.value || []);
      else nextErrors.pembayaran = rBayar.reason.message;

      setErrors(nextErrors);
      setLoading(false);
    }

    loadAll();
    return () => {
      active = false;
    };
  }, []);

  const totalTagihan = tagihan.reduce((sum, t) => sum + Number(t.totalTagihan || 0), 0);
  const totalSisa = tagihan.reduce((sum, t) => sum + Number(t.sisaTagihan || 0), 0);
  const jumlahMapel = useMemo(
    () => new Set(jadwal.map((j) => j.kodeMapel)).size,
    [jadwal]
  );

  const navGroups = [
    {
      label: "Utama",
      items: [{ id: "ringkasan", label: "Ringkasan", icon: IconHome }],
    },
    {
      label: "Akademik",
      items: [
        { id: "jadwal", label: "Jadwal Pelajaran", icon: IconCalendar },
        { id: "presensi", label: "Presensi", icon: IconCheckSquare },
        { id: "nilai", label: "Nilai Akademik", icon: IconAward },
      ],
    },
    {
      label: "Keuangan & SK",
      items: [
        { id: "keuangan", label: "Tagihan & Kuitansi", icon: IconWallet },
        {
          id: "sk",
          label: "Surat Peringatan (SK)",
          icon: IconAlert,
          badge: skList.length,
        },
      ],
    },
    {
      label: "Akun",
      items: [{ id: "profil", label: "Profil & Keamanan", icon: IconUser }],
    },
  ];

  return (
    <AppLayout
      roleLabel="Siswa"
      userName={profile?.nama || currentUser?.username}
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
              {profile ? `${profile.jenjang} — Kelas ${profile.kelas}` : "Portal Siswa"}
            </div>
            <h2>
              {loading
                ? "Menyiapkan portal Anda..."
                : `Assalamu'alaikum, ${profile?.nama || currentUser?.username}`}
            </h2>
            <p>
              Pantau jadwal pelajaran, kehadiran, nilai rapor, serta status pembayaran
              sekolah Anda dari sini.
            </p>
          </section>

          {skList.length > 0 && (
            <div className="alert alert-error">
              <span>
                Anda memiliki <strong>{skList.length} Surat Peringatan (SK)</strong> dari
                wali kelas.
              </span>
              <button
                type="button"
                className="btn-danger"
                onClick={() => setActiveTab("sk")}
              >
                Lihat SK
              </button>
            </div>
          )}

          {presensi.ringkasan.peringatanAlpa && (
            <div className="alert alert-warning">
              <span>
                Perhatian: Jumlah Alpa Anda mencapai{" "}
                <strong>{presensi.ringkasan.alpa} kali</strong>. Segera hubungi wali kelas.
              </span>
              <button
                type="button"
                className="btn-outline btn-sm"
                onClick={() => setActiveTab("presensi")}
              >
                Cek Presensi
              </button>
            </div>
          )}

          {loading ? (
            <div className="kpi-grid">
              <div className="skeleton skeleton-card" />
              <div className="skeleton skeleton-card" />
              <div className="skeleton skeleton-card" />
              <div className="skeleton skeleton-card" />
            </div>
          ) : (
            <div className="kpi-grid">
              <div className="kpi-card">
                <div className={`kpi-icon ${totalSisa > 0 ? "danger" : "success"}`}>
                  <IconWallet size={21} />
                </div>
                <div>
                  <div className="kpi-label">Sisa Tagihan</div>
                  <div className={`kpi-value ${totalSisa > 0 ? "danger" : "success"}`}>
                    {formatRupiah(totalSisa)}
                  </div>
                </div>
              </div>

              <div className="kpi-card">
                <div
                  className={`kpi-icon ${
                    presensi.ringkasan.alpa > 3
                      ? "danger"
                      : presensi.ringkasan.alpa === 3
                      ? "warning"
                      : "success"
                  }`}
                >
                  <IconCheckSquare size={21} />
                </div>
                <div>
                  <div className="kpi-label">Total Alpa</div>
                  <div
                    className={`kpi-value ${
                      presensi.ringkasan.alpa > 3
                        ? "danger"
                        : presensi.ringkasan.alpa === 3
                        ? "warning"
                        : "success"
                    }`}
                  >
                    {presensi.ringkasan.alpa} kali
                  </div>
                </div>
              </div>

              <div className="kpi-card">
                <div className="kpi-icon">
                  <IconBook size={21} />
                </div>
                <div>
                  <div className="kpi-label">Mata Pelajaran</div>
                  <div className="kpi-value">{jumlahMapel} Mapel</div>
                </div>
              </div>

              <div className="kpi-card">
                <div className={`kpi-icon ${skList.length > 0 ? "danger" : "success"}`}>
                  <IconAlert size={21} />
                </div>
                <div>
                  <div className="kpi-label">Status SK</div>
                  <div className={`kpi-value ${skList.length > 0 ? "danger" : "success"}`}>
                    {skList.length > 0 ? `${skList.length} SK` : "Aman"}
                  </div>
                </div>
              </div>
            </div>
          )}

          <section className="card">
            <div className="card-header">
              <div>
                <h2>Akses Cepat</h2>
                <p className="card-subtitle">Langsung buka menu yang paling sering Anda cek.</p>
              </div>
            </div>
            <div className="quick-grid">
              <button type="button" className="quick-btn" onClick={() => setActiveTab("jadwal")}>
                <IconCalendar size={20} />
                <span>
                  <span className="quick-btn-title">Jadwal Pelajaran</span>
                  <span className="quick-btn-desc">{jadwal.length} sesi terjadwal</span>
                </span>
              </button>
              <button type="button" className="quick-btn" onClick={() => setActiveTab("presensi")}>
                <IconCheckSquare size={20} />
                <span>
                  <span className="quick-btn-title">Rekap Presensi</span>
                  <span className="quick-btn-desc">{presensi.ringkasan.hadir} kali hadir</span>
                </span>
              </button>
              <button type="button" className="quick-btn" onClick={() => setActiveTab("nilai")}>
                <IconAward size={20} />
                <span>
                  <span className="quick-btn-title">Nilai Akademik</span>
                  <span className="quick-btn-desc">{nilai.length} nilai masuk</span>
                </span>
              </button>
              <button type="button" className="quick-btn" onClick={() => setActiveTab("keuangan")}>
                <IconWallet size={20} />
                <span>
                  <span className="quick-btn-title">Tagihan & Kuitansi</span>
                  <span className="quick-btn-desc">{pembayaran.length} transaksi</span>
                </span>
              </button>
            </div>
          </section>

          {jadwal.length > 0 && (
            <section className="card">
              <div className="card-header">
                <div>
                  <h2>Cuplikan Jadwal Pelajaran</h2>
                  <p className="card-subtitle">Daftar jam pelajaran utama Anda.</p>
                </div>
                <button
                  type="button"
                  className="btn-outline btn-sm"
                  onClick={() => setActiveTab("jadwal")}
                >
                  Lihat Semua
                </button>
              </div>
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Hari</th>
                      <th>Jam</th>
                      <th>Mata Pelajaran</th>
                      <th>Ruang</th>
                    </tr>
                  </thead>
                  <tbody>
                    {jadwal.slice(0, 5).map((j) => (
                      <tr key={j.id}>
                        <td><strong>{j.hari}</strong></td>
                        <td className="mono">{j.jamMulai} – {j.jamSelesai}</td>
                        <td>{j.namaMapel}</td>
                        <td>{j.ruangan}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          )}
        </>
      )}

      {/* JADWAL */}
      {activeTab === "jadwal" && (
        <section className="card">
          <div className="card-header">
            <div>
              <h2>Jadwal Pelajaran</h2>
              <p className="card-subtitle">Daftar hari, jam, mata pelajaran, dan guru pengajar.</p>
            </div>
          </div>
          {errors.jadwal && <div className="alert alert-error">{errors.jadwal}</div>}
          {jadwal.length === 0 ? (
            <EmptyState
              title="Belum ada jadwal pelajaran"
              description="Jadwal kelas Anda akan muncul setelah diatur pihak sekolah."
            />
          ) : (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Hari</th>
                    <th>Jam</th>
                    <th>Mata Pelajaran</th>
                    <th>Guru Pengajar</th>
                    <th>Ruang</th>
                  </tr>
                </thead>
                <tbody>
                  {jadwal.map((j) => (
                    <tr key={j.id}>
                      <td><strong>{j.hari}</strong></td>
                      <td className="mono">{j.jamMulai} – {j.jamSelesai}</td>
                      <td>{j.namaMapel} ({j.kodeMapel})</td>
                      <td>{j.namaGuru}</td>
                      <td>{j.ruangan}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {/* PRESENSI */}
      {activeTab === "presensi" && (
        <section className="card">
          <div className="card-header">
            <div>
              <h2>Rekap Presensi Kehadiran</h2>
              <p className="card-subtitle">
                Surat peringatan (SK) dapat diterbitkan wali kelas jika jumlah Alpa lebih dari 3.
              </p>
            </div>
          </div>
          {errors.presensi && <div className="alert alert-error">{errors.presensi}</div>}
          {presensi.ringkasan.peringatanAlpa && (
            <div className="alert alert-error">
              Peringatan: Jumlah Alpa Anda mencapai {presensi.ringkasan.alpa} kali (lebih dari 3). Segera hubungi wali kelas.
            </div>
          )}
          <div className="summary-grid">
            <div className="summary-box">
              <div className="info-label">Hadir (H)</div>
              <div className="summary-value success">{presensi.ringkasan.hadir}</div>
            </div>
            <div className="summary-box">
              <div className="info-label">Sakit (S)</div>
              <div className="summary-value">{presensi.ringkasan.sakit}</div>
            </div>
            <div className="summary-box">
              <div className="info-label">Izin (I)</div>
              <div className="summary-value">{presensi.ringkasan.izin}</div>
            </div>
            <div className="summary-box">
              <div className="info-label">Alpa (A)</div>
              <div className="summary-value danger">{presensi.ringkasan.alpa}</div>
            </div>
          </div>

          {presensi.riwayat.length === 0 ? (
            <EmptyState
              title="Belum ada catatan presensi"
              description="Riwayat kehadiran akan tampil setelah dicatat oleh guru."
            />
          ) : (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Tanggal</th>
                    <th>Hari</th>
                    <th>Mata Pelajaran</th>
                    <th>Guru</th>
                    <th>Status</th>
                    <th>Keterangan</th>
                  </tr>
                </thead>
                <tbody>
                  {presensi.riwayat.map((p) => (
                    <tr key={p.id}>
                      <td className="mono">{p.tanggal}</td>
                      <td>{p.hari}</td>
                      <td>{p.namaMapel}</td>
                      <td>{p.namaGuru}</td>
                      <td><PresensiBadge status={p.status} /></td>
                      <td>{p.keterangan || "-"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {/* NILAI */}
      {activeTab === "nilai" && (
        <section className="card">
          <div className="card-header">
            <div>
              <h2>Nilai Akademik</h2>
              <p className="card-subtitle">
                Rincian bobot nilai Tugas (30%), UTS (30%), UAS (40%), dan predikat akhir.
              </p>
            </div>
          </div>
          {errors.nilai && <div className="alert alert-error">{errors.nilai}</div>}
          {nilai.length === 0 ? (
            <EmptyState
              title="Belum ada nilai masuk"
              description="Nilai mata pelajaran akan muncul setelah guru melakukan penilaian."
            />
          ) : (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Mata Pelajaran</th>
                    <th>Semester</th>
                    <th className="text-right">KKM</th>
                    <th className="text-right">Tugas</th>
                    <th className="text-right">UTS</th>
                    <th className="text-right">UAS</th>
                    <th className="text-right">Akhir</th>
                    <th>Predikat</th>
                    <th>Catatan</th>
                  </tr>
                </thead>
                <tbody>
                  {nilai.map((n) => (
                    <tr key={`${n.mapelId}-${n.semester}`}>
                      <td><strong>{n.namaMapel}</strong> ({n.kodeMapel})</td>
                      <td>{n.semester}</td>
                      <td className="text-right">{n.kkm}</td>
                      <td className="text-right">{Number(n.tugas).toFixed(2)}</td>
                      <td className="text-right">{Number(n.uts).toFixed(2)}</td>
                      <td className="text-right">{Number(n.uas).toFixed(2)}</td>
                      <td className="text-right mono"><strong>{Number(n.nilaiAkhir).toFixed(2)}</strong></td>
                      <td>
                        <span
                          className={`status-badge ${
                            Number(n.nilaiAkhir) >= Number(n.kkm)
                              ? "status-lunas"
                              : "status-belum"
                          }`}
                        >
                          {n.predikat}
                        </span>
                      </td>
                      <td>{n.catatan || "-"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {/* KEUANGAN */}
      {activeTab === "keuangan" && (
        <>
          <section className="card">
            <div className="card-header">
              <div>
                <h2>Status Tagihan SPP & Biaya</h2>
                <p className="card-subtitle">
                  Ringkasan seluruh kewajiban administrasi sekolah Anda.
                </p>
              </div>
            </div>
            {errors.tagihan && <div className="alert alert-error">{errors.tagihan}</div>}
            <div className="summary-grid">
              <div className="summary-box">
                <div className="info-label">Jumlah Tagihan</div>
                <div className="summary-value">{tagihan.length}</div>
              </div>
              <div className="summary-box">
                <div className="info-label">Total Tagihan</div>
                <div className="summary-value">{formatRupiah(totalTagihan)}</div>
              </div>
              <div className="summary-box">
                <div className="info-label">Sisa Belum Dibayar</div>
                <div className={`summary-value ${totalSisa > 0 ? "danger" : "success"}`}>
                  {formatRupiah(totalSisa)}
                </div>
              </div>
            </div>
            {tagihan.length === 0 ? (
              <EmptyState
                title="Belum ada tagihan"
                description="Semua tagihan aktif Anda akan tampil di sini."
              />
            ) : (
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Tagihan</th>
                      <th className="text-right">Total</th>
                      <th className="text-right">Sisa</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {tagihan.map((t) => (
                      <tr key={t.id}>
                        <td><strong>{getNamaTagihan(t.jenisTagihan)}</strong></td>
                        <td className="text-right">{formatRupiah(t.totalTagihan)}</td>
                        <td className="text-right">{formatRupiah(t.sisaTagihan)}</td>
                        <td><TagihanBadge status={t.statusBayar} /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>

          <section className="card">
            <div className="card-header">
              <div>
                <h2>Riwayat Kuitansi Pembayaran</h2>
                <p className="card-subtitle">
                  Bukti transaksi resmi yang tercatat oleh loket kasir TU.
                </p>
              </div>
            </div>
            {errors.pembayaran && <div className="alert alert-error">{errors.pembayaran}</div>}
            {pembayaran.length === 0 ? (
              <EmptyState
                title="Belum ada riwayat pembayaran"
                description="Kuitansi akan otomatis muncul setelah pembayaran diproses di loket TU."
              />
            ) : (
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>No. Kwitansi</th>
                      <th>Tagihan</th>
                      <th className="text-right">Nominal Bayar</th>
                      <th>Metode</th>
                      <th>Kasir</th>
                      <th>Tanggal Bayar</th>
                      <th>Aksi</th>
                    </tr>
                  </thead>
                  <tbody>
                    {pembayaran.map((trx) => {
                      const namaTagihan = getNamaTagihan(trx.tagihanSiswa?.jenisTagihan);
                      return (
                        <tr key={trx.id || trx.noKwitansi}>
                          <td className="mono">{trx.noKwitansi || "-"}</td>
                          <td>{namaTagihan}</td>
                          <td className="text-right">{formatRupiah(trx.nominalBayar)}</td>
                          <td>{trx.metodeBayar || "-"}</td>
                          <td>{trx.namaKasir || "-"}</td>
                          <td>{formatTanggal(trx.tanggalBayar)}</td>
                          <td>
                            <button
                              type="button"
                              className="btn-soft btn-sm"
                              onClick={() =>
                                openPrintPreview("kuitansi", {
                                  noKwitansi: trx.noKwitansi,
                                  namaTagihan,
                                  nominalBayar: trx.nominalBayar,
                                  metodeBayar: trx.metodeBayar,
                                  namaKasir: trx.namaKasir,
                                  tanggalBayar: trx.tanggalBayar,
                                  nis: profile?.nis || currentUser?.siswaNis,
                                  namaSiswa: profile?.nama || currentUser?.username,
                                  kelas: `${profile?.jenjang || ""} ${profile?.kelas || ""}`.trim(),
                                })
                              }
                            >
                              <IconPrinter size={14} />
                              Cetak PDF
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}

      {/* SK */}
      {activeTab === "sk" && (
        <section className="card">
          <div className="card-header">
            <div>
              <h2>Surat Peringatan (SK)</h2>
              <p className="card-subtitle">
                Daftar pemberitahuan resmi dari wali kelas terkait ketidakhadiran.
              </p>
            </div>
          </div>
          {skList.length === 0 ? (
            <EmptyState
              title="Tidak ada Surat Peringatan"
              description="Catatan kehadiran Anda dalam kondisi aman."
            />
          ) : (
            <div className="table-wrapper">
              <table>
                <thead>
                  <tr>
                    <th>Nomor SK</th>
                    <th>Jenis</th>
                    <th className="text-right">Jumlah Alpa</th>
                    <th>Tanggal</th>
                    <th>Wali Kelas</th>
                    <th>Status</th>
                    <th>Catatan</th>
                    <th>Aksi</th>
                  </tr>
                </thead>
                <tbody>
                  {skList.map((sk) => (
                    <tr key={sk.id} className="row-warning">
                      <td className="mono">{sk.nomorSk}</td>
                      <td>{sk.jenisSk}</td>
                      <td className="text-right"><strong>{sk.jumlahAlpa}</strong></td>
                      <td className="mono">{sk.tanggalTerbit}</td>
                      <td>{sk.namaWaliKelas}</td>
                      <td><span className="status-badge status-belum">{sk.statusSk}</span></td>
                      <td>{sk.catatan || "-"}</td>
                      <td>
                        <button
                          type="button"
                          className="btn-danger"
                          onClick={() => openPrintPreview("sk", sk)}
                        >
                          <IconPrinter size={14} />
                          Cetak SK
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {/* PROFIL & KEAMANAN */}
      {activeTab === "profil" && (
        <>
          <section className="card">
            <div className="card-header">
              <div>
                <h2>Biodata Siswa</h2>
                <p className="card-subtitle">Informasi identitas akademik dan wali murid Anda.</p>
              </div>
            </div>
            {errors.profile && <div className="alert alert-error">{errors.profile}</div>}
            <div className="info-grid">
              <div className="info-item">
                <div className="info-label">NIS</div>
                <div className="info-value mono">{profile?.nis || "-"}</div>
              </div>
              <div className="info-item">
                <div className="info-label">Nama Lengkap</div>
                <div className="info-value">{profile?.nama || "-"}</div>
              </div>
              <div className="info-item">
                <div className="info-label">Jenjang / Kelas</div>
                <div className="info-value">
                  {profile ? `${profile.jenjang} — ${profile.kelas}` : "-"}
                </div>
              </div>
              <div className="info-item">
                <div className="info-label">Jenis Kelamin</div>
                <div className="info-value">
                  {profile?.jenisKelamin === "L"
                    ? "Laki-laki"
                    : profile?.jenisKelamin === "P"
                    ? "Perempuan"
                    : profile?.jenisKelamin || "-"}
                </div>
              </div>
              <div className="info-item">
                <div className="info-label">Nama Wali</div>
                <div className="info-value">{profile?.namaWali || "-"}</div>
              </div>
              <div className="info-item">
                <div className="info-label">No. HP Wali</div>
                <div className="info-value mono">{profile?.noHpWali || "-"}</div>
              </div>
            </div>
          </section>

          <ChangePasswordCard onToast={showToast} />
        </>
      )}
    </AppLayout>
  );
}