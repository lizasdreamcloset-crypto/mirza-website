-- Supabase → SQL Editor-এ পুরোটা একবার চালান।

-- ১) লেখালেখি: কবিতা, গল্প, উক্তি
create table if not exists public.writings (
  id bigint generated always as identity primary key,
  type text not null check (type in ('poem', 'story', 'quote')),  -- poem = কবিতা, story = গল্প, quote = উক্তি
  title text,                      -- উক্তির জন্য ফাঁকা রাখা যায়
  body text not null,              -- পুরো লেখা; নতুন লাইন যেমন দেবেন তেমনই দেখাবে
  date text,                       -- যেমন: ২০২৬
  published boolean not null default true,  -- false দিলে সাইটে লুকানো থাকবে
  created_at timestamptz not null default now()
);
alter table public.writings enable row level security;
drop policy if exists "anyone can read published writings" on public.writings;
create policy "anyone can read published writings"
  on public.writings for select to anon using (published);

-- ২) যোগাযোগ ফর্মের বার্তা
create table if not exists public.messages (
  id bigint generated always as identity primary key,
  name text not null check (char_length(name) between 1 and 120),
  email text not null check (char_length(email) between 3 and 200),
  message text not null check (char_length(message) between 1 and 5000),
  created_at timestamptz not null default now()
);
alter table public.messages enable row level security;
-- ভিজিটর শুধু বার্তা পাঠাতে পারবে, কারও বার্তা পড়তে পারবে না।
drop policy if exists "anyone can send a message" on public.messages;
create policy "anyone can send a message"
  on public.messages for insert to anon with check (true);

-- ৩) ভোটার স্লিপ খুঁজুন (১২নং চান্দ্রা ইউনিয়ন পরিষদ নির্বাচন)
-- নিরাপত্তা: টেবিলটা কেউ সরাসরি পড়তে পারবে না (কোনো select policy নেই)।
-- শুধু নিচের find_voter_slip ফাংশন দিয়ে খোঁজা যায়, আর সেটা নাম + জন্মতারিখ দুটো মিললে
-- সর্বোচ্চ ৫টি ফলাফলে শুধু নাম, ওয়ার্ড, স্লিপ নম্বর আর ভোটকেন্দ্র ফেরত দেয়।
create or replace function public.norm_name(t text) returns text
  language sql immutable as $$
  select lower(regexp_replace(normalize(coalesce(t, ''), NFC), '[[:space:][:punct:]।]+', '', 'g'))
$$;

create table if not exists public.voters (
  id bigint generated always as identity primary key,
  ward smallint not null check (ward between 1 and 9),   -- ওয়ার্ড নম্বর
  name text not null,                                     -- ভোটারের নাম (তালিকায় যেমন আছে)
  dob date not null,                                      -- জন্মতারিখ
  slip_no text not null,                                  -- ভোটার স্লিপ / ক্রমিক নম্বর
  center text,                                            -- ভোটকেন্দ্রের নাম
  name_norm text generated always as (public.norm_name(name)) stored
);
create index if not exists voters_lookup on public.voters (dob, name_norm);
alter table public.voters enable row level security;
-- ইচ্ছা করে কোনো policy দেওয়া হয়নি: anon বা অন্য কেউ টেবিল পড়তে/লিখতে পারবে না।

create or replace function public.find_voter_slip(p_name text, p_dob date)
  returns table (name text, ward smallint, slip_no text, center text)
  language sql stable security definer set search_path = public as $$
  select v.name, v.ward, v.slip_no, v.center
  from public.voters v
  where v.dob = p_dob
    and char_length(public.norm_name(p_name)) >= 3
    and (v.name_norm = public.norm_name(p_name)
         or (char_length(public.norm_name(p_name)) >= 4 and v.name_norm like '%' || public.norm_name(p_name) || '%'))
  order by v.ward, v.slip_no
  limit 5
$$;
revoke all on function public.find_voter_slip(text, date) from public;
grant execute on function public.find_voter_slip(text, date) to anon;
