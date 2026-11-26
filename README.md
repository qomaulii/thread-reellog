# REELLOG | K-Drama & Movie Tracker

REELLOG merupakan aplikasi desktop berbasis **Java Swing** untuk mencatat dan mengelola koleksi drama Korea serta film. Aplikasi terhubung dengan database **MySQL `reellog_db`** melalui JDBC. Pengguna dapat menambahkan, melihat, mengubah, dan menghapus data konten, sekaligus mencatat status serta progres tontonan.

Proyek ini dibuat untuk menerapkan materi **Java Coding Practice: Thread and Database**, khususnya JDBC, DAO, PreparedStatement, ResultSet, transaksi database, multithreading, dan pengelolaan antarmuka Swing.

## 1. Tujuan dan Manfaat

Tujuan pengembangan REELLOG adalah menyediakan pencatatan koleksi drama dan film secara terpusat serta menerapkan pemrosesan database tanpa menghambat respons antarmuka.

Manfaat aplikasi:
- Mengelola data drama dan film dalam satu database.
- Mencatat status tontonan, rating, genre, dan tahun rilis.
- Memantau progres drama berdasarkan episode dan film berdasarkan posisi waktu.
- Mempraktikkan operasi CRUD menggunakan Java dan MySQL.
- Menjaga GUI tetap responsif ketika operasi database berlangsung di background thread.

## 2. Fitur Utama

- Dashboard ringkasan jumlah seluruh koleksi, drama, film, dan konten yang sedang ditonton.
- CRUD konten melalui formulir tambah dan edit.
- Kategori konten Drama dan Movie.
- Status tontonan: Plan to Watch, Watching, Completed, On Hold, dan Dropped.
- Progres drama berdasarkan episode.
- Progres film berdasarkan posisi waktu dengan format `HH:MM:SS`.
- Indikator proses saat menyimpan, memperbarui, menghapus, dan memuat data.
- Penyimpanan data pada MySQL melalui JDBC.

## 3. Teknologi yang Digunakan

| Komponen | Teknologi |
|---|---|
| Bahasa pemrograman | Java |
| Antarmuka desktop | Java Swing |
| Database | MySQL (`reellog_db`) |
| Konektivitas database | JDBC |
| Driver | MySQL Connector/J |
| Pengolahan query | PreparedStatement |
| Pembacaan hasil query | ResultSet |
| Pola akses data | Data Access Object (DAO) |
| Pemrosesan asinkron | Java Thread |
| Pembaruan antarmuka | SwingUtilities.invokeLater() |
| IDE dan server lokal | Visual Studio Code dan Laragon |

## 4. Struktur Proyek

```text
REELLOG/
├── database/
│   └── reellog_db.sql
├── lib/
│   └── mysql-connector-j-*.jar
├── screenshots/
│   ├── image1.png
│   ├── image2.png
│   └── image3.png
├── src/
│   ├── App.java
│   ├── DatabaseConnection.java
│   ├── Content.java
│   ├── ContentDAO.java
│   ├── ContentService.java
│   ├── MainFrame.java
│   ├── DashboardPanel.java
│   ├── CollectionPanel.java
│   └── ContentForm.java
└── README.md
```

### Fungsi setiap file Java

| File | Fungsi |
|---|---|
| `App.java` | Titik masuk aplikasi, mengatur font dan warna global, serta menjalankan GUI pada Swing EDT. |
| `DatabaseConnection.java` | Mengatur koneksi JDBC ke MySQL `reellog_db`. |
| `Content.java` | Model/objek yang merepresentasikan data drama atau film, termasuk atribut dan progres tontonan. |
| `ContentDAO.java` | Menangani query CRUD, PreparedStatement, ResultSet, transaksi, serta penyimpanan progres dan riwayat aktivitas. |
| `ContentService.java` | Menjalankan operasi DAO pada background thread dan mengirim hasilnya kembali ke Swing EDT. |
| `MainFrame.java` | Mengatur jendela utama, tab Dashboard dan My Collection, event tombol, serta status proses. |
| `DashboardPanel.java` | Menampilkan ringkasan jumlah koleksi, drama, film, dan konten yang sedang ditonton. |
| `CollectionPanel.java` | Menampilkan tabel koleksi, progres, status, dan tombol operasi CRUD. |
| `ContentForm.java` | Menyediakan formulir tambah/edit serta validasi input konten. |

## 5. Implementasi Thread

Thread diterapkan pada **`ContentService.java`** untuk memisahkan operasi database dari **Event Dispatch Thread (EDT)** yang mengelola antarmuka Swing.

Jika query database dijalankan langsung pada EDT, GUI harus menunggu operasi selesai dan dapat mengalami *UI freeze*. Oleh karena itu, REELLOG menjalankan operasi database pada background thread agar antarmuka tetap dapat merespons.

Penerapannya terdapat pada metode berikut:

| Metode | Proses | Nama Thread |
|---|---|---|
| `loadAll()` | Mengambil seluruh data koleksi | `REELLOG-Load-Thread` |
| `save()` | Menyimpan konten baru | `REELLOG-Insert-Thread` |
| `update()` | Memperbarui data konten | `REELLOG-Update-Thread` |
| `delete()` | Menghapus konten | `REELLOG-Delete-Thread` |

