create table if not exists public.app_versi (
    id int primary key default 1 check (id = 1),
    versi_minimal int not null default 1,
    versi_terbaru int not null default 1,
    nama_versi text not null default '1.0',
    tautan text not null default '',
    catatan text not null default ''
);

insert into public.app_versi (id, versi_minimal, versi_terbaru, nama_versi, tautan, catatan)
values (
    1, 1, 2, '1.1',
    'https://github.com/EltYann/Kuliahkan/releases/latest',
    'Tarik layar untuk refresh, kalkulator nilai sesuai rumus kampus, desain baru.'
)
on conflict (id) do nothing;

alter table public.app_versi enable row level security;
revoke all on public.app_versi from anon, authenticated;

create or replace function public.cek_versi()
returns json
language sql
stable
security definer
set search_path = ''
as $$
    select row_to_json(v) from public.app_versi v where v.id = 1;
$$;

revoke all on function public.cek_versi() from public;
grant execute on function public.cek_versi() to anon, authenticated;
