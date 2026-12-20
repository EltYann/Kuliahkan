alter table public.app_versi add column if not exists tautan_apk text not null default '';

update public.app_versi set tautan_apk = 'https://github.com/EltYann/Kuliahkan/releases/latest/download/Kuliahku.apk' where id = 1;
