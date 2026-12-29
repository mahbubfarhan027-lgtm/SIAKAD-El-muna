import { useEffect, useState } from "react";
import { apiFetch } from "../../lib/api";
import { getTodayLocalIso } from "../../lib/format";
import { IconCheck } from "../Icons";
import EmptyState from "../EmptyState";

export default function GuruPresensiPanel({ jadwalList, onSaved, onToast }) {
  const [jadwalId, setJadwalId] = useState("");
  const [tanggal, setTanggal] = useState(getTodayLocalIso());
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [infoBanner, setInfoBanner] = useState("");

  useEffect(() => {
    if (!jadwalId && jadwalList.length > 0) {
      setJadwalId(String(jadwalList[0].id));
    }
  }, [jadwalList, jadwalId]);

  async function handleLoad() {
    setInfoBanner("");
    if (!jadwalId || !tanggal) {
      onToast("Pilih jadwal dan tanggal terlebih dahulu.", "warning");
      return;
    }
    setLoading(true);
    try {
      const data = await apiFetch(
        `/akademik/guru/presensi?jadwalId=${jadwalId}&tanggal=${tanggal}`
      );
      setRows(data.rows || []);
      if (data.sudahTercatat) {
        setInfoBanner(
          `Menampilkan presensi tersimpan untuk ${tanggal}. Ubah status bila perlu lalu simpan kembali.`
        );
      } else {
        onToast("Daftar siswa siap dicatat.", "success");
      }
    } catch (err) {
      onToast(err.message, "error");
    } finally {
      setLoading(false);
    }
  }

  function updateRow(nis, field, value) {
    setRows((prev) =>
      prev.map((row) => (row.siswaNis === nis ? { ...row, [field]: value } : row))
    );
  }

  function handleHadirSemua() {
    setRows((prev) => prev.map((row) => ({ ...row, status: "HADIR" })));
    onToast("Seluruh siswa ditandai HADIR. Silakan klik Simpan Presensi.", "success");
  }

  async function handleSave() {
    setSaving(true);
    try {
      const res = await apiFetch("/akademik/guru/presensi", {
        method: "POST",
        body: JSON.stringify({
          jadwalId: Number(jadwalId),
          tanggal,
          items: rows.map((r) => ({
            siswaNis: r.siswaNis,
            status: r.status,
            keterangan: (r.keterangan || "").trim(),
          })),
        }),
      });
      onToast(res?.message || "Presensi berhasil disimpan.", "success");
      setInfoBanner(`Presensi tanggal ${tanggal} tersimpan.`);
      if (onSaved) await onSaved();
    } catch (err) {
      onToast(err.message, "error");
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="card">
      <div className="card-header">
        <div>
          <h2>Input Presensi Kehadiran</h2>
          <p className="card-subtitle">
            Pilih jadwal mengajar dan tanggal pertemuan untuk mencatat kehadiran siswa.
          </p>
        </div>
      </div>

      {infoBanner && <div className="alert alert-success">{infoBanner}</div>}

      <div className="toolbar-grid">
        <div>
          <label htmlFor="presensiJadwal">Jadwal Mengajar</label>
          <select
            id="presensiJadwal"
            value={jadwalId}
            onChange={(e) => setJadwalId(e.target.value)}
          >
            {jadwalList.length === 0 ? (
              <option value="">Belum ada jadwal</option>
            ) : (
              jadwalList.map((j) => (
                <option key={j.id} value={String(j.id)}>
                  {j.hari} {j.jamMulai}-{j.jamSelesai} — {j.namaMapel} ({j.jenjang} {j.kelas})
                </option>
              ))
            )}
          </select>
        </div>
        <div>
          <label htmlFor="presensiTanggal">Tanggal Pertemuan</label>
          <input
            id="presensiTanggal"
            type="date"
            value={tanggal}
            onChange={(e) => setTanggal(e.target.value)}
          />
        </div>
        <div>
          <button
            type="button"
            className="btn-outline btn-full"
            disabled={loading || jadwalList.length === 0}
            onClick={handleLoad}
          >
            {loading ? "Memuat..." : "Muat Daftar Siswa"}
          </button>
        </div>
      </div>

      {loading ? (
        <div style={{ padding: "8px 0" }}>
          <div className="skeleton skeleton-line" style={{ width: "100%", height: 34 }} />
          <div className="skeleton skeleton-line" style={{ width: "100%", height: 34 }} />
          <div className="skeleton skeleton-line" style={{ width: "80%", height: 34 }} />
        </div>
      ) : rows.length === 0 ? (
        <EmptyState
          title="Belum ada daftar siswa dimuat"
          description="Pilih jadwal dan tanggal, lalu tekan Muat Daftar Siswa."
        />
      ) : (
        <>
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>NIS</th>
                  <th>Nama Siswa</th>
                  <th>L/P</th>
                  <th>Status</th>
                  <th>Keterangan</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.siswaNis}>
                    <td className="mono">{row.siswaNis}</td>
                    <td><strong>{row.namaSiswa}</strong></td>
                    <td>{row.jenisKelamin || "-"}</td>
                    <td>
                      <select
                        className="table-input"
                        value={row.status}
                        onChange={(e) => updateRow(row.siswaNis, "status", e.target.value)}
                      >
                        <option value="HADIR">HADIR</option>
                        <option value="SAKIT">SAKIT</option>
                        <option value="IZIN">IZIN</option>
                        <option value="ALPA">ALPA</option>
                      </select>
                    </td>
                    <td>
                      <input
                        type="text"
                        className="table-input-wide"
                        placeholder="Catatan opsional"
                        value={row.keterangan || ""}
                        onChange={(e) =>
                          updateRow(row.siswaNis, "keterangan", e.target.value)
                        }
                      />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="action-bar">
            <button type="button" className="btn-soft" onClick={handleHadirSemua}>
              <IconCheck size={16} />
              Hadir Semua
            </button>
            <button
              type="button"
              className="btn-primary"
              disabled={saving}
              onClick={handleSave}
            >
              {saving ? "Menyimpan..." : "Simpan Presensi"}
            </button>
          </div>
        </>
      )}
    </section>
  );
}