// আপনার সব তথ্য এই ফাইলে। এখানে বদলালেই পুরো সাইট বদলে যাবে।
// [বন্ধনীর] লেখাগুলো আপনার আসল তথ্য দিয়ে বদলান। লেখাগুলো অ্যাডমিন প্যানেল (/admin) থেকে যোগ করুন।
window.SITE = {
  tagline: "ভাবনা, গল্প আর জীবনের টুকরো কথা",
  intro: "শব্দ দিয়ে মনের কথা ধরে রাখতে ভালোবাসি। এখানে বিভিন্ন বিষয়ে আমার ভাবনা, গল্প আর কিছু উক্তি, সাথে আমার পড়াশোনা আর কর্মজীবনের গল্প।",
  email: "mirzaalamin207@gmail.com", // সাইটে যে ইমেইল দেখাতে চান
  socials: [
    { name: "Facebook", url: "https://www.facebook.com/share/1Cy6Cks7pv/" }
  ],
  // হোয়াটসঅ্যাপ নম্বর দেশের কোড সহ, + বা ফাঁকা ছাড়া (যেমন 9665XXXXXXXX)। খালি থাকলে বোতাম দেখাবে না।
  whatsapp: "8801407133556",

  // ইউপি নির্বাচনের ভোটগ্রহণ শুরুর সময় (বাংলাদেশ সময়), যেমন "2027-01-15T08:00:00+06:00"।
  // ফাঁকা থাকলে "তারিখ শীঘ্রই" দেখাবে। অ্যাডমিন প্যানেল থেকেও বদলানো যায়।
  electionAt: "2027-01-21T08:00:00+06:00",
  electionHours: 8, // ভোটগ্রহণ কত ঘণ্টা চলবে

  // ভোটার স্লিপ পেজের ছবির ফ্রেম: support = সমর্থনকারী ফ্রেম, vote = "আমি ভোট দিয়েছি" (আপাতত লুকানো)।
  // অ্যাডমিন প্যানেলের "ফ্রেম" পেজ থেকে বদলালে সেটাই কাজ করবে।
  frames: { support: true, vote: false, off: [] },

  // আমার ভ্রমণ: যে জেলাগুলো ঘুরেছেন (নতুন জেলা ঘুরলে নাম যোগ করুন, মানচিত্র আর % নিজে থেকে বদলাবে)
  visited: ["ঢাকা", "চাঁদপুর", "নারায়ণগঞ্জ", "কুমিল্লা", "গাজীপুর", "কক্সবাজার", "চট্টগ্রাম", "ফেনী", "যশোর", "ঝিনাইদহ",
    "কুষ্টিয়া", "নাটোর", "রাজশাহী", "বগুড়া", "জয়পুরহাট", "টাঙ্গাইল", "জামালপুর", "পাবনা", "সিরাজগঞ্জ", "রংপুর",
    "গাইবান্ধা", "নীলফামারী", "নেত্রকোণা", "লালমনিরহাট", "কুড়িগ্রাম", "ঠাকুরগাঁও", "পঞ্চগড়", "মৌলভীবাজার", "শরীয়তপুর", "দিনাজপুর",
    "মানিকগঞ্জ", "নোয়াখালী", "ময়মনসিংহ", "রাজবাড়ী", "মুন্সিগঞ্জ", "হবিগঞ্জ", "ব্রাহ্মণবাড়িয়া"],
  // ভ্রমণের গল্প (ঐচ্ছিক): { place: "কক্সবাজার", when: "২০২৪", text: "দুই লাইনে অভিজ্ঞতা", photo: "images/trip1.jpg" }
  travels: [],

  // হোমপেজের ছবির স্লাইড: images ফোল্ডারে ছবি রেখে নাম এখানে লিখুন, যেমন "images/photo1.jpg"
  // খালি থাকলে নমুনা ঘর দেখাবে। প্রতিটি ছবি ৩ সেকেন্ড থাকে।
  photos: ["images/photo1.jpg", "images/photo2.jpg", "images/photo3.jpg", "images/photo4.jpg", "images/photo5.jpg", "images/photo6.jpg", "images/photo7.jpg"],

  // Supabase চালু হলে লেখাগুলো সেখান থেকে আসবে; না থাকলে নিচের নমুনাগুলো দেখাবে।
  // type হবে: "thought" (ভাবনা), "story" (গল্প), "quote" (উক্তি)
  writings: [],

  career: [
    // logo দিলে নামের পাশে প্রতিষ্ঠানের লোগো দেখাবে; text খালি রাখলে কিছু দেখাবে না
    { when: "২০২৬ – বর্তমান", what: "কম্পিউটার অপারেটর", where: "Misk AlTaqaddom Contracting, সৌদি আরব", text: "",
      logo: "images/mtc-logo.jpg" },
    { when: "২০২৩ – ২০২৬", what: "AFO", where: "ব্র্যাক ব্যাংক (BRAC Bank), বাংলাদেশ", text: "",
      logo: "https://www.bracbank.com/logo.svg" }
  ],
  education: [
    // result (ফলাফল) আর group (বিভাগ) দিলে দেখাবে; খালি রাখলে দেখাবে না
    { degree: "অনার্স, রাষ্ট্রবিজ্ঞান বিভাগ", where: "ফরক্কাবাদ ডিগ্রি কলেজ", when: "শিক্ষাবর্ষ ২০১৯–২০২০", result: "" },
    { degree: "এইচএসসি (HSC)", where: "ফরক্কাবাদ ডিগ্রি কলেজ", when: "২০১৯", group: "মানবিক বিভাগ", result: "" },
    { degree: "এসএসসি (SSC)", where: "চান্দ্রা বাজার ইয়াকুব আলী স্মারক উচ্চ বিদ্যালয়", when: "২০১৭", group: "মানবিক বিভাগ", result: "" },
    { degree: "জেএসসি (JSC)", where: "চান্দ্রা বাজার ইয়াকুব আলী স্মারক উচ্চ বিদ্যালয়", when: "২০১৪", result: "" },
    { degree: "পিএসসি (PSC)", where: "১০২ নং আখনের হাট সরকারি প্রাথমিক বিদ্যালয়", when: "২০১১", result: "" }
  ],

  // ইংরেজি সংস্করণ (EN বাটন চাপলে এগুলো দেখায়)। লেখায় title_en / body_en দিলে লেখাও ইংরেজিতে দেখাবে।
  en: {
    tagline: "Thoughts, stories and fragments of life",
    intro: "I love holding the heart's words in writing. Here you will find my thoughts on many topics, stories and a few quotes, along with the story of my studies and career.",
    career: [
      { when: "2026 – Present", what: "Computer Operator", where: "Misk AlTaqaddom Contracting, Saudi Arabia" },
      { when: "2023 – 2026", what: "AFO", where: "BRAC Bank, Bangladesh" }
    ],
    education: [
      { degree: "Honours, Political Science", where: "Faraqqabad Degree College", when: "Session 2019–2020" },
      { degree: "HSC", where: "Faraqqabad Degree College", when: "2019", group: "Humanities" },
      { degree: "SSC", where: "Chandra Bazar Yakub Ali Smarak High School", when: "2017", group: "Humanities" },
      { degree: "JSC", where: "Chandra Bazar Yakub Ali Smarak High School", when: "2014" },
      { degree: "PSC", where: "No. 102 Akhoner Hat Government Primary School", when: "2011" }
    ]
  },

  // Supabase প্রজেক্ট বানানোর পর এখানে বসান (Project Settings → API)
  supabaseUrl: "https://cezgtydmhwwbwdbnnjld.supabase.co",
  supabaseAnonKey: "sb_publishable_MhdlMSX3KAcUUfMJ_qKm0g_8jhlAlBK"
};
