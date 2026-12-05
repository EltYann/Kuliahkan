create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    email text,
    full_name text,
    created_at timestamptz not null default now()
);

create table if not exists public.admin_roles (
    user_id uuid primary key references auth.users(id) on delete cascade,
    role text not null check (role in ('admin', 'super_admin')),
    class_id text not null default 'kelas-utama',
    created_at timestamptz not null default now()
);

create table if not exists public.schedules (
    id uuid primary key default gen_random_uuid(),
    class_id text not null default 'kelas-utama',
    course text not null,
    lecturer text not null default '',
    day_of_week int not null check (day_of_week between 1 and 7),
    start_time time not null,
    end_time time not null,
    room text not null default '',
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.assignments (
    id uuid primary key default gen_random_uuid(),
    class_id text not null default 'kelas-utama',
    title text not null,
    course text not null,
    description text not null default '',
    given_at date not null default current_date,
    deadline timestamptz not null,
    file_url text not null default '',
    submit_url text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.materials (
    id uuid primary key default gen_random_uuid(),
    class_id text not null default 'kelas-utama',
    course text not null,
    meeting_no int not null default 1,
    title text not null,
    description text not null default '',
    pdf_url text not null default '',
    doc_url text not null default '',
    video_url text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.exams (
    id uuid primary key default gen_random_uuid(),
    class_id text not null default 'kelas-utama',
    course text not null,
    kind text not null check (kind in ('UTS', 'UAS')),
    exam_date date not null,
    start_time time not null,
    end_time time not null,
    room text not null default '',
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.groups (
    id uuid primary key default gen_random_uuid(),
    class_id text not null default 'kelas-utama',
    name text not null,
    course text not null default '',
    leader text not null default '',
    description text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.group_members (
    id uuid primary key default gen_random_uuid(),
    group_id uuid not null references public.groups(id) on delete cascade,
    member_name text not null,
    created_at timestamptz not null default now()
);

create table if not exists public.announcements (
    id uuid primary key default gen_random_uuid(),
    class_id text not null default 'kelas-utama',
    title text not null,
    body text not null default '',
    published boolean not null default false,
    created_by uuid references auth.users(id) on delete set null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.app_settings (
    class_id text not null default 'kelas-utama',
    key text not null,
    value jsonb not null default '{}'::jsonb,
    updated_at timestamptz not null default now(),
    primary key (class_id, key)
);

create table if not exists public.audit_logs (
    id bigint generated always as identity primary key,
    user_id uuid,
    action text not null,
    table_name text not null,
    record_id text,
    detail jsonb,
    created_at timestamptz not null default now()
);

create index if not exists idx_schedules_class on public.schedules(class_id);
create index if not exists idx_assignments_class on public.assignments(class_id, deadline);
create index if not exists idx_materials_class on public.materials(class_id, course, meeting_no);
create index if not exists idx_exams_class on public.exams(class_id, exam_date);
create index if not exists idx_groups_class on public.groups(class_id);
create index if not exists idx_group_members_group on public.group_members(group_id);
create index if not exists idx_announcements_class on public.announcements(class_id, created_at desc);
create index if not exists idx_audit_created on public.audit_logs(created_at desc);

create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1 from public.admin_roles
        where user_id = (select auth.uid())
          and role in ('admin', 'super_admin')
    );
$$;

create or replace function public.is_super_admin()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1 from public.admin_roles
        where user_id = (select auth.uid())
          and role = 'super_admin'
    );
$$;

create or replace function public.touch_updated_at()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

create or replace function public.write_audit()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    rec_id text;
    rec_detail jsonb;
begin
    if tg_op = 'DELETE' then
        rec_id := to_jsonb(old) ->> 'id';
        rec_detail := to_jsonb(old);
    else
        rec_id := to_jsonb(new) ->> 'id';
        rec_detail := to_jsonb(new);
    end if;
    insert into public.audit_logs (user_id, action, table_name, record_id, detail)
    values ((select auth.uid()), tg_op, tg_table_name, rec_id, rec_detail);
    if tg_op = 'DELETE' then
        return old;
    end if;
    return new;
end;
$$;

do $$
declare
    nama text;
begin
    foreach nama in array array['schedules', 'assignments', 'materials', 'exams', 'groups', 'announcements']
    loop
        execute format('drop trigger if exists trg_touch on public.%I', nama);
        execute format('create trigger trg_touch before update on public.%I for each row execute function public.touch_updated_at()', nama);
    end loop;
    foreach nama in array array['schedules', 'assignments', 'materials', 'exams', 'groups', 'group_members', 'announcements', 'app_settings', 'admin_roles']
    loop
        execute format('drop trigger if exists trg_audit on public.%I', nama);
        execute format('create trigger trg_audit after insert or update or delete on public.%I for each row execute function public.write_audit()', nama);
    end loop;
end;
$$;

alter table public.profiles enable row level security;
alter table public.admin_roles enable row level security;
alter table public.schedules enable row level security;
alter table public.assignments enable row level security;
alter table public.materials enable row level security;
alter table public.exams enable row level security;
alter table public.groups enable row level security;
alter table public.group_members enable row level security;
alter table public.announcements enable row level security;
alter table public.app_settings enable row level security;
alter table public.audit_logs enable row level security;

drop policy if exists profiles_select on public.profiles;
create policy profiles_select on public.profiles for select to authenticated
    using (id = (select auth.uid()) or public.is_super_admin());
drop policy if exists profiles_insert on public.profiles;
create policy profiles_insert on public.profiles for insert to authenticated
    with check (id = (select auth.uid()));
drop policy if exists profiles_update on public.profiles;
create policy profiles_update on public.profiles for update to authenticated
    using (id = (select auth.uid()) or public.is_super_admin())
    with check (id = (select auth.uid()) or public.is_super_admin());

drop policy if exists admin_roles_select on public.admin_roles;
create policy admin_roles_select on public.admin_roles for select to authenticated
    using (user_id = (select auth.uid()) or public.is_super_admin());
drop policy if exists admin_roles_insert on public.admin_roles;
create policy admin_roles_insert on public.admin_roles for insert to authenticated
    with check (public.is_super_admin());
drop policy if exists admin_roles_update on public.admin_roles;
create policy admin_roles_update on public.admin_roles for update to authenticated
    using (public.is_super_admin()) with check (public.is_super_admin());
drop policy if exists admin_roles_delete on public.admin_roles;
create policy admin_roles_delete on public.admin_roles for delete to authenticated
    using (public.is_super_admin());

do $$
declare
    nama text;
begin
    foreach nama in array array['schedules', 'assignments', 'materials', 'exams', 'groups', 'group_members', 'app_settings']
    loop
        execute format('drop policy if exists %I on public.%I', nama || '_select', nama);
        execute format('create policy %I on public.%I for select to anon, authenticated using (true)', nama || '_select', nama);
        execute format('drop policy if exists %I on public.%I', nama || '_insert', nama);
        execute format('create policy %I on public.%I for insert to authenticated with check (public.is_admin())', nama || '_insert', nama);
        execute format('drop policy if exists %I on public.%I', nama || '_update', nama);
        execute format('create policy %I on public.%I for update to authenticated using (public.is_admin()) with check (public.is_admin())', nama || '_update', nama);
        execute format('drop policy if exists %I on public.%I', nama || '_delete', nama);
        execute format('create policy %I on public.%I for delete to authenticated using (public.is_admin())', nama || '_delete', nama);
    end loop;
end;
$$;

drop policy if exists announcements_select on public.announcements;
create policy announcements_select on public.announcements for select to anon, authenticated
    using (published = true or public.is_admin());
drop policy if exists announcements_insert on public.announcements;
create policy announcements_insert on public.announcements for insert to authenticated
    with check (public.is_admin());
drop policy if exists announcements_update on public.announcements;
create policy announcements_update on public.announcements for update to authenticated
    using (public.is_admin()) with check (public.is_admin());
drop policy if exists announcements_delete on public.announcements;
create policy announcements_delete on public.announcements for delete to authenticated
    using (public.is_admin());

drop policy if exists audit_select on public.audit_logs;
create policy audit_select on public.audit_logs for select to authenticated
    using (public.is_super_admin());

grant usage on schema public to anon, authenticated;
grant execute on function public.is_admin(), public.is_super_admin() to anon, authenticated;
grant select on public.schedules, public.assignments, public.materials, public.exams,
    public.groups, public.group_members, public.announcements, public.app_settings to anon;
grant select, insert, update, delete on public.schedules, public.assignments, public.materials,
    public.exams, public.groups, public.group_members, public.announcements,
    public.app_settings, public.admin_roles to authenticated;
grant select, insert, update on public.profiles to authenticated;
grant select on public.audit_logs to authenticated;

revoke all on public.audit_logs from anon;
revoke all on public.admin_roles from anon;
revoke all on public.profiles from anon;
revoke insert, update, delete on public.schedules, public.assignments, public.materials,
    public.exams, public.groups, public.group_members, public.announcements,
    public.app_settings from anon;
