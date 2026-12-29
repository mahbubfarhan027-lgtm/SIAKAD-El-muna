const currentUser = requireRole("GURU");
document.getElementById("logoutBtn").addEventListener("click", logout);
setupChangePasswordForm("passwordForm", "passwordAlert");

let jadwalList = [];
let currentPresensiRows = [];

function getTodayLocalIso() {
  const now = new Date();
  const offset = now.getTimezoneOffset() * 60000;
  return new Date(now.getTime() - offset).toISOString().slice(0, 10);
}

function makeCell(text, className = "") {
  const td = document.createElement("td");
  if (className) td.className = className;
  td.textContent = text;
  return td;
}

function renderEmpty(tbody, colspan, text) {
  tbody.innerHTML = "";
  const tr = document.createElement("tr");
  const td = makeCell(text, "empty-state");
  td.colSpan = colspan;
  tr.appendChild(td);
  tbody.appendChild(tr);
}

function calcAkhirAndPredikat(t, u1, u2) {
  const akhir = Number(t || 0) * 0.3 + Number(u1 || 0) * 0.3 + Number(u2 || 0) * 0.4;
  const rounded = Math.round(akhir * 100) / 100;
  const predikat = rounded >= 90 ? "A" : rounded >= 80 ? "B" : rounded >= 70 ? "C" : "D";
  return { akhir: rounded.toFixed(2), predikat };
}

async function loadGuruProfile() {
  const alertBox = document.getElementById("profileAlert");
  try {
    const guru = await apiFetch("/guru/me");
    document.getElementById("greetingTitle").textContent = `Selamat datang, ${guru.namaLengkap}`;
    document.getElementById("guruNip").textContent = guru.nip || "-";
    document.getElementById("guruNama").textContent = guru.namaLengkap || "-";
    document.getElementById("guruBidang").textContent = guru.bidangStudi || "-";
    document.getElementById("guruJk").textContent =
      guru.jenisKelamin === "L" ? "Laki-laki" : guru.jenisKelamin === "P" ? "Perempuan" : "-";
    document.getElementById("guruEmail").textContent = guru.email || "-";
    document.getElementById("guruHp").textContent = guru.noHp || "-";
  } catch (err) {
    document.getElementById("greetingTitle").textContent = "Gagal memuat profil";
    showAlert(alertBox, err.message, "error");
  }
}

async function loadJadwalGuru() {
  const alertBox = document.getElementById("jadwalAlert");
  const tbody = document.getElementById("jadwalTableBody");
  const presensiSelect = document.getElementById("presensiJadwalSelect");
  const nilaiSelect = document.getElementById("nilaiKelasSelect");

  try {
    jadwalList = await apiFetch("/akademik/guru/jadwal");
    presensiSelect.innerHTML = "";
    nilaiSelect.innerHTML = "";

    if (jadwalList.length === 0) {
      renderEmpty(tbody, 6, "Belum ada jadwal mengajar untuk akun ini.");
      return;
    }

    tbody.innerHTML = "";
    const uniqueNilaiKeys = new Set();

    jadwalList.forEach((j) => {
      const tr = document.createElement("tr");
      tr.appendChild(makeCell(j.hari));
      tr.appendChild(makeCell(`${j.jamMulai} – ${j.jamSelesai}`, "mono"));
      tr.appendChild(makeCell(`${j.namaMapel} (${j.kodeMapel})`));
      tr.appendChild(makeCell(`${j.jenjang} ${j.kelas}`));
      tr.appendChild(makeCell(j.ruangan));
      tr.appendChild(makeCell(j.semester));
      tbody.appendChild(tr);

      const opt = document.createElement("option");
      opt.value = String(j.id);
      opt.textContent = `${j.hari} ${j.jamMulai}-${j.jamSelesai} • ${j.namaMapel} (${j.jenjang} ${j.kelas})`;
      presensiSelect.appendChild(opt);

      const key = `${j.mapelId}|${j.jenjang}|${j.kelas}|${j.semester}`;
      if (!uniqueNilaiKeys.has(key)) {
        uniqueNilaiKeys.add(key);
        const nOpt = document.createElement("option");
        nOpt.value = key;
        nOpt.textContent = `${j.namaMapel} — ${j.jenjang} ${j.kelas} (${j.semester})`;
        nilaiSelect.appendChild(nOpt);
      }
    });
  } catch (err) {
    renderEmpty(tbody, 6, "Gagal memuat jadwal mengajar.");
    showAlert(alertBox, err.message, "error");
  }
}

