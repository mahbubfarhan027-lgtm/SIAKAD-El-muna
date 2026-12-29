import { useEffect, useMemo, useState } from "react";
import { apiFetch } from "../../lib/api";
import { calcAkhirAndPredikat } from "../../lib/format";
import EmptyState from "../EmptyState";

export default function GuruNilaiPanel({ jadwalList, onToast }) {
  const [nilaiKey, setNilaiKey] = useState("");
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(false);
  const [savingNis, setSavingNis] = useState("");

  const options = useMemo(() => {
    const seen = new Set();
    const out = [];
    for (const j of jadwalList) {
      const key = `${j.mapelId}|${j.jenjang}|${j.kelas}|${j.semester}`;
      if (!seen.has(key)) {
        seen.add(key);
        out.push({
          key,
          label: `${j.namaMapel} — ${j.jenjang} ${j.kelas} (${j.semester})`,
        });
      }
    }
    return out;
  }, [jadwalList]);

  useEffect(() => {
    if (!nilaiKey && options.length > 0) {
      setNilaiKey(options[0].key);
    }
  }, [options, nilaiKey]);

  async function handleLoad() {
    if (!nilaiKey) {
      onToast("Pilih mata pelajaran dan kelas terlebih dahulu.", "warning");
      return;
    }
    const [mapelId, jenjang, kelas, semester] = nilaiKey.split("|");
    const params = new URLSearchParams({ mapelId, jenjang, kelas, semester });
    setLoading(true);
    try {
      const data = await apiFetch(`/akademik/guru/nilai?${params.toString()}`);
      setRows(
        (data || []).map((r) => ({
          ...r,
          tugas: r.tugas ?? "",
          uts: r.uts ?? "",
          uas: r.uas ?? "",
          catatan: r.catatan ?? "",
        }))
      );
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

  async function handleSaveRow(row) {
    if (row.tugas === "" || row.uts === "" || row.uas === "") {
      onToast(
        `Lengkapi nilai Tugas, UTS, dan UAS untuk ${row.namaSiswa}.`,
        "warning"
      );
      return;
    }
    const [mapelId, , , semester] = nilaiKey.split("|");
    setSavingNis(row.siswaNis);
    try {
      const saved = await apiFetch("/akademik/guru/nilai", {
        method: "POST",
        body: JSON.stringify({
          siswaNis: row.siswaNis,
          mapelId: Number(mapelId),
          semester,
          tugas: Number(row.tugas),
          uts: Number(row.uts),
          uas: Number(row.uas),
          catatan: (row.catatan || "").trim(),
        }),
      });
      setRows((prev) =>
        prev.map((item) =>
          item.siswaNis === row.siswaNis
            ? {
                ...item,
                nilaiAkhir: saved.nilaiAkhir,
                predikat: saved.predikat,
                catatan: saved.catatan || "",
              }
            : item
        )
      );
      onToast(
        `Nilai ${row.namaSiswa} tersimpan (${saved.nilaiAkhir} / ${saved.predikat}).`,
        "success"
      );
    } catch (err) {
      onToast(err.message, "error");
    } finally {
      setSavingNis("");
    }
  }

  return (
    <section className="card">
      <div className="card-header">
        <div>
          <h2>Input Nilai Siswa</h2>
          <p className="card-subtitle">
            Nilai akhir dihitung otomatis dari bobot Tugas (30%), UTS (30%), dan UAS (40%).
          </p>
        </div>
      </div>

      <div className="toolbar-grid">
        <div>
          <label htmlFor="nilaiSelect">Mata Pelajaran & Kelas</label>
          <select
            id="nilaiSelect"
            value={nilaiKey}
            onChange={(e) => setNilaiKey(e.target.value)}
          >
            {options.length === 0 ? (
              <option value="">Belum ada mata pelajaran</option>
            ) : (
              options.map((opt) => (
                <option key={opt.key} value={opt.key}>
                  {opt.label}
                </option>
              ))
            )}
          </select>
        </div>
        <div>
          <button
            type="button"
            className="btn-outline btn-full"
            disabled={loading || options.length === 0}
            onClick={handleLoad}
          >
            {loading ? "Memuat..." : "Muat Daftar Nilai"}
          </button>
        </div>
      </div>

      {loading ? (
        <div style={{ padding: "8px 0" }}>
          <div className="skeleton skeleton-line" style={{ width: "100%", height: 34 }} />
          <div className="skeleton skeleton-line" style={{ width: "100%", height: 34 }} />
          <div className="skeleton skeleton-line" style={{ width: "75%", height: 34 }} />
        </div>
      ) : rows.length === 0 ? (
        <EmptyState
          title="Belum ada daftar nilai dimuat"
          description="Pilih mata pelajaran dan kelas, lalu tekan Muat Daftar Nilai."
        />
      ) : (
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>NIS</th>
                <th>Nama Siswa</th>
                <th>Tugas</th>
                <th>UTS</th>
                <th>UAS</th>
                <th className="text-right">Akhir</th>
                <th>Predikat</th>
                <th>Catatan</th>
                <th>Aksi</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => {
                const hasAll = row.tugas !== "" && row.uts !== "" && row.uas !== "";
                const preview = hasAll
                  ? calcAkhirAndPredikat(row.tugas, row.uts, row.uas)
                  : {
                      akhir:
                        row.nilaiAkhir != null
                          ? Number(row.nilaiAkhir).toFixed(2)
                          : "-",
                      predikat: row.predikat || "-",
                    };
                return (
                  <tr key={row.siswaNis}>
                    <td className="mono">{row.siswaNis}</td>
                    <td><strong>{row.namaSiswa}</strong></td>
                    <td>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        step="0.01"
                        className="table-input"
                        value={row.tugas}
                        onChange={(e) => updateRow(row.siswaNis, "tugas", e.target.value)}
                      />
                    </td>
                    <td>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        step="0.01"
                        className="table-input"
                        value={row.uts}
                        onChange={(e) => updateRow(row.siswaNis, "uts", e.target.value)}
                      />
                    </td>
                    <td>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        step="0.01"
                        className="table-input"
                        value={row.uas}
                        onChange={(e) => updateRow(row.siswaNis, "uas", e.target.value)}
                      />
                    </td>
                    <td className="text-right mono">{preview.akhir}</td>
                    <td>
                      <span
                        className={`status-badge ${
                          preview.predikat === "D" ? "status-belum" : "status-lunas"
                        }`}
                      >
                        {preview.predikat}
                      </span>
                    </td>
                    <td>
                      <input
                        type="text"
                        className="table-input-wide"
                        placeholder="Catatan opsional"
                        value={row.catatan}
                        onChange={(e) =>
                          updateRow(row.siswaNis, "catatan", e.target.value)
                        }
                      />
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn-primary btn-sm"
                        disabled={savingNis === row.siswaNis}
                        onClick={() => handleSaveRow(row)}
                      >
                        {savingNis === row.siswaNis ? "..." : "Simpan"}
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
  );
}