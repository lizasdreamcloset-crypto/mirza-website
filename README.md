# মির্জা আল আমিন — পারসোনাল ওয়েবসাইট

সাধারণ HTML, CSS আর JavaScript দিয়ে বানানো। কোনো বিল্ড লাগে না, তাই Vercel-এ সরাসরি চলে।

## ফাইলগুলো
- `index.html` — পেজের কাঠামো
- `style.css` — ডিজাইন ও রং
- `config.js` — **আপনার সব তথ্য এখানে** (পরিচিতি, চাকরি জীবন, শিক্ষাগত যোগ্যতা, সোশ্যাল লিংক, নমুনা লেখা, Supabase চাবি)
- `app.js` — লেখার তালিকা ও পড়ার জানালা, মেনু, যোগাযোগ ফর্ম
- `support-frame.js`, `vote-frames.js`, `vote-frame.js`, `frame-tools.js` — ভোটার স্লিপ পেজের ছবির ফ্রেম (চালু/বন্ধ: `/admin` → ফ্রেম)
- `supabase/schema.sql` — লেখা (`writings`) আর বার্তা (`messages`) রাখার টেবিল

## ধাপে ধাপে চালু করা
১. **GitHub**: github.com-এ আপনার Gmail দিয়ে অ্যাকাউন্ট খুলে `mirza-website` নামে একটা repository বানান, তারপর এই ফোল্ডারের সব ফাইল আপলোড করুন।

২. **Supabase**: supabase.com-এ একই Gmail দিয়ে ঢুকে নতুন project বানান।
   - বাম মেনু থেকে **SQL Editor** খুলে `supabase/schema.sql`-এর লেখা পেস্ট করে **Run** চাপুন।
   - **Project Settings → API** থেকে `Project URL` আর `anon public` কী কপি করে `config.js`-এর `supabaseUrl` আর `supabaseAnonKey`-তে বসান। (anon কী সাইটে রাখা নিরাপদ, কারণ টেবিলে শুধু নতুন বার্তা পাঠানো যায়, পড়া যায় না।)
   - আসা বার্তাগুলো দেখবেন **Table Editor → messages**-এ।
   - **নতুন কবিতা/গল্প/উক্তি যোগ করতে**: Table Editor → `writings` → **Insert row**। `type`-এ লিখুন `poem` (কবিতা), `story` (গল্প) বা `quote` (উক্তি); `title`-এ শিরোনাম, `body`-তে পুরো লেখা, `date`-এ সাল। Save করলেই সাইটে চলে আসবে, কোড ছুঁতে হবে না।
   - Supabase-এ অন্তত একটা লেখা থাকলে সাইট `config.js`-এর নমুনা লেখার বদলে Supabase-এর লেখা দেখাবে।

৩. **Vercel**: vercel.com-এ "Continue with GitHub" দিয়ে ঢুকুন, **Add New → Project** থেকে `mirza-website` repo বেছে **Deploy** চাপুন। কোনো সেটিং বদলাতে হবে না।

এরপর GitHub-এ যেকোনো পরিবর্তন করলে Vercel নিজে থেকেই সাইট আপডেট করে দেবে।

## নিজের ছবি বসানো
ছবিটা `photo.jpg` নামে ফোল্ডারে রেখে `index.html`-এ `<div class="photo"><span>ম</span></div>` লাইনটা বদলে লিখুন:
`<div class="photo"><img src="photo.jpg" alt="মির্জা আল আমিন"></div>`