async function loadPresensiForm() {
  const alertBox = document.getElementById("presensiAlert");
  const tbody = document.getElementById("presensiTableBody");
  const saveBtn = document.getElementById("savePresensiBtn");
  const jadwalId = document.getElementById("presensiJadwalSelect").value;
  const tanggal = document.getElementById("presensiTanggal").value;
  hideAlert(alertBox);

  if (!jadwalId || !tanggal) {
    showAlert(alertBox, "Pilih jadwal dan tanggal terlebih dahulu.", "error");
    return;
  }

  try {
    const data = await apiFetch(`/akademik/guru/presensi?jadwalId=${jadwalId}&tanggal=${tanggal}`);
    currentPresensiRows = data.rows || [];
    if (currentPresensiRows.length === 0) {
      renderEmpty(tbody, 5, "Tidak ada siswa aktif di kelas ini.");
      saveBtn.disabled = true;
      return;
    }

    tbody.innerHTML = "";
    currentPresensiRows.forEach((row) => {
      const tr = document.createElement("tr");
      tr.dataset.nis = row.siswaNis;
      tr.appendChild(makeCell(row.siswaNis, "mono"));
      tr.appendChild(makeCell(row.namaSiswa));
      tr.appendChild(makeCell(row.jenisKelamin || "-"));

      const statusTd = document.createElement("td");
      const sel = document.createElement("select");
      sel.className = "table-input status-select";
      ["HADIR", "SAKIT", "IZIN", "ALPA"].forEach((st) => {
        const opt = document.createElement("option");
        opt.value = st;
        opt.textContent = st;
        if (st === row.status) opt.selected = true;
        sel.appendChild(opt);
      });
      statusTd.appendChild(sel);
      tr.appendChild(statusTd);

      const ketTd = document.createElement("td");
      const input = document.createElement("input");
      input.type = "text";
      input.className = "table-input-wide ket-input";
      input.placeholder = "Opsional";
      input.value = row.keterangan || "";
      ketTd.appendChild(input);
      tr.appendChild(ketTd);

      tbody.appendChild(tr);
    });

    saveBtn.disabled = false;
    if (data.sudahTercatat) {
      showAlert(alertBox, `Menampilkan presensi tersimpan untuk ${tanggal}. Anda bisa memperbarui lalu simpan ulang.`, "success");
    }
  } catch (err) {
    saveBtn.disabled = true;
    showAlert(alertBox, err.message, "error");
  }
}

async function savePresensi() {
  const alertBox = document.getElementById("presensiAlert");
  const saveBtn = document.getElementById("savePresensiBtn");
  const jadwalId = Number(document.getElementById("presensiJadwalSelect").value);
  const tanggal = document.getElementById("presensiTanggal").value;
  hideAlert(alertBox);

  const trs = document.querySelectorAll("#presensiTableBody tr[data-nis]");
  const items = Array.from(trs).map((tr) => ({
    siswaNis: tr.dataset.nis,
    status: tr.querySelector(".status-select").value,
    keterangan: tr.querySelector(".ket-input").value.trim(),
  }));

  saveBtn.disabled = true;
  try {
    const res = await apiFetch("/akademik/guru/presensi", {
      method: "POST",
      body: JSON.stringify({ jadwalId, tanggal, items }),
    });
    showAlert(alertBox, res.message, "success");
    await loadWaliKelasRekap();
  } catch (err) {
    showAlert(alertBox, err.message, "error");
  } finally {
    saveBtn.disabled = false;
  }
}

