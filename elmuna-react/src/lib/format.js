export function formatRupiah(value) {
  return new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    minimumFractionDigits: 0,
  }).format(Number(value || 0));
}

export function formatTanggal(value) {
  if (!value) return "-";
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleDateString("id-ID", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
}

export function formatTanggalIndo(value) {
  if (!value) return "-";
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleDateString("id-ID", {
    day: "numeric",
    month: "long",
    year: "numeric",
  });
}

export function getNamaTagihan(jenisTagihan) {
  if (!jenisTagihan) return "Pembayaran Sekolah";
  if (typeof jenisTagihan === "string") return jenisTagihan;
  return jenisTagihan.namaTagihan || "Pembayaran Sekolah";
}

export function getTodayLocalIso() {
  const now = new Date();
  const offset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - offset).toISOString().slice(0, 10);
}

export function calcAkhirAndPredikat(tugas, uts, uas) {
  const t = Number(tugas || 0);
  const u1 = Number(uts || 0);
  const u2 = Number(uas || 0);
  const rounded = Math.round((t * 0.3 + u1 * 0.3 + u2 * 0.4) * 100) / 100;
  const predikat =
    rounded >= 90 ? "A" : rounded >= 80 ? "B" : rounded >= 70 ? "C" : "D";
  return { akhir: rounded.toFixed(2), predikat };
}