const loginForm = document.getElementById("loginForm");
const loginAlert = document.getElementById("loginAlert");
const loginBtn = document.getElementById("loginBtn");

// Jika sudah punya sesi aktif Guru/Siswa, langsung arahkan ke dashboard masing-masing
const existingToken = getToken();
const existingUser = getSavedUser();
if (existingToken && existingUser) {
  if (existingUser.role === "GURU") {
    window.location.href = "guru.html";
  } else if (existingUser.role === "SISWA") {
    window.location.href = "siswa.html";
  }
}

loginForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  hideAlert(loginAlert);

  const username = loginForm.username.value.trim();
  const password = loginForm.password.value;

  loginBtn.disabled = true;
  loginBtn.textContent = "Memeriksa...";

  try {
    const data = await apiFetch("/auth/login", {
      method: "POST",
      body: JSON.stringify({ username, password }),
    });

    if (data.user.role === "GURU") {
      saveSession(data.token, data.user);
      window.location.href = "guru.html";
    } else if (data.user.role === "SISWA") {
      saveSession(data.token, data.user);
      window.location.href = "siswa.html";
    } else {
      // Akun ADMIN_TU sementara menggunakan aplikasi Desktop TU/Kasir
      clearSession();
      showAlert(
        loginAlert,
        "Akun ADMIN_TU saat ini dikelola lewat aplikasi Desktop El-muna (TU & Kasir).",
        "error"
      );
    }
  } catch (err) {
    showAlert(loginAlert, err.message, "error");
  } finally {
    loginBtn.disabled = false;
    loginBtn.textContent = "Masuk";
  }
});