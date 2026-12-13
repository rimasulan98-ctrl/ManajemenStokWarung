# Manajemen Stok Barang Warung (Java Thread & JDBC)

Aplikasi desktop berbasis **Java Swing** untuk mengelola data inventaris dan stok barang warung (CRUD: *Create, Read, Update, Delete*) yang terhubung dengan database **MySQL**. Proyek ini dibuat untuk memenuhi tugas praktikum/latihan **Java Coding Practice - Thread and Database**.

## Identitas Mahasiswa
* **Nama:** Tri Pilari Utama Sulan
* **NIM:** F1D02510094
* **Kelas:** D

---

## Arsitektur & Konsep yang Diterapkan

### 1. JDBC & DAO Pattern (`DatabaseConnection.java` & `ProdukDAO.java`)
Memisahkan logika akses database dari komponen antarmuka pengguna (GUI) agar kode lebih terstruktur dan mudah dikelola:
* **`Connection`:** Mengelola koneksi ke database MySQL (`db_warung`) menggunakan driver `mysql-connector-j-26.10.0.jar`.
* **`PreparedStatement`:** Digunakan pada seluruh operasi query (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) untuk mencegah celah keamanan *SQL Injection*.
* **`ResultSet`:** Membaca hasil query `SELECT` dari database dan memetakannya ke dalam objek model `Produk`.
* **Database Transaction (`setAutoCommit(false)`, `commit()`, `rollback()`):** Diterapkan pada operasi penulisan dan penghapusan data untuk menjamin integritas data—jika terjadi kesalahan di tengah proses, perubahan otomatis dibatalkan (*rollback*).

### 2. Multithreading & GUI Responsif (`MainFrame.java`)
Menerapkan pola **`DB on a Thread -> SwingUtilities.invokeLater -> UI/GUI`**:
* Seluruh eksekusi query database dijalankan di *background thread* terpisah (`new Thread(...)`) agar *Event Dispatch Thread* (EDT) tidak terblokir dan aplikasi tidak mengalami *freeze* (*Not Responding*).
* Saat operasi berlangsung, tombol aksi dinonaktifkan (*disabled*) untuk mencegah klik ganda dan label status menampilkan indikator proses (`Saving...`, `Updating...`, `Deleting...`).
* Setelah transaksi database selesai, `SwingUtilities.invokeLater()` digunakan untuk memperbarui komponen `JTable`, mengaktifkan kembali tombol, dan memperbarui label status secara *thread-safe*.

---

## Struktur Proyek

```text
ManajemenStokWarung/
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── Screenshot/
│   ├── 1-saving.png
│   ├── 2-hasil-simpan.png
│   ├── 3-updating.png
│   ├── 4-hasil-update.png
│   ├── 5-deleting.png
│   └── 6-hasil-hapus.png
├── src/
│   ├── DatabaseConnection.java
│   ├── MainFrame.java
│   ├── Produk.java
│   └── ProdukDAO.java
└── README.md