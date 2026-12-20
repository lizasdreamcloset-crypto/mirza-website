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
