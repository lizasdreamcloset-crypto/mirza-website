# ১২ নং চান্দ্রা (Android অ্যাপ)

Kotlin + Jetpack Compose-এ বানানো নেটিভ অ্যাপ। ভোটার স্লিপ খোঁজা, ভোটের কাউন্টডাউন আর ইউনিয়নের সেবার পাতা।

- সেবার স্থির তথ্য `Info.kt` ও `Union.kt`-এ। খবর, এলাকার নম্বর, হাট, মাদ্রাসা, রক্তদাতা আর ভোটের সময় আসে ওয়েবসাইটের `/admin#app` থেকে (`site_settings`, `Live.kt`)।
- ভোটারের কোনো তথ্য অ্যাপে বা এই রিপোতে নেই। সব খোঁজা হয় Supabase-এর `find_voter_slip` ফাংশন দিয়ে (`supabase/schema.sql`)।
- বিল্ড (JDK 17+, Android SDK 36, Gradle 8.14): `gradle testDebugUnitTest assembleRelease`
- সাইনিং কী রিপোতে রাখা যাবে না। `android/keystore.properties` ফাইলে `storeFile`, `storePassword`, `keyAlias`, `keyPassword` দিন। আপডেট একই কী দিয়ে সাইন না করলে পুরনো অ্যাপের উপর ইনস্টল হবে না।
- নতুন সংস্করণ: `app/build.gradle.kts`-এ `versionCode` ও `versionName` বাড়িয়ে `./release.sh "কী বদলেছে"` চালান। এটি ওয়েবসাইটের `app/` ফোল্ডারে `chandra.apk` আর `latest.json` বসায়। সাইটে deploy হলে পুরনো অ্যাপে আপডেটের কার্ড দেখাবে (`Updater.kt`)।
- ফন্ট: Anek Bangla (SIL OFL, `app/src/main/assets/AnekBangla-OFL.txt`)।
- ডিজাইন: রং আর লেখার মাপ `Theme.kt`-এ, গ্লাস কার্ড, বাটন, স্কেলেটন ও ফাঁকা পাতার নকশা `Parts.kt`-এ। লাইট ও ডার্ক দুটোই আছে, বাছাই হয় সেটিংসে।
- 3D আইকন (`res/drawable-nodpi/d3_*.webp`) বানানো হয় `art/icons.html` (three.js) দিয়ে: `/tmp/three`-এ `npm i three` করে `node go.js`, তারপর `python3 pack.py`।