async function loadNilaiForm() {
  const alertBox = document.getElementById("nilaiAlert");
  const tbody = document.getElementById("nilaiTableBody");
  const key = document.getElementById("nilaiKelasSelect").value;
  hideAlert(alertBox);

  if (!key) {
    showAlert(alertBox, "Pilih mata pelajaran dan kelas terlebih dahulu.", "error");
    return;
  }
  const [mapelId, jenjang, kelas, semester] = key.split("|");
  const params = new URLSearchParams({ mapelId, jenjang, kelas, semester });

  try {
    const rows = await apiFetch(`/akademik/guru/nilai?${params.toString()}`);
    if (rows.length === 0) {
      renderEmpty(tbody, 9, "Tidak ada siswa aktif di kelas ini.");
      return;
    }

    tbody.innerHTML = "";
    rows.forEach((row) => {
      const tr = document.createElement("tr");
      tr.appendChild(makeCell(row.siswaNis, "mono"));
      tr.appendChild(makeCell(row.namaSiswa));

      const makeNumInput = (val) => {
        const inp = document.createElement("input");
        inp.type = "number";
        inp.min = "0";
        inp.max = "100";
        inp.step = "0.01";
        inp.className = "table-input";
        inp.value = val !== null && val !== undefined ? val : "";
        return inp;
      };

      const inpTugas = makeNumInput(row.tugas);
      const inpUts = makeNumInput(row.uts);
      const inpUas = makeNumInput(row.uas);

      [inpTugas, inpUts, inpUas].forEach((inp) => {
        const td = document.createElement("td");
        td.appendChild(inp);
        tr.appendChild(td);
      });

      const akhirTd = makeCell(row.nilaiAkhir !== null ? Number(row.nilaiAkhir).toFixed(2) : "-", "text-right mono");
      const predTd = document.createElement("td");
      const predBadge = document.createElement("span");
      predBadge.className = "status-badge status-lunas";
      predBadge.textContent = row.predikat || "-";
      predTd.appendChild(predBadge);
      tr.appendChild(akhirTd);
      tr.appendChild(predTd);

      const updatePreview = () => {
        const { akhir, predikat } = calcAkhirAndPredikat(inpTugas.value, inpUts.value, inpUas.value);
        akhirTd.textContent = akhir;
        predBadge.textContent = predikat;
      };
      inpTugas.addEventListener("input", updatePreview);
      inpUts.addEventListener("input", updatePreview);
      inpUas.addEventListener("input", updatePreview);

      const catTd = document.createElement("td");
      const inpCat = document.createElement("input");
      inpCat.type = "text";
      inpCat.className = "table-input-wide";
      inpCat.value = row.catatan || "";
      inpCat.placeholder = "Catatan";
      catTd.appendChild(inpCat);
      tr.appendChild(catTd);

      const aksiTd = document.createElement("td");
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "btn-primary btn-sm";
      btn.textContent = "Simpan";
      btn.addEventListener("click", async () => {
        hideAlert(alertBox);
        if (inpTugas.value === "" || inpUts.value === "" || inpUas.value === "") {
          showAlert(alertBox, `Lengkapi nilai Tugas, UTS, dan UAS untuk ${row.namaSiswa}.`, "error");
          return;
        }
        btn.disabled = true;
        try {
          const saved = await apiFetch("/akademik/guru/nilai", {
            method: "POST",
            body: JSON.stringify({
              siswaNis: row.siswaNis,
              mapelId: Number(mapelId),
              semester,
              tugas: Number(inpTugas.value),
              uts: Number(inpUts.value),
              uas: Number(inpUas.value),
              catatan: inpCat.value.trim(),
            }),
          });
          akhirTd.textContent = Number(saved.nilaiAkhir).toFixed(2);
          predBadge.textContent = saved.predikat;
          showAlert(alertBox, `Nilai ${row.namaSiswa} berhasil disimpan (${saved.nilaiAkhir} / ${saved.predikat}).`, "success");
        } catch (err) {
          showAlert(alertBox, err.message, "error");
        } finally {
          btn.disabled = false;
        }
      });
      aksiTd.appendChild(btn);
      tr.appendChild(aksiTd);

      tbody.appendChild(tr);
    });
  } catch (err) {
    showAlert(alertBox, err.message, "error");
  }
}

