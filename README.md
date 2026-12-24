# Kuliahku

Aplikasi Android info kuliah untuk banyak kelas. Semua pengguna wajib login. Setiap akun tergabung di satu kelas dan hanya bisa melihat data kelasnya. Anggota hanya membaca, admin kelas mengelola data kelasnya, Super Admin mengelola akun. Dibuat sepenuhnya dari HP dengan CodeAssist, Kotlin, dan Supabase Free (biaya Rp0).

## Fitur

- Beranda: jadwal hari ini, tugas terdekat, UTS/UAS terdekat, pengumuman terbaru, status data (online atau offline)
- Jadwal kuliah dengan filter hari
- Tugas dengan deadline dan status pribadi (belum, sedang, selesai) yang tersimpan di HP
- Materi per mata kuliah dan pertemuan (link PDF, dokumen, video)
- UTS dan UAS dengan hitung mundur
- Kelompok dan anggota
- Kalkulator nilai dengan bobot yang bisa diubah
- Pengumuman (admin bisa menyimpan draf)
- Panel admin: tambah, ubah, hapus dengan konfirmasi hapus
- Login pakai NIM (atau email) dan kata sandi; anggota baru bisa daftar sendiri dengan kode kelas
- Ubah kata sandi dan keluar dari menu Lainnya
- Super Admin: melihat semua akun, menjadikan atau mencabut admin, menghapus akun, melihat riwayat perubahan
- Data disimpan di HP sebagai cadangan offline, diperbarui otomatis tiap 90 detik saat aplikasi terbuka
- Notifikasi pengingat tugas (H-1 pukul 08.00 dan 3 jam sebelum deadline) dan ujian (H-1 pukul 08.00)

## Struktur

- `app/src/main/kotlin/com/Kuliahku/data`: model, klien REST Supabase, sesi login, repositori data, pengingat
- `app/src/main/kotlin/com/Kuliahku/ui`: layar dan adapter
- `supabase/schema.sql`: 11 tabel, trigger audit, dan kebijakan Row Level Security
- `supabase/seed.sql`: data contoh
- `supabase/02_profil_otomatis.sql`: mengisi tabel profil otomatis saat ada akun baru
- `supabase/03_hapus_akun.sql`: fungsi untuk Super Admin menghapus akun dari aplikasi
- `supabase/04_multikelas.sql`: tabel kelas, kebijakan data per kelas, data wajib login, daftar dengan kode kelas

## Setup Supabase

1. Buat project di supabase.com (Free).
2. Jalankan isi `schema.sql`, `seed.sql`, `02_profil_otomatis.sql`, `03_hapus_akun.sql`, lalu `04_multikelas.sql` di SQL Editor (tempel isinya, bukan nama file). Kode kelas pertama dibuat acak oleh `04_multikelas.sql`; lihat di tabel `classes`.
3. Buat akun Super Admin di Authentication > Users (centang Auto Confirm), lalu jalankan di SQL Editor:
   `insert into public.admin_roles (user_id, role) values ('UID_AKUN', 'super_admin');`
4. Isi `SupabaseConfig.kt` dengan Project URL dan anon/publishable key.
5. Di Authentication > Sign In / Providers > Email, matikan Confirm email agar pendaftaran dengan NIM langsung aktif (email NIM di aplikasi hanya nama akun, bukan alamat sungguhan).

## Menambah kelas baru

Jalankan di SQL Editor (ganti id, nama, dan kode; kode dipakai anggota untuk mendaftar di aplikasi):

`insert into public.classes (id, name, join_code) values ('kelas-b', 'Nama Kelas B', upper(substr(md5(random()::text), 1, 8)));`

Lihat kodenya dengan `select id, name, join_code from public.classes;`. Bagikan kode itu ke kelas yang bersangkutan. Setelah admin kelas itu mendaftar, Super Admin menjadikannya admin lewat menu Kelola Admin.

Daftar nama dan sandi awal anggota tidak disimpan di repo ini. Buat akun anggota lewat pendaftaran di aplikasi atau skrip yang dijalankan sendiri di SQL Editor.

Jangan pernah memasukkan service_role atau secret key ke aplikasi atau repo ini.

## Keamanan

