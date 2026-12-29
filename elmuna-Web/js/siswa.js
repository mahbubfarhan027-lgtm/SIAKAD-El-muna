let loggedSiswaProfile = null;
const currentUser = requireRole("SISWA");
document.getElementById("logoutBtn").addEventListener("click", logout);
setupChangePasswordForm("passwordForm", "passwordAlert");

function formatRupiah(value) {
  return new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    minimumFractionDigits: 0,
  }).format(Number(value || 0));
}

function formatTanggal(isoString) {
  if (!isoString) return "-";
  const date = new Date(isoString);
  if (Number.isNaN(date.getTime())) return isoString;
  return date.toLocaleString("id-ID", {
    dateStyle: "medium",
    timeStyle: "short",
  });
}

function getNamaTagihan(jenis) {
  if (!jenis) return "-";
  // Fallback aman sampai nama field pasti di JenisTagihan.java dikonfirmasi
  return jenis.namaTagihan || jenis.nama || jenis.namaJenis || `Tagihan #${jenis.id ?? "-"}`;
}

function renderStatusBadge(status) {
  const span = document.createElement("span");
  if (status === "LUNAS") {
    span.className = "status-badge status-lunas";
    span.textContent = "Lunas";
  } else if (status === "CICIL") {
    span.className = "status-badge status-cicil";
    span.textContent = "Cicil";
  } else {
    span.className = "status-badge status-belum";
    span.textContent = "Belum Lunas";
  }
  return span;
}

function renderEmptyRow(tbody, colspan, text) {
  tbody.innerHTML = "";
  const tr = document.createElement("tr");
  const td = document.createElement("td");
  td.colSpan = colspan;
  td.className = "empty-state";
  td.textContent = text;
  tr.appendChild(td);
  tbody.appendChild(tr);
}

function createCell(text, className = "") {
  const td = document.createElement("td");
  if (className) td.className = className;
  td.textContent = text;
  return td;
}

async function loadSiswaProfile() {
  const alertBox = document.getElementById("profileAlert");
  try {
    const siswa = await apiFetch("/siswa/me");
    loggedSiswaProfile = siswa;

    document.getElementById("greetingTitle").textContent = `Selamat datang, ${siswa.nama}`;
    document.getElementById("siswaNis").textContent = siswa.nis || "-";
    document.getElementById("siswaNama").textContent = siswa.nama || "-";
    document.getElementById("siswaKelas").textContent = `${siswa.jenjang || "-"} — ${siswa.kelas || "-"}`;
    document.getElementById("siswaJk").textContent =
      siswa.jenisKelamin === "L" ? "Laki-laki" : siswa.jenisKelamin === "P" ? "Perempuan" : (siswa.jenisKelamin || "-");
    document.getElementById("siswaWali").textContent = siswa.namaWali || "-";
    document.getElementById("siswaHpWali").textContent = siswa.noHpWali || "-";
  } catch (err) {
    document.getElementById("greetingTitle").textContent = "Gagal memuat profil siswa";
    showAlert(alertBox, err.message, "error");
  }
}

async function loadTagihan() {
  const alertBox = document.getElementById("tagihanAlert");
  const tbody = document.getElementById("tagihanTableBody");

  try {
    const list = await apiFetch("/tagihan/me");

    const total = list.reduce((sum, item) => sum + Number(item.totalTagihan || 0), 0);
    const sisa = list.reduce((sum, item) => sum + Number(item.sisaTagihan || 0), 0);

    document.getElementById("summaryJumlahTagihan").textContent = String(list.length);
    document.getElementById("summaryTotalTagihan").textContent = formatRupiah(total);

    const sisaEl = document.getElementById("summarySisaTagihan");
    sisaEl.textContent = formatRupiah(sisa);
    sisaEl.className = sisa > 0 ? "summary-value danger" : "summary-value success";

    if (list.length === 0) {
      renderEmptyRow(tbody, 4, "Belum ada tagihan untuk siswa ini.");
      return;
    }

    tbody.innerHTML = "";
    list.forEach((item) => {
      const tr = document.createElement("tr");
      tr.appendChild(createCell(getNamaTagihan(item.jenisTagihan)));
      tr.appendChild(createCell(formatRupiah(item.totalTagihan), "text-right"));
      tr.appendChild(createCell(formatRupiah(item.sisaTagihan), "text-right"));

      const statusTd = document.createElement("td");
      statusTd.appendChild(renderStatusBadge(item.statusBayar));
      tr.appendChild(statusTd);

      tbody.appendChild(tr);
    });
  } catch (err) {
    renderEmptyRow(tbody, 4, "Gagal memuat tagihan.");
    showAlert(alertBox, err.message, "error");
  }
}

