-- অ্যাপে নেট ছাড়া ভোটার খোঁজার জন্য। Supabase → SQL Editor-এ একবার চালান (schema.sql-এর পরে)।
-- অ্যাপ একটা গোপন কোড পাঠালে এক ওয়ার্ডের তালিকা এনক্রিপ্ট করে দেয়। কোড না মিললে কিছুই দেয় না।
-- 'OFFLINE_SECRET' এর জায়গায় android/keystore.properties-এর offlineSecret বসাতে হবে। আসল কোড রিপোতে রাখবেন না।
-- বন্ধ করতে: drop function public.voter_pack(smallint, text);

create extension if not exists pgcrypto with schema extensions;

create table if not exists public.app_secrets (name text primary key, value text not null);
alter table public.app_secrets enable row level security;  -- কোনো policy নেই, তাই কেউ পড়তে পারবে না
revoke all on public.app_secrets from anon, authenticated;
insert into public.app_secrets values ('offline', 'OFFLINE_SECRET') on conflict (name) do update set value = excluded.value;

-- গোপন কোডের প্রথম ৩২ অক্ষর পরিচয়, বাকি ৬৪ অক্ষর AES-256 চাবি
create or replace function public.voter_pack(p_ward smallint, p_code text) returns text
  language plpgsql volatile security definer set search_path = public, extensions as $$
declare
  s text; body text; iv bytea := gen_random_bytes(16);
  -- ছোট করার জন্য বাংলার প্রতিটি অক্ষর ৩ বাইটের বদলে ১ বাইটে যায় (অ্যাপের Offline.kt উল্টোটা করে)
  bangla text := (select string_agg(chr(x), '' order by x) from generate_series(2432, 2559) x);
  bytes text := (select string_agg(chr(x), '' order by x) from generate_series(128, 255) x);
begin
  select value into s from app_secrets where name = 'offline';
  if s is null or p_code is distinct from left(s, 32) then
    raise exception 'not allowed' using errcode = '42501';
  end if;
  select 'V1' || chr(9) || p_ward || chr(9) || count(*) || chr(10) || coalesce(string_agg(
      concat_ws(chr(9), translate(coalesce(v.name, ''), chr(9) || chr(10) || chr(13), '   '), translate(coalesce(v.father, ''), chr(9) || chr(10) || chr(13), '   '), translate(coalesce(v.mother, ''), chr(9) || chr(10) || chr(13), '   '), coalesce(v.dob::text, ''), translate(coalesce(v.voter_no, ''), chr(9) || chr(10) || chr(13), '   '), translate(coalesce(v.slip_no, ''), chr(9) || chr(10) || chr(13), '   '), translate(coalesce(v.center, ''), chr(9) || chr(10) || chr(13), '   ')), chr(10) order by v.name), '')
    into body from (select * from voters where ward = p_ward) v;
  body := translate(body, '।·' || chr(8204) || chr(8205), chr(1) || chr(2) || chr(3) || chr(4));
  body := translate(regexp_replace(body, '[' || chr(128) || '-' || chr(255) || ']', '?', 'g'), bangla, bytes);
  body := regexp_replace(body, '[^' || chr(1) || '-' || chr(255) || ']', '?', 'g');
  return translate(encode(iv || encrypt_iv(convert_to(body, 'LATIN1'), decode(substr(s, 33), 'hex'), iv, 'aes-cbc/pad:pkcs'), 'base64'), chr(10), '');
end $$;
revoke all on function public.voter_pack(smallint, text) from public;
grant execute on function public.voter_pack(smallint, text) to anon;