async function loadWaliKelasRekap() {
  const section = document.getElementById("waliKelasSection");
  const alertBox = document.getElementById("waliAlert");
  const banner = document.getElementById("waliWarningBanner");
  const rekapBody = document.getElementById("waliRekapBody");
  const skBody = document.getElementById("skListBody");

  try {
    const data = await apiFetch("/akademik/guru/wali-kelas/rekap");
    if (!data.isWaliKelas) {
      section.classList.add("hidden");
      return;
    }

    section.classList.remove("hidden");
    document.getElementById("waliKelasTitle").textContent =
      `Panel Wali Kelas — ${data.jenjang} ${data.kelas} (${data.tahunAjaran})`;
    document.getElementById("waliTotalSiswa").textContent = String(data.totalSiswa);
    document.getElementById("waliPerluSk").textContent = String(data.jumlahPerluSk);
    document.getElementById("waliTotalSk").textContent = String(data.skList.length);

    if (data.jumlahPerluSk > 0) {
      banner.textContent = `Perhatian: Ada ${data.jumlahPerluSk} siswa dengan jumlah Alpa lebih dari 3. Segera tindak lanjuti dengan penerbitan SK.`;
      banner.classList.remove("hidden");
    } else {
      banner.classList.add("hidden");
    }

    rekapBody.innerHTML = "";
    data.rekap.forEach((r) => {
      const tr = document.createElement("tr");
      if (r.perluSk) tr.className = "row-warning";
      tr.appendChild(makeCell(r.nis, "mono"));
      tr.appendChild(makeCell(r.nama));
      tr.appendChild(makeCell(r.jenisKelamin || "-"));
      tr.appendChild(makeCell(`${r.namaWali || "-"} (${r.noHpWali || "-"})`));
      tr.appendChild(makeCell(String(r.hadir), "text-right"));
      tr.appendChild(makeCell(String(r.sakit), "text-right"));
      tr.appendChild(makeCell(String(r.izin), "text-right"));
      tr.appendChild(makeCell(String(r.alpa), "text-right"));

      const stTd = document.createElement("td");
      const badge = document.createElement("span");
      if (r.perluSk) {
        badge.className = "status-badge status-belum";
        badge.textContent = r.jumlahSk > 0 ? `Perlu SK (${r.jumlahSk} SK)` : "Perlu SK";
      } else if (r.alpa === 3) {
        badge.className = "status-badge status-cicil";
        badge.textContent = "Pantau (A=3)";
      } else {
        badge.className = "status-badge status-lunas";
        badge.textContent = "Aman";
      }
      stTd.appendChild(badge);
      tr.appendChild(stTd);

      const actTd = document.createElement("td");
      if (r.perluSk) {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "btn-danger";
        btn.textContent = "Terbitkan SK";
        btn.addEventListener("click", () => {
          document.getElementById("skSiswaNis").value = r.nis;
          document.getElementById("skFormTitle").textContent =
            `Terbitkan SK untuk ${r.nama} (${r.nis}) — ${r.alpa} Alpa`;
          document.getElementById("skCatatan").value =
            `Peringatan atas ketidakhadiran tanpa keterangan (Alpa) sebanyak ${r.alpa} kali pada semester Ganjil 2026/2027. Wali murid (${r.namaWali || "-"}) dimohon berkoordinasi dengan wali kelas.`;
          document.getElementById("skFormBox").classList.remove("hidden");
          document.getElementById("skFormBox").scrollIntoView({ behavior: "smooth" });
        });
        actTd.appendChild(btn);
      } else {
        actTd.textContent = "-";
      }
      tr.appendChild(actTd);

      rekapBody.appendChild(tr);
    });

    if (data.skList.length === 0) {
      renderEmpty(skBody, 6, "Belum ada SK yang diterbitkan.");
    } else {
      skBody.innerHTML = "";
      data.skList.forEach((sk) => {
        const tr = document.createElement("tr");
        tr.appendChild(makeCell(sk.nomorSk, "mono"));
        tr.appendChild(makeCell(`${sk.namaSiswa} (${sk.siswaNis})`));
        tr.appendChild(makeCell(sk.jenisSk));
        tr.appendChild(makeCell(String(sk.jumlahAlpa), "text-right"));
        tr.appendChild(makeCell(sk.tanggalTerbit));

        const stTd = document.createElement("td");
        const wrap = document.createElement("div");
        wrap.className = "sk-actions";
        const sel = document.createElement("select");
        sel.className = "table-input";
        ["TERBIT", "DITINDAKLANJUTI", "SELESAI"].forEach((s) => {
          const o = document.createElement("option");
          o.value = s;
          o.textContent = s;
          if (s === sk.statusSk) o.selected = true;
          sel.appendChild(o);
        });
        const updBtn = document.createElement("button");
        updBtn.type = "button";
        updBtn.className = "btn-outline btn-sm";
        updBtn.textContent = "Update";
        updBtn.addEventListener("click", async () => {
          try {
            const res = await apiFetch(`/akademik/guru/wali-kelas/sk/${sk.id}/status`, {
              method: "PATCH",
              body: JSON.stringify({ statusSk: sel.value }),
            });
            showAlert(alertBox, res.message, "success");
          } catch (err) {
            showAlert(alertBox, err.message, "error");
          }
        });
        wrap.appendChild(sel);
        wrap.appendChild(updBtn);
        const printBtn = document.createElement("button");
        printBtn.type = "button";
        printBtn.className = "btn-outline btn-sm";
        printBtn.textContent = "Cetak PDF";
        printBtn.addEventListener("click", () => openPrintPreview("sk", sk));
        wrap.appendChild(printBtn);
        stTd.appendChild(wrap);
        tr.appendChild(stTd);

        skBody.appendChild(tr);
      });
    }
  } catch (err) {
    showAlert(alertBox, err.message, "error");
  }
}

