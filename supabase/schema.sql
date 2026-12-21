-- Supabase → SQL Editor-এ পুরোটা একবার চালান।
-- অ্যাডমিন প্যানেলের জন্য আলাদা ফাইল: supabase/admin.sql (এটার পরে চালান)।

-- ১) লেখালেখি: কবিতা, গল্প, উক্তি
create table if not exists public.writings (
  id bigint generated always as identity primary key,
  type text not null check (type in ('thought', 'poem', 'story', 'quote')),  -- thought = ভাবনা, story = গল্প, quote = উক্তি (poem পুরনো)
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
-- ১ থেকে ৯ নং ওয়ার্ড আলাদা। যে ওয়ার্ড বাছাই করা হয়, খোঁজা হয় শুধু সেই ওয়ার্ডে।
-- নাম (অংশ লিখলেও হবে), জন্মতারিখ, অথবা দুটো দিয়ে খোঁজা যায়।
-- নিরাপত্তা: টেবিলটা কেউ সরাসরি পড়তে পারবে না (কোনো select policy নেই)।
-- শুধু find_voter_slip ফাংশন দিয়ে খোঁজা যায়; একবারে সর্বোচ্চ ৩০টি ফলাফল, শুধু নাম, স্লিপ নম্বর আর ভোটকেন্দ্র।

-- নাম মেলানোর জন্য: ফাঁকা/চিহ্ন বাদ, স্বরবর্ণ আর কার একই ধরা হয় (আলামিন = আল আমিন = আল-আমিন), ী/ি আর ূ/ু একই।
create or replace function public.norm_name(t text) returns text
  language sql immutable as $$
  select translate(
    lower(regexp_replace(normalize(coalesce(t, ''), NFC), '[[:space:][:punct:]।ঃ]+', '', 'g')),
    'আইঈউঊএঐওঔীূঅ', 'ািিুুেৈোৌিু')
$$;

create table if not exists public.voters (
  id bigint generated always as identity primary key,
  ward smallint not null check (ward between 1 and 9),   -- ওয়ার্ড নম্বর
  name text not null,                                     -- ভোটারের নাম (তালিকায় যেমন আছে)
  dob date,                                               -- জন্মতারিখ
  slip_no text not null,                                  -- ভোটার স্লিপ / ক্রমিক নম্বর
  center text,                                            -- ভোটকেন্দ্রের নাম
  name_norm text generated always as (public.norm_name(name)) stored
);
create index if not exists voters_ward_dob on public.voters (ward, dob);
create index if not exists voters_ward_name on public.voters (ward, name_norm);
alter table public.voters enable row level security;
-- ইচ্ছা করে কোনো policy দেওয়া হয়নি: anon বা অন্য কেউ টেবিল পড়তে/লিখতে পারবে না।

-- ভোটার স্লিপের জন্য পিতা, মাতা আর ভোটার নম্বর
alter table public.voters add column if not exists father text;
alter table public.voters add column if not exists mother text;
alter table public.voters add column if not exists voter_no text;

drop function if exists public.find_voter_slip(text, date);
drop function if exists public.find_voter_slip(smallint, text, date);
create function public.find_voter_slip(p_ward smallint, p_name text default null, p_dob date default null)
  returns table (name text, slip_no text, center text, father text, mother text, voter_no text, dob date)
  language sql stable security definer set search_path = public as $$
  select v.name, v.slip_no, v.center, v.father, v.mother, v.voter_no, v.dob
  from public.voters v
  where v.ward = p_ward
    and (p_name is not null or p_dob is not null)
    and (p_name is null or (char_length(public.norm_name(p_name)) >= 2 and v.name_norm like '%' || public.norm_name(p_name) || '%'))
    and (p_dob is null or v.dob = p_dob)
  order by v.name
  limit 30
$$;
revoke all on function public.find_voter_slip(smallint, text, date) from public;
grant execute on function public.find_voter_slip(smallint, text, date) to anon;

-- ওয়ার্ড অনুযায়ী কতজন ভোটার আছে (শুধু সংখ্যা), ওয়ার্ডের ঘরে দেখানোর জন্য
create or replace function public.voter_ward_counts()
  returns table (ward smallint, total bigint)
  language sql stable security definer set search_path = public as $$
  select ward, count(*) from public.voters group by ward
$$;
revoke all on function public.voter_ward_counts() from public;
grant execute on function public.voter_ward_counts() to anon;

-- ৪) নতুন Supabase প্রজেক্টে anon-কে নিজে থেকে অনুমতি দেওয়া থাকে না, তাই আলাদা করে দেওয়া হলো।
-- (voters টেবিলে কোনো অনুমতি নেই; ভোটার খোঁজা শুধু ফাংশন দিয়ে।)
grant usage on schema public to anon;
grant select on public.writings to anon;
grant insert on public.messages to anon;
