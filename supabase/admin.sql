-- অ্যাডমিন প্যানেল (admin.html) এর জন্য। Supabase → SQL Editor এ একবার চালান।
-- আগে Authentication → Users থেকে নিজের ইমেইল-পাসওয়ার্ড দিয়ে একটা ইউজার বানান।

-- ১) কে অ্যাডমিন
create table if not exists public.admins (user_id uuid primary key references auth.users(id) on delete cascade);
alter table public.admins enable row level security;
create or replace function public.is_admin() returns boolean
  language sql stable security definer set search_path = public as $$
  select exists (select 1 from public.admins where user_id = auth.uid())
$$;
grant execute on function public.is_admin() to anon, authenticated;
drop policy if exists "admin sees self" on public.admins;
create policy "admin sees self" on public.admins for select to authenticated using (user_id = auth.uid());
grant select on public.admins to authenticated;

-- ২) লেখা: অ্যাডমিন সব দেখবে, যোগ/বদল/মুছতে পারবে
drop policy if exists "admin all writings" on public.writings;
create policy "admin all writings" on public.writings for all to authenticated using (public.is_admin()) with check (public.is_admin());
drop policy if exists "anyone can read published writings" on public.writings;
create policy "anyone can read published writings" on public.writings for select to anon, authenticated using (published);
grant select, insert, update, delete on public.writings to authenticated;
alter table public.writings add column if not exists title_en text;
alter table public.writings add column if not exists body_en text;

-- ৩) বার্তা: অ্যাডমিন পড়বে ও মুছবে
drop policy if exists "admin reads messages" on public.messages;
create policy "admin reads messages" on public.messages for select to authenticated using (public.is_admin());
drop policy if exists "admin deletes messages" on public.messages;
create policy "admin deletes messages" on public.messages for delete to authenticated using (public.is_admin());
drop policy if exists "anyone can send a message" on public.messages;
create policy "anyone can send a message" on public.messages for insert to anon, authenticated with check (true);
grant select, delete, insert on public.messages to authenticated;

-- ৪) সাইটের তথ্য (পরিচিতি, চাকরি, শিক্ষা, ভ্রমণ, ছবি): সবাই পড়বে, অ্যাডমিন বদলাবে
create table if not exists public.site_settings (
  key text primary key,
  value jsonb not null,
  updated_at timestamptz not null default now()
);
alter table public.site_settings enable row level security;
drop policy if exists "anyone reads settings" on public.site_settings;
create policy "anyone reads settings" on public.site_settings for select to anon, authenticated using (true);
drop policy if exists "admin writes settings" on public.site_settings;
create policy "admin writes settings" on public.site_settings for all to authenticated using (public.is_admin()) with check (public.is_admin());
grant select on public.site_settings to anon;
grant select, insert, update, delete on public.site_settings to authenticated;

-- ৫) ছবি রাখার জায়গা (Storage bucket "photos", সবাই দেখতে পারবে, শুধু অ্যাডমিন আপলোড করবে)
insert into storage.buckets (id, name, public) values ('photos', 'photos', true) on conflict (id) do update set public = true;
drop policy if exists "admin uploads photos" on storage.objects;
create policy "admin uploads photos" on storage.objects for insert to authenticated with check (bucket_id = 'photos' and public.is_admin());
drop policy if exists "admin updates photos" on storage.objects;
create policy "admin updates photos" on storage.objects for update to authenticated using (bucket_id = 'photos' and public.is_admin());
drop policy if exists "admin deletes photos" on storage.objects;
create policy "admin deletes photos" on storage.objects for delete to authenticated using (bucket_id = 'photos' and public.is_admin());

-- ৬) নিজেকে অ্যাডমিন বানান: নিচের ইমেইলের জায়গায় আপনার লগইনের ইমেইল দিন
-- insert into public.admins (user_id) select id from auth.users where email = 'YOUR_EMAIL' on conflict do nothing;

-- ৭) নতুন ধরন "ভাবনা" (thought)
alter table public.writings drop constraint if exists writings_type_check;
alter table public.writings add constraint writings_type_check check (type in ('thought', 'poem', 'story', 'quote'));