- Akses data dijaga Row Level Security di server, bukan hanya disembunyikan di layar.
- Tanpa login tidak ada data yang terbaca. Setelah login, data dibatasi ke kelas akun itu oleh kebijakan RLS.
- Draf pengumuman hanya terlihat admin kelasnya. Log audit hanya terlihat Super Admin.
- Akun baru yang mendaftar hanya jadi anggota (baca saja) sampai dijadikan admin.
- Anggota tidak bisa pindah kelas sendiri; kelas ditentukan saat akun dibuat dari kode kelas.
- Sandi awal yang dibagikan sama untuk semua anggota sebaiknya diganti lewat menu Ubah sandi, terutama sebelum akun dijadikan admin.
- Kunci anon/publishable memang dirancang bisa berada di aplikasi.

## Build release di CodeAssist

1. Settings > Keystore Manager > Create, buat keystore. Simpan alias dan password.
2. Buka module `app` > tab Signing, tugaskan keystore ke build type `release`.
3. Run Release. APK bisa dibagikan lewat App info > Share app.
4. Semua versi berikutnya harus memakai keystore yang sama. Jika keystore hilang, pengguna harus uninstall lalu pasang ulang.

## Merilis versi baru dan wajib update

Aplikasi mengecek tabel `app_versi` (lewat fungsi `cek_versi`, dibuat oleh `supabase/05_versi.sql`) saat dibuka dan tiap 30 menit saat dipakai.

- Jika `versi_minimal` lebih besar dari versionCode aplikasi, pemakai melihat layar "Perlu pembaruan" dan tidak bisa login.
- Jika hanya `versi_terbaru` yang lebih besar, muncul dialog "Versi baru tersedia" satu kali per versi.
- Jika server tidak terjangkau, pemakai tetap bisa masuk. Kecuali aplikasi sebelumnya sudah pernah menerima status wajib update, status itu tersimpan dan tetap berlaku.

Langkah tiap rilis:

1. Naikkan `versionCode` (angka bulat, harus lebih besar dari sebelumnya) dan `versionName` di `app/module.toml`.
2. Run Release, ambil APK-nya.
3. Di GitHub: Releases > Draft a new release, beri tag misalnya `v1.2`, lampirkan APK **dengan nama berkas persis `Kuliahku.apk`**, lalu Publish. Tautan `https://github.com/EltYann/Kuliahkan/releases/latest` selalu mengarah ke rilis terbaru, dan `https://github.com/EltYann/Kuliahkan/releases/latest/download/Kuliahku.apk` selalu mengunduh APK terbaru. Alamat kedua itu disimpan di kolom `tautan_apk` dan dipakai tombol Unduh dan pasang di aplikasi (supabase/06_tautan_apk.sql).
4. Di Supabase SQL Editor, umumkan versinya:

```sql
update public.app_versi
set versi_terbaru = 3, nama_versi = '1.2', catatan = 'Isi perubahan singkat.'
where id = 1;
```

5. Untuk memaksa semua pemakai update, naikkan juga batas minimalnya:

```sql
update public.app_versi set versi_minimal = 3 where id = 1;
```

Tautan unduhan bisa diganti kapan saja lewat kolom `tautan`. Hanya tautan http atau https yang dibuka aplikasi.

## Sinkronisasi latar belakang

Sekitar tiap 30 menit, alarm sistem membangunkan aplikasi untuk mengambil data terbaru, memasang ulang alarm pengingat deadline dan ujian, dan menampilkan notifikasi jika ada pengumuman terbit yang baru, walau aplikasi tidak dibuka. Pengumuman baru lebih dari 3 hari tidak dinotifikasikan. Tugas bisa punya waktu pengingat manual (kolom `remind_at`, supabase/07_pengingat_tugas.sql) yang menggantikan pengingat 3 jam sebelum deadline. Ini polling, bukan push sungguhan, jadi ada jeda dan bisa tertunda oleh penghemat baterai. Rantai alarm dimulai ulang saat aplikasi dibuka, setelah login, dan setelah HP restart. Tidak ada dependensi tambahan.

## Catatan

- Project Supabase Free dijeda otomatis jika tidak ada aktivitas selama 1 minggu. Buka aplikasi atau dashboard sesekali agar tetap aktif.
- Pembaruan data memakai polling, bukan koneksi realtime.
- Kode belum diuji otomatis. Pengujian dilakukan manual di perangkat.
