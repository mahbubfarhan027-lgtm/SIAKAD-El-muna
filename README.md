# SIAKAD El-Muna

**SIAKAD El-Muna** adalah proyek yang menggabungkan aplikasi **Desktop** dan **Web** ke dalam satu **database** terpusat, sehingga seluruh permintaan dari *client* diarahkan ke satu **backend** saja.

- **Aplikasi Desktop (`elmuna-Desktop`)** digunakan oleh **Tata Usaha (TU)** untuk administrasi siswa, pengelolaan tarif/tagihan, dan transaksi pembayaran di loket kasir.
- **Aplikasi Web (`elmuna-react` & `elmuna-Web`)** digunakan sebagai portal bagi **siswa** maupun **guru** untuk mengakses layanan SIAKAD sekolah.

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
