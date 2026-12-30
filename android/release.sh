#!/bin/sh
# নতুন সংস্করণ বের করা: ./release.sh "আপডেটে কী বদলেছে"
# আগে app/build.gradle.kts-এ versionCode আর versionName বাড়ান।
# ওয়েবসাইটের app/ ফোল্ডারে APK আর latest.json বসায়; সাইটে deploy হলে সবার অ্যাপে আপডেট দেখাবে।
set -eu
cd "$(dirname "$0")"
[ -f keystore.properties ] || { echo "keystore.properties নেই, APK সাইন হবে না" >&2; exit 1; }
gradle -q testDebugUnitTest assembleRelease
mkdir -p ../app
cp app/build/outputs/apk/release/app-release.apk ../app/chandra.apk
python3 - "${1:-}" <<'P'
import hashlib, json, re, sys
g = open("app/build.gradle.kts").read()
json.dump({
    "versionCode": int(re.search(r"versionCode = (\d+)", g)[1]),
    "versionName": re.search(r'versionName = "([^"]+)"', g)[1],
    "notes": sys.argv[1],
    "sha256": hashlib.sha256(open("../app/chandra.apk", "rb").read()).hexdigest(),
}, open("../app/latest.json", "w"), ensure_ascii=False, indent=2)
P
cat ../app/latest.json
