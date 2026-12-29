const API_BASE_URL = "http://localhost:8083/api";

function getToken() {
  return localStorage.getItem("elmuna_token");
}

function getSavedUser() {
  const raw = localStorage.getItem("elmuna_user");
  try {
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function saveSession(token, user) {
  localStorage.setItem("elmuna_token", token);
  localStorage.setItem("elmuna_user", JSON.stringify(user));
}

function clearSession() {
  localStorage.removeItem("elmuna_token");
  localStorage.removeItem("elmuna_user");
}

function logout() {
  clearSession();
  window.location.href = "index.html";
}

function showAlert(element, message, type = "error") {
  element.textContent = message;
  element.className = `alert alert-${type}`;
}

function hideAlert(element) {
  element.textContent = "";
  element.className = "alert hidden";
}

/**
 * Fungsi utama untuk mengirim HTTP request ke elmuna-backend.
 */
async function apiFetch(path, options = {}) {
  const headers = { ...(options.headers || {}) };
  const token = getToken();

  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  if (options.body && !headers["Content-Type"]) {
    headers["Content-Type"] = "application/json";
  }

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new Error("Tidak bisa terhubung ke server backend (port 8083). Pastikan Spring Boot sudah menyala.");
  }

  // Ambil respons JSON kalau memang ada isinya
  const contentType = response.headers.get("content-type") || "";
  const data = contentType.includes("application/json")
    ? await response.json()
    : null;

  if (!response.ok) {
    if (response.status === 401 && path !== "/auth/login") {
      clearSession();
      window.location.href = "index.html";
      throw new Error("Sesi login berakhir. Silakan masuk kembali.");
    }
    if (response.status === 403 && path !== "/auth/login") {
      throw new Error(data?.message || "Akses ditolak untuk akun ini.");
    }
    throw new Error(data?.message || `Permintaan gagal (status ${response.status}).`);
  }

  return data;
}

/**
 * Penjaga halaman (route guard) sederhana agar halaman hanya bisa dibuka
 * oleh user yang sudah login dengan role yang sesuai.
 */
function requireRole(expectedRole) {
  const token = getToken();
  const user = getSavedUser();

  if (!token || !user) {
    window.location.href = "index.html";
    return null;
  }

  if (user.role !== expectedRole) {
    if (user.role === "GURU") {
      window.location.href = "guru.html";
    } else if (user.role === "SISWA") {
      window.location.href = "siswa.html";
    } else {
      window.location.href = "index.html";
    }
    return null;
  }

  return user;
}

/**
 * Handler reusable untuk form ganti password (dipakai Guru & Siswa).
 */
function setupChangePasswordForm(formId, alertId) {
  const form = document.getElementById(formId);
  const alertBox = document.getElementById(alertId);

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    hideAlert(alertBox);

    const passwordLama = form.passwordLama.value;
    const passwordBaru = form.passwordBaru.value;
    const btn = form.querySelector("button[type='submit']");
    btn.disabled = true;

    try {
      const result = await apiFetch("/auth/password", {
        method: "PUT",
        body: JSON.stringify({ passwordLama, passwordBaru }),
      });
      showAlert(alertBox, result?.message || "Password berhasil diperbarui.", "success");
      form.reset();
    } catch (err) {
      showAlert(alertBox, err.message, "error");
    } finally {
      btn.disabled = false;
    }
  });

}

  function openPrintPreview(type, data) {
  localStorage.setItem("elmuna_print_payload", JSON.stringify({ type, data }));
  window.open("print.html", "_blank");
}