document.getElementById("loadPresensiBtn").addEventListener("click", loadPresensiForm);
document.getElementById("savePresensiBtn").addEventListener("click", savePresensi);
document.getElementById("loadNilaiBtn").addEventListener("click", loadNilaiForm);
document.getElementById("cancelSkBtn").addEventListener("click", () => {
  document.getElementById("skFormBox").classList.add("hidden");
});

document.getElementById("skForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const alertBox = document.getElementById("waliAlert");
  hideAlert(alertBox);

  try {
    const sk = await apiFetch("/akademik/guru/wali-kelas/sk", {
      method: "POST",
      body: JSON.stringify({
        siswaNis: document.getElementById("skSiswaNis").value,
        jenisSk: document.getElementById("skJenis").value,
        catatan: document.getElementById("skCatatan").value.trim(),
      }),
    });
    document.getElementById("skFormBox").classList.add("hidden");
    showAlert(alertBox, `SK ${sk.nomorSk} untuk ${sk.namaSiswa} berhasil diterbitkan.`, "success");
    await loadWaliKelasRekap();
  } catch (err) {
    showAlert(alertBox, err.message, "error");
  }
});

if (currentUser) {
  document.getElementById("presensiTanggal").value = getTodayLocalIso();
  loadGuruProfile();
  loadJadwalGuru();
  loadWaliKelasRekap();
}