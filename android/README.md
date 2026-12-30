# ১২ নং চান্দ্রা (Android অ্যাপ)

Kotlin + Jetpack Compose-এ বানানো নেটিভ অ্যাপ। এখন শুধু ভোটার তালিকা: ওয়ার্ড বাছাই, নাম বা জন্মতারিখ দিয়ে খোঁজা, ভোটার স্লিপ শেয়ার বা গ্যালারিতে রাখা।

- ভোটারের কোনো তথ্য অ্যাপে বা এই রিপোতে নেই। সব খোঁজা হয় Supabase-এর `find_voter_slip` ফাংশন দিয়ে (`supabase/schema.sql`)।
- বিল্ড (JDK 17+, Android SDK 36, Gradle 8.14): `gradle testDebugUnitTest assembleRelease`
- সাইনিং কী রিপোতে রাখা যাবে না। `android/keystore.properties` ফাইলে `storeFile`, `storePassword`, `keyAlias`, `keyPassword` দিন। আপডেট একই কী দিয়ে সাইন না করলে পুরনো অ্যাপের উপর ইনস্টল হবে না।
- নতুন সংস্করণ: `app/build.gradle.kts`-এ `versionCode` ও `versionName` বাড়িয়ে `./release.sh "কী বদলেছে"` চালান। এটি ওয়েবসাইটের `app/` ফোল্ডারে `chandra.apk` আর `latest.json` বসায়। সাইটে deploy হলে পুরনো অ্যাপে আপডেটের কার্ড দেখাবে (`Updater.kt`)।
- ফন্ট: Anek Bangla (SIL OFL, `app/src/main/assets/AnekBangla-OFL.txt`)।