async function loadPembayaran() {
  const alertBox = document.getElementById("pembayaranAlert");
  const tbody = document.getElementById("pembayaranTableBody");

  try {
    const list = await apiFetch("/pembayaran/me");

    if (list.length === 0) {
      renderEmptyRow(tbody, 7, "Belum ada riwayat transaksi pembayaran.");
      return;
    }

    tbody.innerHTML = "";
    list.forEach((trx) => {
  const tr = document.createElement("tr");
  tr.appendChild(createCell(trx.noKwitansi || "-", "mono"));
  tr.appendChild(createCell(getNamaTagihan(trx.tagihanSiswa?.jenisTagihan)));
  tr.appendChild(createCell(formatRupiah(trx.nominalBayar), "text-right"));
  tr.appendChild(createCell(trx.metodeBayar || "-"));
  tr.appendChild(createCell(trx.namaKasir || "-"));
  tr.appendChild(createCell(formatTanggal(trx.tanggalBayar)));

  const aksiTd = document.createElement("td");
  const btn = document.createElement("button");
  btn.type = "button";
  btn.className = "btn-outline btn-sm";
  btn.textContent = "Cetak PDF";
  btn.addEventListener("click", () => {
    openPrintPreview("kuitansi", {
      noKwitansi: trx.noKwitansi,
      namaTagihan: getNamaTagihan(trx.tagihanSiswa?.jenisTagihan),
      nominalBayar: trx.nominalBayar,
      metodeBayar: trx.metodeBayar,
      namaKasir: trx.namaKasir,
      tanggalBayar: trx.tanggalBayar,
      nis: loggedSiswaProfile?.nis || currentUser?.siswaNis,
      namaSiswa: loggedSiswaProfile?.nama || currentUser?.username,
      kelas: `${loggedSiswaProfile?.jenjang || ""} ${loggedSiswaProfile?.kelas || ""}`.trim(),
    });
  });
  aksiTd.appendChild(btn);
  tr.appendChild(aksiTd);

  tbody.appendChild(tr);
});
  } catch (err) {
    renderEmptyRow(tbody, 6, "Gagal memuat riwayat pembayaran.");
    showAlert(alertBox, err.message, "error");
  }
}

