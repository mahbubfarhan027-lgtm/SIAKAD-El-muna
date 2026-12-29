import { useEffect, useState } from "react";
import { readPrintPayload } from "../lib/api";
import { formatRupiah, formatTanggalIndo } from "../lib/format";

function KopSurat() {
  return (
    <div className="print-kop">
      <h1>YAYASAN PENDIDIKAN EL-MUNA</h1>
      <p>Sistem Informasi Akademik & Keuangan Sekolah (SIAKAD El-muna)</p>
      <p>Jl. Pendidikan No. 1 — Telp. (0341) 000-000</p>
    </div>
  );
}

function MetaRow({ label, value }) {
  return (
    <tr>
      <td style={{ width: 190 }}>{label}</td>
      <td style={{ width: 16 }}>:</td>
      <td>{value || "-"}</td>
    </tr>
  );
}

export default function PrintPage() {
  const [payload] = useState(() => readPrintPayload());

  useEffect(() => {
    if (!payload) return;
    if (payload.type === "kuitansi") {
      document.title = `Kuitansi ${payload.data?.noKwitansi || ""}`;
    } else if (payload.type === "sk") {
      document.title = `SK ${payload.data?.nomorSk || ""}`;
    }
  }, [payload]);

  const d = payload?.data || {};

  return (
    <div className="print-bg">
      <div className="print-toolbar">
        <button type="button" className="btn-outline btn-sm" onClick={() => window.close()}>
          Tutup Halaman
        </button>
        <button type="button" className="btn-primary btn-sm" onClick={() => window.print()}>
          Cetak / Simpan PDF
        </button>
      </div>

      <main className="print-paper">
        {!payload ? (
          <div className="empty-box">
            <div className="empty-title">Tidak ada dokumen untuk dicetak</div>
            <div className="empty-desc">
              Buka kembali melalui tombol Cetak PDF dari portal Guru atau Siswa.
            </div>
          </div>
        ) : payload.type === "kuitansi" ? (
          <>
            <KopSurat />
            <div className="print-title">
              <h2>KUITANSI PEMBAYARAN</h2>
              <div>Nomor: {d.noKwitansi || "-"}</div>
            </div>
            <table className="print-meta">
              <tbody>
                <MetaRow
                  label="Telah Terima Dari"
                  value={`${d.namaSiswa || "-"} (NIS: ${d.nis || "-"})`}
                />
                <MetaRow label="Kelas / Jenjang" value={d.kelas} />
                <MetaRow label="Metode Pembayaran" value={d.metodeBayar} />
                <MetaRow
                  label="Tanggal Pembayaran"
                  value={formatTanggalIndo(d.tanggalBayar)}
                />
              </tbody>
            </table>
            <table className="print-detail">
              <thead>
                <tr>
                  <th>Uraian Pembayaran</th>
                  <th className="text-right">Jumlah</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>{d.namaTagihan || "Pembayaran SPP / Biaya Sekolah"}</td>
                  <td className="text-right">{formatRupiah(d.nominalBayar)}</td>
                </tr>
                <tr>
                  <td className="text-right"><strong>TOTAL DIBAYAR</strong></td>
                  <td className="text-right"><strong>{formatRupiah(d.nominalBayar)}</strong></td>
                </tr>
              </tbody>
            </table>
            <div className="print-ttd-wrap">
              <div className="print-ttd">
                <div>Dicetak pada {formatTanggalIndo(new Date())}</div>
                <div>Petugas Kasir TU,</div>
                <div className="print-ttd-space" />
                <div className="print-ttd-nama">{d.namaKasir || "Petugas TU"}</div>
              </div>
            </div>
          </>
        ) : (
          <>
            <KopSurat />
            <div className="print-title">
              <h2>SURAT KEPUTUSAN / PERINGATAN (SK)</h2>
              <div>Nomor: {d.nomorSk || "-"}</div>
            </div>
            <p className="print-paragraf">
              Yang bertanda tangan di bawah ini, Wali Kelas pada lingkungan Yayasan
              Pendidikan El-muna, dengan ini memberikan surat peringatan resmi kepada:
            </p>
            <table className="print-meta">
              <tbody>
                <MetaRow label="Nama Siswa" value={d.namaSiswa} />
                <MetaRow label="NIS" value={d.siswaNis} />
                <MetaRow
                  label="Jenjang / Kelas"
                  value={`${d.jenjang || "-"} ${d.kelas || "-"}`}
                />
                <MetaRow label="Jenis SK" value={d.jenisSk} />
                <MetaRow label="Jumlah Alpa (A)" value={`${d.jumlahAlpa || 0} kali`} />
                <MetaRow label="Status SK" value={d.statusSk || "TERBIT"} />
              </tbody>
            </table>
            <p className="print-paragraf">
              Berdasarkan rekapitulasi presensi kehadiran, yang bersangkutan telah tidak
              hadir tanpa keterangan (Alpa) sebanyak {d.jumlahAlpa || 0} kali sehingga
              melampaui batas ketentuan maksimal (lebih dari 3 kali).
            </p>
            {d.catatan && (
              <p className="print-paragraf">Catatan / Tindak Lanjut: {d.catatan}</p>
            )}
            <p className="print-paragraf">
              Demikian surat peringatan ini diterbitkan untuk menjadi perhatian bersama
              antara siswa, orang tua/wali murid, dan pihak sekolah.
            </p>
            <div className="print-ttd-wrap">
              <div className="print-ttd">
                <div>Diterbitkan tanggal {formatTanggalIndo(d.tanggalTerbit)}</div>
                <div>
                  Wali Kelas {d.jenjang || ""} {d.kelas || ""},
                </div>
                <div className="print-ttd-space" />
                <div className="print-ttd-nama">{d.namaWaliKelas || "Wali Kelas"}</div>
              </div>
            </div>
          </>
        )}
      </main>
    </div>
  );
}