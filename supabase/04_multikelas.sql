create table if not exists public.classes (
    id text primary key,
    name text not null,
    join_code text not null unique,
    created_at timestamptz not null default now()
);

insert into public.classes (id, name, join_code)
values ('03tplp015', '03TPLP015', upper(substr(md5(random()::text || clock_timestamp()::text), 1, 8)))
on conflict (id) do nothing;

alter table public.profiles add column if not exists class_id text references public.classes(id);
alter table public.profiles add column if not exists nim text;
create index if not exists idx_profiles_class on public.profiles(class_id);

update public.profiles set class_id = '03tplp015' where class_id is null;

create or replace function public.my_class_id()
returns text
language sql
stable
security definer
set search_path = ''
as $$
    select class_id from public.profiles where id = (select auth.uid());
$$;

revoke all on function public.my_class_id() from public, anon;
grant execute on function public.my_class_id() to authenticated;

update public.schedules set class_id = '03tplp015' where class_id = 'kelas-utama';
update public.assignments set class_id = '03tplp015' where class_id = 'kelas-utama';
update public.materials set class_id = '03tplp015' where class_id = 'kelas-utama';
update public.exams set class_id = '03tplp015' where class_id = 'kelas-utama';
update public.groups set class_id = '03tplp015' where class_id = 'kelas-utama';
update public.announcements set class_id = '03tplp015' where class_id = 'kelas-utama';
update public.app_settings set class_id = '03tplp015' where class_id = 'kelas-utama';
update public.admin_roles set class_id = '03tplp015' where class_id = 'kelas-utama';

alter table public.schedules alter column class_id set default public.my_class_id();
alter table public.assignments alter column class_id set default public.my_class_id();
alter table public.materials alter column class_id set default public.my_class_id();
alter table public.exams alter column class_id set default public.my_class_id();
alter table public.groups alter column class_id set default public.my_class_id();
alter table public.announcements alter column class_id set default public.my_class_id();
alter table public.app_settings alter column class_id set default public.my_class_id();
alter table public.admin_roles alter column class_id drop default;
alter table public.admin_roles alter column class_id drop not null;

create or replace function public.set_admin_class()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    new.class_id := (select class_id from public.profiles where id = new.user_id);
    return new;
end;
$$;

drop trigger if exists trg_admin_class on public.admin_roles;
create trigger trg_admin_class
    before insert on public.admin_roles
    for each row execute function public.set_admin_class();

create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    kode text;
    kelas text;
begin
    kode := upper(trim(coalesce(new.raw_user_meta_data ->> 'kode_kelas', '')));
    if kode <> '' then
        select id into kelas from public.classes where join_code = kode;
    end if;
    insert into public.profiles (id, email, full_name, nim, class_id)
    values (
        new.id,
        new.email,
        nullif(trim(coalesce(new.raw_user_meta_data ->> 'nama', '')), ''),
        nullif(trim(coalesce(new.raw_user_meta_data ->> 'nim', '')), ''),
        kelas
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

create or replace function public.cek_kode_kelas(kode text)
returns text
language sql
stable
security definer
set search_path = ''
as $$
    select name from public.classes where join_code = upper(trim(kode));
$$;

revoke all on function public.cek_kode_kelas(text) from public;
grant execute on function public.cek_kode_kelas(text) to anon, authenticated;

alter table public.classes enable row level security;

drop policy if exists classes_select on public.classes;
create policy classes_select on public.classes for select to authenticated
    using (id = public.my_class_id() or public.is_super_admin());

drop policy if exists profiles_insert on public.profiles;

do $$
declare
    nama text;
begin
    foreach nama in array array['schedules', 'assignments', 'materials', 'exams', 'groups', 'app_settings']
    loop
        execute format('drop policy if exists %I on public.%I', nama || '_select', nama);
        execute format('create policy %I on public.%I for select to authenticated using (class_id = public.my_class_id())', nama || '_select', nama);
        execute format('drop policy if exists %I on public.%I', nama || '_insert', nama);
        execute format('create policy %I on public.%I for insert to authenticated with check (public.is_admin() and class_id = public.my_class_id())', nama || '_insert', nama);
        execute format('drop policy if exists %I on public.%I', nama || '_update', nama);
        execute format('create policy %I on public.%I for update to authenticated using (public.is_admin() and class_id = public.my_class_id()) with check (public.is_admin() and class_id = public.my_class_id())', nama || '_update', nama);
        execute format('drop policy if exists %I on public.%I', nama || '_delete', nama);
        execute format('create policy %I on public.%I for delete to authenticated using (public.is_admin() and class_id = public.my_class_id())', nama || '_delete', nama);
    end loop;
end;
$$;

drop policy if exists group_members_select on public.group_members;
create policy group_members_select on public.group_members for select to authenticated
    using (exists (select 1 from public.groups g where g.id = group_members.group_id));
drop policy if exists group_members_insert on public.group_members;
create policy group_members_insert on public.group_members for insert to authenticated
    with check (public.is_admin() and exists (select 1 from public.groups g where g.id = group_members.group_id));
drop policy if exists group_members_update on public.group_members;
create policy group_members_update on public.group_members for update to authenticated
    using (public.is_admin() and exists (select 1 from public.groups g where g.id = group_members.group_id))
    with check (public.is_admin() and exists (select 1 from public.groups g where g.id = group_members.group_id));
drop policy if exists group_members_delete on public.group_members;
create policy group_members_delete on public.group_members for delete to authenticated
    using (public.is_admin() and exists (select 1 from public.groups g where g.id = group_members.group_id));

drop policy if exists announcements_select on public.announcements;
create policy announcements_select on public.announcements for select to authenticated
    using (class_id = public.my_class_id() and (published = true or public.is_admin()));
drop policy if exists announcements_insert on public.announcements;
create policy announcements_insert on public.announcements for insert to authenticated
    with check (public.is_admin() and class_id = public.my_class_id());
drop policy if exists announcements_update on public.announcements;
create policy announcements_update on public.announcements for update to authenticated
    using (public.is_admin() and class_id = public.my_class_id())
    with check (public.is_admin() and class_id = public.my_class_id());
drop policy if exists announcements_delete on public.announcements;
create policy announcements_delete on public.announcements for delete to authenticated
    using (public.is_admin() and class_id = public.my_class_id());

revoke all on public.schedules, public.assignments, public.materials, public.exams,
    public.groups, public.group_members, public.announcements, public.app_settings,
    public.classes from anon;
revoke all on public.classes from authenticated;
grant select (id, name) on public.classes to authenticated;
revoke insert, update on public.profiles from authenticated;
grant update (full_name) on public.profiles to authenticated;
