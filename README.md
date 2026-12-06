# Kuliahku

Aplikasi Android info kuliah untuk satu kelas. Mahasiswa membuka aplikasi tanpa login dan hanya membaca. Admin kelas login untuk mengelola data. Dibuat sepenuhnya dari HP dengan CodeAssist, Kotlin, dan Supabase Free (biaya Rp0).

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
- Super Admin: menyetujui atau mencabut hak admin, melihat riwayat perubahan
- Data disimpan di HP sebagai cadangan offline, diperbarui otomatis tiap 90 detik saat aplikasi terbuka
- Notifikasi pengingat tugas (H-1 pukul 08.00 dan 3 jam sebelum deadline) dan ujian (H-1 pukul 08.00)

## Struktur

- `app/src/main/kotlin/com/Kuliahku/data`: model, klien REST Supabase, sesi login, repositori data, pengingat
- `app/src/main/kotlin/com/Kuliahku/ui`: layar dan adapter
- `supabase/schema.sql`: 11 tabel, trigger audit, dan kebijakan Row Level Security
- `supabase/seed.sql`: data contoh
- `supabase/02_profil_otomatis.sql`: mengisi tabel profil otomatis saat ada akun baru
- `supabase/03_hapus_akun.sql`: fungsi untuk Super Admin menghapus akun dari aplikasi

## Setup Supabase

1. Buat project di supabase.com (Free).
2. Jalankan isi `schema.sql`, `seed.sql`, `02_profil_otomatis.sql`, lalu `03_hapus_akun.sql` di SQL Editor (tempel isinya, bukan nama file).
3. Buat akun Super Admin di Authentication > Users (centang Auto Confirm), lalu jalankan di SQL Editor:
   `insert into public.admin_roles (user_id, role) values ('UID_AKUN', 'super_admin');`
4. Isi `SupabaseConfig.kt` dengan Project URL dan anon/publishable key.

Jangan pernah memasukkan service_role atau secret key ke aplikasi atau repo ini.

## Keamanan

- Akses data dijaga Row Level Security di server, bukan hanya disembunyikan di layar.
- Publik hanya bisa membaca. Draf pengumuman, log audit, dan peran admin tidak terbaca publik.
- Akun baru yang mendaftar tidak punya hak apa pun sampai Super Admin menyetujui.
- Kunci anon/publishable memang dirancang bisa berada di aplikasi.

## Build release di CodeAssist

1. Settings > Keystore Manager > Create, buat keystore. Simpan alias dan password.
2. Buka module `app` > tab Signing, tugaskan keystore ke build type `release`.
3. Run Release. APK bisa dibagikan lewat App info > Share app.
4. Semua versi berikutnya harus memakai keystore yang sama. Jika keystore hilang, pengguna harus uninstall lalu pasang ulang.

## Catatan

- Project Supabase Free dijeda otomatis jika tidak ada aktivitas selama 1 minggu. Buka aplikasi atau dashboard sesekali agar tetap aktif.
- Pembaruan data memakai polling, bukan koneksi realtime.
- Kode belum diuji otomatis. Pengujian dilakukan manual di perangkat.
