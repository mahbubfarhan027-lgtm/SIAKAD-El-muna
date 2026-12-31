# SIAKAD El-Muna

**SIAKAD El-Muna** adalah proyek yang menggabungkan aplikasi **Desktop** dan **Web** ke dalam satu **database** terpusat, sehingga seluruh permintaan dari *client* diarahkan ke satu **backend** saja.

- **Aplikasi Desktop (`elmuna-Desktop`)** digunakan oleh **Tata Usaha (TU)** untuk administrasi siswa, pengelolaan tarif/tagihan, dan transaksi pembayaran di loket kasir.
- **Aplikasi Web (`elmuna-react` & `elmuna-Web`)** digunakan sebagai portal bagi **siswa** maupun **guru** untuk mengakses layanan SIAKAD sekolah.


## Alur Program

### 1. Tata Usaha / TU — Aplikasi Desktop (`elmuna-Desktop`)

> *Catatan: Pada versi saat ini, aplikasi Desktop belum dilengkapi halaman login tersendiri. Integrasi autentikasi menggunakan token (JWT) direncanakan pada pembaruan berikutnya.*

1. **Dashboard Keuangan**  
   Halaman utama yang menampilkan ringkasan data secara *real-time*, meliputi jumlah siswa aktif, pemasukan hari ini dan bulan ini, serta total tunggakan. Di halaman ini juga tersedia tabel **10 transaksi pembayaran terakhir**, tombol **Refresh Data** untuk menyinkronkan data terbaru dari database, serta sakelar **Mode Gelap / Terang** (*Dark/Light Mode*).

2. **Data Siswa**  
   Menu pengelolaan data induk siswa oleh petugas TU, mencakup penambahan siswa baru (otomatis terhubung ke pembuatan akun login siswa di backend), pembaruan identitas siswa, pencarian/filter per jenjang, serta penonaktifan siswa.

3. **Tarif & Tagihan**  
   Menu untuk membuat master tarif pembayaran (seperti SPP) dan menerbitkan tagihan secara **massal** — baik ke seluruh jenjang sekaligus maupun ke satu jenjang tertentu saja.

4. **Loket Kasir**  
   Tempat petugas TU mencatat transaksi pembayaran siswa (mendukung cicilan maupun pelunasan), melihat sisa tagihan otomatis, dan menerbitkan **kuitansi resmi** dalam format cetak printer maupun PDF.

### 2. Guru — Portal Web (`elmuna-react`)

1.  **Halaman Utama**
   Tampilan utama pada Guru adalah pintasan cepat untuk menuju input presensi, input nilai, Jadwal mengajar. dan juga menampilka informasi tugas yang diampu Guru *(jika wali kelas akan ada tambahan SK serta siswa yang Alpha > 3)*

2.  **Tabel Akademik**
    Tabel yang memuat input Nilai, input Presensi serta Jadwal Mengajar sang guru

3.  **Tabel Akun**
    Tabel yang memuat data akun dari Guru yang bisa digunakan untuk merubah password akun

4. **Tabel Sk & RIwayat**
    Tabel yang khusus dimiliki oleh Wali kelas yang mana jika ada siswa Alpha > 3 akan muncul pesan jumlah siswa yang Alpha tersebut pada saat memberikan sk *(Terbitkan SK)* akan muncul Form dibawah dengan pilihan Jenis Sk serta isi catatan yang nanti akan muncul di riwayat Sk 

### 3. Siswa — Portal Web (`elmuna-react`)

1. **Halaman Utama**
    Menampilkan informasi terkait Sisa Tagihan SPP, Alpha, Mapel, Status Sk lalu ada akses cepat menuju tabel Jadwal Pelajaran, Presensi, Niali Akademik, Tagihan & Kwitansi serta jadwal pelajaran.
   
2. **Tabel Akademik**
    yang berisi tampilan Jadwal pelajaran, Presensi, Nilai Akademik.
 
3. **Tabel Keuangan & Sk**
    tabel tagihan memuat sisa tagihan serta jumlahnya dan ada riwayat pembayaran dan bisa di cetak PDF untuk bukti Pembayarannya. Tabel SK untuk melihat isi Sk yang sudah diberikan oleh wali kelas nya.

4. **Tabel Akun**
    Tabel yang memuat biodata Akun siswa serta bisa mengubah password akun login

## Struktur Proyek


```text
SIAKAD-El-muna/
├── elmuna-backend/    # REST API server (Spring Boot, Maven, MySQL)
├── elmuna-Desktop/    # Aplikasi TU & Kasir (Java Swing, FlatLaf)
├── elmuna-react/      # Portal Web Siswa & Guru (React, Vite) — versi aktif
└── elmuna-Web/        # Portal Web versi awal (Vanilla JavaScript)
```

## Teknologi yang digunakan
| Bagian | Teknologi |
| --- | --- |
| Backend | Java, Spring Boot, Spring Security, Maven | 
| Database | MySQL |
| Desktop | Java Swing, FlatLaf |
| Web | React, Vite |


> **Catatan Pengembangan:**  
> Di repository ini terdapat dua proyek web, yaitu **`elmuna-Web`** dan **`elmuna-react`**. Secara fungsi tidak ada perbedaan di antara keduanya—**`elmuna-react`** merupakan hasil migrasi dari *vanilla JavaScript* (`elmuna-Web`) ke **React** agar lebih mudah dikembangkan dan dirawat ke depannya.

> projek ini dibuat guna melatih pemahaman tentang arsitektur Backend yang bisa digunakan oleh beberapa client dan mengikuti standar industri