Setelah proses database selesai, `ContentService` menggunakan **`SwingUtilities.invokeLater()`** untuk menjalankan callback pada EDT. Callback tersebut memperbarui tabel, dashboard, label status, atau menampilkan pesan kesalahan.

Alur implementasi:

```text
Pengguna menekan tombol pada GUI
              |
              v
Event handler di MainFrame.java
              |
              v
Tombol aksi dinonaktifkan
Status proses ditampilkan
              |
              v
ContentService membuat background thread
              |
              v
ContentDAO menjalankan query JDBC
              |
              v
SwingUtilities.invokeLater()
              |
              v
Callback dijalankan pada Swing EDT
              |
              v
GUI diperbarui dan tombol diaktifkan kembali
```

**`MainFrame.java`** mengatur indikator seperti `Saving your content...`, `Saving your changes...`, dan `Deleting content...`. Indikator proses dipertahankan sekurang-kurangnya lima detik menggunakan `javax.swing.Timer`, tanpa menjalankan `Thread.sleep()` pada EDT. Setelah operasi berhasil, aplikasi menampilkan pesan keberhasilan dan memuat ulang koleksi.

## 6. Implementasi Database

Koneksi ke MySQL dibuat oleh `DatabaseConnection.java`. Kelas `ContentDAO.java` memisahkan query SQL dari kode antarmuka dan menyediakan operasi:

- **Create:** menyimpan konten, progres awal, dan aktivitas awal.
- **Read:** mengambil data konten beserta progres melalui `LEFT JOIN`.
- **Update:** memperbarui informasi konten dan progres.
- **Delete:** menghapus data riwayat dan progres terkait sebelum menghapus konten.

`PreparedStatement` digunakan untuk mengirim nilai input sebagai parameter query, sedangkan `ResultSet` digunakan untuk membaca hasil query. Operasi perubahan data menggunakan transaksi melalui `setAutoCommit(false)`, `commit()`, dan `rollback()` agar perubahan terkait dapat disimpan atau dibatalkan secara konsisten.

### Struktur database

Database yang digunakan bernama **`reellog_db`**, dengan tabel:

| Tabel | Fungsi |
|---|---|
| `contents` | Menyimpan informasi utama drama dan film. |
| `watch_progress` | Menyimpan progres episode atau posisi waktu tontonan. |
| `watch_history` | Menyimpan catatan aktivitas konten. |

## 7. Dokumentasi Tampilan

### 7.1 Indikator proses penyimpanan

Saat pengguna menambahkan konten, aplikasi menampilkan status penyimpanan dan menonaktifkan tombol aksi untuk mencegah pemanggilan operasi berulang selama proses berlangsung.

![Indikator proses penyimpanan](screenshots/image1.png)

### 7.2 Data koleksi setelah penambahan

Setelah proses penyimpanan berhasil, tabel koleksi dimuat ulang dan menampilkan data terbaru beserta ID, kategori, progres, status, serta rating.

![Tampilan koleksi setelah data ditambahkan](screenshots/image2.png)

### 7.3 Database pada phpMyAdmin

Data aplikasi tersimpan pada database MySQL `reellog_db`. Gambar berikut menunjukkan tabel `contents` beserta data yang tersimpan di phpMyAdmin.

![Database REELLOG pada phpMyAdmin](screenshots/image3.png)

## 8. Konfigurasi dan Cara Menjalankan

1. Jalankan MySQL melalui Laragon.
2. Buat atau pilih database `reellog_db`.
3. Jika struktur tabel belum tersedia, impor skrip `database/reellog_db.sql` melalui phpMyAdmin atau HeidiSQL.
4. Periksa konfigurasi host, port, username, dan password pada `src/DatabaseConnection.java`.
5. Letakkan MySQL Connector/J `.jar` di folder `lib`.
6. Tambahkan Connector/J melalui **JAVA PROJECTS → Referenced Libraries** pada Visual Studio Code.
7. Buka `src/App.java`, lalu pilih **Run Java**.

Jangan mengimpor ulang skrip database tanpa memeriksa struktur tabel yang sudah ada. Pastikan konfigurasi koneksi sesuai dengan MySQL lokal.

## 9. Pengujian dan Batasan

Pengujian dilakukan terhadap pemuatan data, penambahan, pengubahan, penghapusan konten, pembaruan progres, serta tampilan indikator proses. Hasil penyimpanan diperiksa melalui aplikasi dan phpMyAdmin.

Implementasi saat ini berfokus pada CRUD konten, penyimpanan progres, pencatatan aktivitas dasar, dan penerapan thread. Data aktivitas disimpan pada `watch_history`, tetapi belum disediakan halaman riwayat tersendiri pada GUI. Aplikasi juga belum memiliki pemutar media atau sinkronisasi otomatis dengan layanan streaming.

## 10. Berkas Pengumpulan

Repositori GitHub memuat source code pada `src/`, skrip database pada `database/`, library Connector/J sesuai ketentuan pengumpulan, folder dokumentasi `screenshots/`, serta README ini.

Jangan mengunggah folder data mentah MySQL/Laragon, kredensial database, atau dump database yang memuat informasi pribadi. File `reellog_db.sql` merupakan skrip struktur database untuk menyiapkan tabel, bukan salinan database aktif.

---

**REELLOG | K-Drama & Movie Tracker**  
Java Coding Practice: Thread and Database | 2026