if (currentUser) {
  if (currentUser) {
  loadSiswaProfile();
  loadSkSiswa();
  loadJadwalSiswa();
  loadPresensiSiswa();
  loadNilaiSiswa();
  loadTagihan();
  loadPembayaran();
}
  function renderPresensiBadge(status) {
  const span = document.createElement("span");
  if (status === "HADIR") {
    span.className = "status-badge status-lunas";
    span.textContent = "Hadir";
  } else if (status === "SAKIT" || status === "IZIN") {
    span.className = "status-badge status-cicil";
    span.textContent = status === "SAKIT" ? "Sakit" : "Izin";
  } else {
    span.className = "status-badge status-belum";
    span.textContent = "Alpa";
  }
  return span;
}

async function loadJadwalSiswa() {
  const alertBox = document.getElementById("jadwalAlert");
  const tbody = document.getElementById("jadwalTableBody");
  try {
    const list = await apiFetch("/akademik/siswa/jadwal");
    if (list.length === 0) {
      renderEmptyRow(tbody, 5, "Belum ada jadwal pelajaran untuk kelas ini.");
      return;
    }
    tbody.innerHTML = "";
    list.forEach((j) => {
      const tr = document.createElement("tr");
      tr.appendChild(createCell(j.hari));
      tr.appendChild(createCell(`${j.jamMulai} – ${j.jamSelesai}`, "mono"));
      tr.appendChild(createCell(`${j.namaMapel} (${j.kodeMapel})`));
      tr.appendChild(createCell(j.namaGuru));
      tr.appendChild(createCell(j.ruangan));
      tbody.appendChild(tr);
    });
  } catch (err) {
    renderEmptyRow(tbody, 5, "Gagal memuat jadwal pelajaran.");
    showAlert(alertBox, err.message, "error");
  }
}

async function loadPresensiSiswa() {
  const alertBox = document.getElementById("presensiAlert");
  const warnBox = document.getElementById("presensiWarning");
  const tbody = document.getElementById("presensiTableBody");
  try {
    const data = await apiFetch("/akademik/siswa/presensi");
    const r = data.ringkasan;
    document.getElementById("sumHadir").textContent = String(r.hadir);
    document.getElementById("sumSakit").textContent = String(r.sakit);
    document.getElementById("sumIzin").textContent = String(r.izin);
    document.getElementById("sumAlpa").textContent = String(r.alpa);

    if (r.peringatanAlpa) {
      warnBox.textContent = `Peringatan: Jumlah Alpa Anda mencapai ${r.alpa} kali (lebih dari 3). Segera hubungi Wali Kelas.`;
      warnBox.classList.remove("hidden");
    } else {
      warnBox.classList.add("hidden");
    }

    if (data.riwayat.length === 0) {
      renderEmptyRow(tbody, 6, "Belum ada catatan presensi.");
      return;
    }
    tbody.innerHTML = "";
    data.riwayat.forEach((p) => {
      const tr = document.createElement("tr");
      tr.appendChild(createCell(p.tanggal, "mono"));
      tr.appendChild(createCell(p.hari));
      tr.appendChild(createCell(p.namaMapel));
      tr.appendChild(createCell(p.namaGuru));
      const stTd = document.createElement("td");
      stTd.appendChild(renderPresensiBadge(p.status));
      tr.appendChild(stTd);
      tr.appendChild(createCell(p.keterangan || "-"));
      tbody.appendChild(tr);
    });
  } catch (err) {
    renderEmptyRow(tbody, 6, "Gagal memuat presensi.");
    showAlert(alertBox, err.message, "error");
  }
}

async function loadNilaiSiswa() {
  const alertBox = document.getElementById("nilaiAlert");
  const tbody = document.getElementById("nilaiTableBody");
  try {
    const list = await apiFetch("/akademik/siswa/nilai");
    if (list.length === 0) {
      renderEmptyRow(tbody, 9, "Belum ada nilai yang diinput guru.");
      return;
    }
    tbody.innerHTML = "";
    list.forEach((n) => {
      const tr = document.createElement("tr");
      tr.appendChild(createCell(`${n.namaMapel} (${n.kodeMapel})`));
      tr.appendChild(createCell(n.semester));
      tr.appendChild(createCell(String(n.kkm), "text-right"));
      tr.appendChild(createCell(Number(n.tugas).toFixed(2), "text-right"));
      tr.appendChild(createCell(Number(n.uts).toFixed(2), "text-right"));
      tr.appendChild(createCell(Number(n.uas).toFixed(2), "text-right"));
      tr.appendChild(createCell(Number(n.nilaiAkhir).toFixed(2), "text-right mono"));

      const predTd = document.createElement("td");
      const badge = document.createElement("span");
      badge.className = Number(n.nilaiAkhir) >= Number(n.kkm)
        ? "status-badge status-lunas" : "status-badge status-belum";
      badge.textContent = n.predikat;
      predTd.appendChild(badge);
      tr.appendChild(predTd);
      tr.appendChild(createCell(n.catatan || "-"));
      tbody.appendChild(tr);
    });
  } catch (err) {
    renderEmptyRow(tbody, 9, "Gagal memuat nilai akademik.");
    showAlert(alertBox, err.message, "error");
  }
}

async function loadSkSiswa() {
  const section = document.getElementById("skSiswaSection");
  const tbody = document.getElementById("skSiswaBody");
  try {
    const list = await apiFetch("/akademik/siswa/sk");
    if (list.length === 0) {
      section.classList.add("hidden");
      return;
    }
    section.classList.remove("hidden");
    tbody.innerHTML = "";
    list.forEach((sk) => {
      const tr = document.createElement("tr");
      tr.className = "row-warning";
      tr.appendChild(createCell(sk.nomorSk, "mono"));
      tr.appendChild(createCell(sk.jenisSk));
      tr.appendChild(createCell(String(sk.jumlahAlpa), "text-right"));
      tr.appendChild(createCell(sk.tanggalTerbit, "mono"));
      tr.appendChild(createCell(sk.namaWaliKelas));
      tr.appendChild(createCell(sk.statusSk));
      tr.appendChild(createCell(sk.catatan || "-"));
      const aksiTd = document.createElement("td");
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "btn-danger";
      btn.textContent = "Cetak SK";
      btn.addEventListener("click", () => openPrintPreview("sk", sk));
      aksiTd.appendChild(btn);
      tr.appendChild(aksiTd);
      tbody.appendChild(tr);
    });
  } catch {
    section.classList.add("hidden");
  }
}
}