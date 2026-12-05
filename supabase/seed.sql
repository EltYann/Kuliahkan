insert into public.schedules (course, lecturer, day_of_week, start_time, end_time, room, notes) values
    ('Struktur Data', 'Dosen A', 1, '08:00', '09:40', 'R.301', ''),
    ('Basis Data', 'Dosen B', 2, '10:00', '11:40', 'R.302', ''),
    ('Pemrograman Web', 'Dosen C', 3, '13:00', '15:30', 'Lab 1', 'Bawa laptop');

insert into public.announcements (title, body, published) values
    ('Selamat datang di Kuliahku', 'Pengumuman ini dibaca dari server Supabase.', true),
    ('Draf pengumuman', 'Pengumuman ini belum terbit dan tidak boleh terlihat oleh publik.', false);

insert into public.app_settings (key, value) values
    ('info_kelas', '{"nama": "Kelas Utama"}'::jsonb);
