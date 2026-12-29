import { useEffect, useMemo, useState } from "react";
import { apiFetch, openPrintPreview } from "../../lib/api";
import { IconPrinter, IconSearch } from "../Icons";
import ConfirmModal from "../ConfirmModal";
import EmptyState from "../EmptyState";

export default function GuruWaliKelasPanel({ waliData, onReload, onToast }) {
  const [searchQuery, setSearchQuery] = useState("");
  const [skTarget, setSkTarget] = useState(null);
  const [skJenis, setSkJenis] = useState("SP1_PERINGATAN_ALPA");
  const [skCatatan, setSkCatatan] = useState("");
  const [skStatusDraft, setSkStatusDraft] = useState({});
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [issuing, setIssuing] = useState(false);

  useEffect(() => {
    if (!waliData?.skList) return;
    const draft = {};
    waliData.skList.forEach((sk) => {
      draft[sk.id] = sk.statusSk;
    });
    setSkStatusDraft(draft);
  }, [waliData]);

  const filteredRekap = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    const list = waliData?.rekap || [];
    if (!q) return list;
    return list.filter(
      (r) =>
        (r.nama || "").toLowerCase().includes(q) ||
        (r.nis || "").toLowerCase().includes(q) ||
        (r.namaWali || "").toLowerCase().includes(q)
    );
  }, [waliData, searchQuery]);

  function openSkForm(siswa) {
    setSkTarget(siswa);
    setSkJenis("SP1_PERINGATAN_ALPA");
    setSkCatatan(
      `Peringatan atas ketidakhadiran tanpa keterangan (Alpa) sebanyak ${siswa.alpa} kali pada semester Ganjil 2026/2027. Wali murid (${siswa.namaWali || "-"}) dimohon berkoordinasi dengan wali kelas.`
    );
  }

  function handleRequestConfirm(e) {
    e.preventDefault();
    if (!skTarget) return;
    setConfirmOpen(true);
  }

  async function handleConfirmIssueSk() {
    if (!skTarget) return;
    setIssuing(true);
    try {
      const sk = await apiFetch("/akademik/guru/wali-kelas/sk", {
        method: "POST",
        body: JSON.stringify({
          siswaNis: skTarget.nis,
          jenisSk: skJenis,
          catatan: skCatatan.trim(),
        }),
      });
      setConfirmOpen(false);
      setSkTarget(null);
      onToast(`SK ${sk.nomorSk} untuk ${sk.namaSiswa} berhasil diterbitkan.`, "success");
      await onReload();
    } catch (err) {
      onToast(err.message, "error");
    } finally {
      setIssuing(false);
    }
  }

  async function handleUpdateStatusSk(id) {
    try {
      const res = await apiFetch(`/akademik/guru/wali-kelas/sk/${id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ statusSk: skStatusDraft[id] }),
      });
      onToast(res?.message || "Status SK diperbarui.", "success");
      await onReload();
    } catch (err) {
      onToast(err.message, "error");
    }
  }

  if (!waliData?.isWaliKelas) {
    return (
      <section className="card">
        <EmptyState
          title="Bukan Wali Kelas"
          description="Menu ini hanya aktif untuk akun guru yang menjabat sebagai wali kelas."
        />
      </section>
    );
  }

  return (
    <>
      <section className="card">
        <div className="card-header">
          <div>
            <h2>
              Monitoring Wali Kelas — {waliData.jenjang} {waliData.kelas} ({waliData.tahunAjaran})
            </h2>
            <p className="card-subtitle">
              Pantau kehadiran siswa perwalian dan terbitkan SK bila jumlah <strong>Alpa lebih dari 3</strong>.
            </p>
          </div>
          <div className="search-wrap">
            <IconSearch size={16} />
            <input
              type="text"
              placeholder="Cari NIS, nama siswa, atau wali..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
          </div>
        </div>

        {waliData.jumlahPerluSk > 0 && (
          <div className="alert alert-warning">
            <span>
              Terdapat <strong>{waliData.jumlahPerluSk} siswa</strong> dengan Alpa lebih dari 3 yang perlu ditindaklanjuti.
            </span>
          </div>
        )}

        <div className="summary-grid">
          <div className="summary-box">
            <div className="info-label">Total Siswa Kelas</div>
            <div className="summary-value">{waliData.totalSiswa}</div>
          </div>
          <div className="summary-box">
            <div className="info-label">Perlu SK (Alpa {">"} 3)</div>
            <div className="summary-value danger">{waliData.jumlahPerluSk}</div>
          </div>
          <div className="summary-box">
            <div className="info-label">SK Diterbitkan</div>
            <div className="summary-value">{waliData.skList.length}</div>
          </div>
        </div>

        {filteredRekap.length === 0 ? (
          <EmptyState
            title="Siswa tidak ditemukan"
            description="Coba kata kunci pencarian yang berbeda."
          />
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>NIS</th>
                  <th>Nama Siswa</th>
                  <th>L/P</th>
                  <th>Wali Murid</th>
                  <th className="text-right">H</th>
                  <th className="text-right">S</th>
                  <th className="text-right">I</th>
                  <th className="text-right">A</th>
                  <th>Status</th>
                  <th>Tindak Lanjut</th>
                </tr>
              </thead>
              <tbody>
                {filteredRekap.map((r) => (
                  <tr key={r.nis} className={r.perluSk ? "row-warning" : ""}>
                    <td className="mono">{r.nis}</td>
                    <td><strong>{r.nama}</strong></td>
                    <td>{r.jenisKelamin || "-"}</td>
                    <td>
                      {r.namaWali || "-"} ({r.noHpWali || "-"})
                    </td>
                    <td className="text-right">{r.hadir}</td>
                    <td className="text-right">{r.sakit}</td>
                    <td className="text-right">{r.izin}</td>
                    <td className="text-right"><strong>{r.alpa}</strong></td>
                    <td>
                      {r.perluSk ? (
                        <span className="status-badge status-belum">
                          {r.jumlahSk > 0 ? `Perlu SK (${r.jumlahSk} SK)` : "Perlu SK"}
                        </span>
                      ) : r.alpa === 3 ? (
                        <span className="status-badge status-cicil">Pantau (A=3)</span>
                      ) : (
                        <span className="status-badge status-lunas">Aman</span>
                      )}
                    </td>
                    <td>
                      {r.perluSk ? (
                        <button
                          type="button"
                          className="btn-danger"
                          onClick={() => openSkForm(r)}
                        >
                          Terbitkan SK
                        </button>
                      ) : (
                        "-"
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {skTarget && (
          <div className="sk-form-box">
            <h3>
              Form Penerbitan SK — {skTarget.nama} ({skTarget.nis}) • {skTarget.alpa} Alpa
            </h3>
            <form onSubmit={handleRequestConfirm}>
              <div className="toolbar-grid">
                <div>
                  <label htmlFor="skJenis">Jenis SK</label>
                  <select
                    id="skJenis"
                    value={skJenis}
                    onChange={(e) => setSkJenis(e.target.value)}
                  >
                    <option value="SP1_PERINGATAN_ALPA">
                      SP1 — Peringatan Alpa (lebih dari 3)
                    </option>
                    <option value="SP2_PANGGILAN_WALI">
                      SP2 — Panggilan Orang Tua / Wali
                    </option>
                  </select>
                </div>
              </div>
              <div className="form-group">
                <label htmlFor="skCatatan">Isi / Catatan SK</label>
                <textarea
                  id="skCatatan"
                  rows={3}
                  value={skCatatan}
                  onChange={(e) => setSkCatatan(e.target.value)}
                />
              </div>
              <div className="sk-actions">
                <button type="submit" className="btn-danger">
                  Lanjutkan Terbitkan SK
                </button>
                <button
                  type="button"
                  className="btn-outline btn-sm"
                  onClick={() => setSkTarget(null)}
                >
                  Batal
                </button>
              </div>
            </form>
          </div>
        )}
      </section>

      <section className="card">
        <div className="card-header">
          <div>
            <h2>Riwayat SK Diterbitkan</h2>
            <p className="card-subtitle">
              Perbarui status tindak lanjut atau cetak dokumen PDF resmi.
            </p>
          </div>
        </div>
        {waliData.skList.length === 0 ? (
          <EmptyState
            title="Belum ada SK diterbitkan"
            description="Surat peringatan yang Anda terbitkan akan muncul di sini."
          />
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Nomor SK</th>
                  <th>Siswa</th>
                  <th>Jenis</th>
                  <th className="text-right">Alpa</th>
                  <th>Tanggal</th>
                  <th>Status & Aksi</th>
                </tr>
              </thead>
              <tbody>
                {waliData.skList.map((sk) => (
                  <tr key={sk.id}>
                    <td className="mono">{sk.nomorSk}</td>
                    <td>
                      <strong>{sk.namaSiswa}</strong> ({sk.siswaNis})
                    </td>
                    <td>{sk.jenisSk}</td>
                    <td className="text-right">{sk.jumlahAlpa}</td>
                    <td className="mono">{sk.tanggalTerbit}</td>
                    <td>
                      <div className="sk-actions">
                        <select
                          className="table-input"
                          value={skStatusDraft[sk.id] || sk.statusSk}
                          onChange={(e) =>
                            setSkStatusDraft((prev) => ({
                              ...prev,
                              [sk.id]: e.target.value,
                            }))
                          }
                        >
                          <option value="TERBIT">TERBIT</option>
                          <option value="DITINDAKLANJUTI">DITINDAKLANJUTI</option>
                          <option value="SELESAI">SELESAI</option>
                        </select>
                        <button
                          type="button"
                          className="btn-outline btn-sm"
                          onClick={() => handleUpdateStatusSk(sk.id)}
                        >
                          Update
                        </button>
                        <button
                          type="button"
                          className="btn-soft btn-sm"
                          onClick={() => openPrintPreview("sk", sk)}
                        >
                          <IconPrinter size={14} />
                          PDF
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <ConfirmModal
        open={confirmOpen}
        danger
        busy={issuing}
        title="Konfirmasi Penerbitan SK"
        description="Surat peringatan resmi akan langsung tercatat dan tampil sebagai pemberitahuan di portal siswa."
        details={
          skTarget
            ? [
                { label: "Siswa", value: `${skTarget.nama} (${skTarget.nis})` },
                { label: "Jenis SK", value: skJenis },
                { label: "Jumlah Alpa", value: `${skTarget.alpa} kali` },
                { label: "Catatan", value: skCatatan.trim() || "-" },
              ]
            : []
        }
        confirmLabel="Ya, Terbitkan SK"
        onConfirm={handleConfirmIssueSk}
        onCancel={() => setConfirmOpen(false)}
      />
    </>
  );
}