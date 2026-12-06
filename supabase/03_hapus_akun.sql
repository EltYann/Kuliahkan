create or replace function public.hapus_akun(target uuid)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    peran_target text;
begin
    if not public.is_super_admin() then
        raise exception 'Hanya Super Admin yang boleh menghapus akun';
    end if;
    if target = (select auth.uid()) then
        raise exception 'Tidak bisa menghapus akun sendiri';
    end if;
    select role into peran_target from public.admin_roles where user_id = target;
    if peran_target = 'super_admin' then
        raise exception 'Akun Super Admin tidak bisa dihapus dari aplikasi';
    end if;
    delete from auth.users where id = target;
    if not found then
        raise exception 'Akun tidak ditemukan';
    end if;
end;
$$;

revoke all on function public.hapus_akun(uuid) from public, anon;
grant execute on function public.hapus_akun(uuid) to authenticated;
