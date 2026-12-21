{
  const RAW = window.SITE || {};
  // ---- ভাষা: বাংলা / ইংরেজি (EN বাটন) ----
  const EN = document.documentElement.lang === "en";
  const L = (bn, en) => EN ? en : bn;
  const LOC = EN ? "en-US" : "bn-BD";
  const num = (n) => Number(n).toLocaleString(LOC, { useGrouping: false });
  const mergeList = (a = [], b = []) => a.map((x, i) => ({ ...x, ...(b[i] || {}) }));
  const S = EN && RAW.en ? { ...RAW, ...RAW.en, career: mergeList(RAW.career, RAW.en.career), education: mergeList(RAW.education, RAW.en.education) } : RAW;
  const NAME = L("মির্জা আল আমিন", "Mirza Alamin");
  const $ = (id) => document.getElementById(id);
  if (EN) {
    document.querySelectorAll("[data-en]").forEach((el) => { el.textContent = el.dataset.en; });
    document.querySelectorAll("[data-en-label]").forEach((el) => el.setAttribute("aria-label", el.dataset.enLabel));
    document.querySelectorAll("[data-en-alt]").forEach((el) => { el.alt = el.dataset.enAlt; });
    document.querySelectorAll("[data-en-ph]").forEach((el) => { el.placeholder = el.dataset.enPh; });
    document.title = NAME;
  }
  $("langBtn").textContent = EN ? "বাং" : "EN";
  $("langBtn").addEventListener("click", () => {
    try { localStorage.setItem("lang", EN ? "bn" : "en"); } catch {}
    location.reload();
  });
  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const TYPES = EN ? { thought: "Thoughts", story: "Stories", quote: "Quotes", all: "All" } : { thought: "ভাবনা", story: "গল্প", quote: "উক্তি", all: "সব" };
  const IMG_ICON = `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="5" width="18" height="14" rx="3"/><circle cx="9" cy="10" r="2"/><path d="M21 16l-5-5-8 8"/></svg>`;
  const TYPE1 = EN ? { thought: "Thought", poem: "Poem", story: "Story", quote: "Quote" } : { ...TYPES, poem: "কবিতা" };
  const tw = (w) => EN ? { ...w, title: w.title_en || w.title, body: w.body_en || w.body } : w;
  const hasDb = !!(S.supabaseUrl && S.supabaseAnonKey);
  const api = (path, opts = {}) => fetch(S.supabaseUrl.replace(/\/$/, "") + "/rest/v1/" + path, {
    ...opts,
    headers: { apikey: S.supabaseAnonKey, ...(/^eyJ/.test(S.supabaseAnonKey) ? { Authorization: "Bearer " + S.supabaseAnonKey } : {}), "Content-Type": "application/json", ...(opts.headers || {}) }
  });

  $("tagline").textContent = S.tagline || "";
  $("intro").textContent = S.intro || "";
  $("year").textContent = num(new Date().getFullYear());
  $("mailLink").textContent = S.email || "";
  $("mailLink").href = "mailto:" + (S.email || "");
  // লোগো: Simple Icons (CC0)
  const ICONS = {
    Facebook: "M9.101 23.691v-7.98H6.627v-3.667h2.474v-1.58c0-4.085 1.848-5.978 5.858-5.978.401 0 .955.042 1.468.103a8.68 8.68 0 0 1 1.141.195v3.325a8.623 8.623 0 0 0-.653-.036 26.805 26.805 0 0 0-.733-.009c-.707 0-1.259.096-1.675.309a1.686 1.686 0 0 0-.679.622c-.258.42-.374.995-.374 1.752v1.297h3.919l-.386 2.103-.287 1.564h-3.246v8.245C19.396 23.238 24 18.179 24 12.044c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.628 3.874 10.35 9.101 11.647Z",
    WhatsApp: "M17.472 14.382c-.297-.149-1.758-.867-2.03-.967-.273-.099-.471-.148-.67.15-.197.297-.767.966-.94 1.164-.173.199-.347.223-.644.075-.297-.15-1.255-.463-2.39-1.475-.883-.788-1.48-1.761-1.653-2.059-.173-.297-.018-.458.13-.606.134-.133.298-.347.446-.52.149-.174.198-.298.298-.497.099-.198.05-.371-.025-.52-.075-.149-.669-1.612-.916-2.207-.242-.579-.487-.5-.669-.51-.173-.008-.371-.01-.57-.01-.198 0-.52.074-.792.372-.272.297-1.04 1.016-1.04 2.479 0 1.462 1.065 2.875 1.213 3.074.149.198 2.096 3.2 5.077 4.487.709.306 1.262.489 1.694.625.712.227 1.36.195 1.871.118.571-.085 1.758-.719 2.006-1.413.248-.694.248-1.289.173-1.413-.074-.124-.272-.198-.57-.347m-5.421 7.403h-.004a9.87 9.87 0 01-5.031-1.378l-.361-.214-3.741.982.998-3.648-.235-.374a9.86 9.86 0 01-1.51-5.26c.001-5.45 4.436-9.884 9.888-9.884 2.64 0 5.122 1.03 6.988 2.898a9.825 9.825 0 012.893 6.994c-.003 5.45-4.437 9.884-9.885 9.884m8.413-18.297A11.815 11.815 0 0012.05 0C5.495 0 .16 5.335.157 11.892c0 2.096.547 4.142 1.588 5.945L.057 24l6.305-1.654a11.882 11.882 0 005.683 1.448h.005c6.554 0 11.89-5.335 11.893-11.893a11.821 11.821 0 00-3.48-8.413Z"
  };
  const wa = String(S.whatsapp || "").replace(/\D/g, "");
  $("socials").innerHTML = [...(S.socials || []), ...(wa ? [{ name: "WhatsApp", url: "https://wa.me/" + wa }] : [])].map((s) =>
    `<a class="soc ${esc(s.name.toLowerCase())}" href="${esc(s.url)}" target="_blank" rel="noopener" aria-label="${esc(s.name)}" title="${esc(s.name)}">${ICONS[s.name] ? `<svg viewBox="0 0 24 24" width="26" height="26" aria-hidden="true"><path fill="currentColor" d="${ICONS[s.name]}"/></svg>` : esc(s.name)}</a>`).join("");

  $("careerList").innerHTML = (S.career || []).map((c) =>
    `<li>${c.logo ? `<img class="clogo" src="${esc(c.logo)}" alt="${esc(c.where)} ${L("লোগো", "logo")}" loading="lazy" onerror="this.remove()">` : ""}<em>${esc(c.when)}</em><b>${esc(c.what)}</b><i>${esc(c.where)}</i>${c.text ? `<span>${esc(c.text)}</span>` : ""}</li>`).join("");
  $("eduList").innerHTML = (S.education || []).map((e) => `
    <li><span class="yr${String(e.when).length > 6 ? " long" : ""}">${esc(e.when)}</span><h3>${esc(e.degree)}</h3>${e.group ? `<span class="grp">${esc(e.group)}</span>` : ""}<p>${esc(e.where)}</p>${e.result ? `<span class="res">${esc(e.result)}</span>` : ""}</li>`).join("");

  // ---- আমার ভ্রমণ: মানচিত্র আর হিসাব ----
  const bnNum = (n, d = 0) => Number(n).toLocaleString(LOC, { minimumFractionDigits: d, maximumFractionDigits: d, useGrouping: false });
  const nrm = (t) => String(t).normalize("NFC").replace(/\s+/g, "");
  const MAP = window.BD_MAP || [];
  const seen = new Set((S.visited || []).map(nrm));
  const isV = (d) => seen.has(nrm(d.bn));
  const dn = (d) => EN ? d.en : d.bn;
  const ti = EN ? "" : "টি";
  const vis = MAP.filter(isV), rem = MAP.filter((d) => !isV(d));
  const pv = MAP.length ? vis.length / MAP.length * 100 : 0;
  $("bdMap").innerHTML = MAP.map((d, i) => `<path d="${d.d}" class="${isV(d) ? "v" : "r"}" data-i="${i}" tabindex="0" aria-label="${esc(dn(d))}"><title>${esc(dn(d))}</title></path>`).join("")
    + vis.map((d) => `<text x="${d.x}" y="${d.y}">${esc(dn(d))}</text>`).join("");
  const info = $("mapInfo");
  const pick = (el) => {
    const d = MAP[+el.dataset.i]; if (!d) return;
    $("bdMap").querySelectorAll(".on").forEach((p) => p.classList.remove("on")); el.classList.add("on");
    info.textContent = dn(d) + (isV(d) ? L(" · ঘুরেছি ✓", " · visited ✓") : L(" · এখনো বাকি", " · not yet"));
    info.className = "mapinfo " + (isV(d) ? "iv" : "ir");
  };
  $("bdMap").addEventListener("click", (e) => { const p = e.target.closest("path"); if (p) pick(p); });
  $("bdMap").addEventListener("keydown", (e) => { if ((e.key === "Enter" || e.key === " ") && e.target.matches("path")) { e.preventDefault(); pick(e.target); } });
  $("ring").style.setProperty("--p", pv.toFixed(2));
  $("pctV").textContent = bnNum(pv, 2) + "%";
  $("nAll").textContent = bnNum(MAP.length) + ti;
  $("nV").textContent = bnNum(vis.length) + ti;
  $("nR").textContent = bnNum(rem.length) + ti;
  $("barV").style.width = pv.toFixed(2) + "%";
  $("labV").textContent = L(`ঘুরেছি ${bnNum(vis.length)}টি`, `Visited ${vis.length}`) + ` (${bnNum(pv, 2)}%)`;
  $("labR").textContent = L(`বাকি ${bnNum(rem.length)}টি`, `Remaining ${rem.length}`) + ` (${bnNum(100 - pv, 2)}%)`;
  $("hV").textContent = L(`যে ${bnNum(vis.length)}টি জেলা ঘুরেছি`, `${vis.length} districts I have visited`);
  $("hR").textContent = L(`যে ${bnNum(rem.length)}টি জেলা বাকি`, `${rem.length} districts still to go`);
  const byBn = (a, b) => dn(a).localeCompare(dn(b), EN ? "en" : "bn");
  $("listV").innerHTML = vis.sort(byBn).map((d) => `<li>${esc(dn(d))}</li>`).join("");
  $("listR").innerHTML = rem.sort(byBn).map((d) => `<li>${esc(dn(d))}</li>`).join("");
  $("tripList").innerHTML = (S.travels || []).map((t) => `
    <article class="trip">
      ${t.photo ? `<div class="tpic"><img src="${esc(t.photo)}" alt="${esc(t.place)}" loading="lazy"></div>` : ""}
      <div class="tbody"><span class="when">${esc(t.when)}</span><h3>${esc(t.place)}</h3>${t.text ? `<p>${esc(t.text)}</p>` : ""}</div>
    </article>`).join("");

  // ---- চাকরি ও শিক্ষা: প্রথমে কয়েকটা দেখায়, "আরও দেখুন" চাপলে বাকিগুলো ----
  const collapse = (listId, btnId, limit) => {
    const items = [...$(listId).children], btn = $(btnId);
    let open = false;
    const draw = () => {
      items.forEach((li, i) => { li.hidden = !open && i >= limit; });
      btn.textContent = open ? L("কম দেখুন ↑", "Show less ↑") : L(`আরও দেখুন (${num(items.length - limit)}টি) ↓`, `See more (${items.length - limit}) ↓`);
    };
    btn.hidden = items.length <= limit;
    btn.addEventListener("click", () => {
      open = !open; draw();
      if (!open) $(listId).closest("section").scrollIntoView();
    });
    draw();
    return (all) => { open = all; btn.hidden = all || items.length <= limit; draw(); };
  };
  const careerAll = collapse("careerList", "careerMore", 1);
  const eduAll = collapse("eduList", "eduMore", 2);

  // ---- ছবির স্লাইড: এক পাশ থেকে আসে, ৩ সেকেন্ড থাকে, অন্য পাশে চলে যায় ----
  const photos = (S.photos || []).filter(Boolean);
  const slidesEl = $("slides"), dotsEl = $("dots");
  slidesEl.innerHTML = photos.length
    ? photos.map((src, i) => `<figure class="slide"><img src="${esc(src)}" alt="${L("মির্জা আল আমিনের ছবি", "Photo of Mirza Alamin")} ${num(i + 1)}" ${i ? 'loading="lazy"' : ""}></figure>`).join("")
    : [1, 2, 3].map((n) => `<figure class="slide ph"><svg width="44" height="44" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="5" width="18" height="14" rx="3"/><circle cx="9" cy="10" r="2"/><path d="M21 16l-5-5-8 8"/></svg><figcaption>${L("আপনার ছবি", "Your photo")} ${num(n)}</figcaption></figure>`).join("");
  const slides = [...slidesEl.children];
  dotsEl.innerHTML = slides.map((_, i) => `<button aria-label="${L("ছবি", "Photo")} ${num(i + 1)}"></button>`).join("");
  const dots = [...dotsEl.children];
  let cur = 0, timer = null;
  const show = (n) => {
    if (n === cur) return;
    const next = slides[n], prev = slides[cur];
    next.style.transition = "none"; next.className = next.className.replace(/ (on|off)/g, "");
    void next.offsetWidth; next.style.transition = "";
    next.classList.add("on"); prev.classList.remove("on"); prev.classList.add("off");
    dots[cur].removeAttribute("aria-current"); dots[n].setAttribute("aria-current", "true");
    cur = n;
    setBg(n);
  };
  // হিরোর পেছনে ঝাপসা ছবি (images/bg/ ফোল্ডারের ছোট ঝাপসা কপি), স্লাইড বদলালে আস্তে বদলায়
  const bgs = [$("bgA"), $("bgB")]; let bgi = 0;
  bgs.forEach((im) => { im.onerror = () => im.classList.remove("on"); });
  const setBg = (n) => {
    const src = photos[n]; if (!src) return;
    const next = bgs[bgi ^ 1];
    next.onload = () => { next.classList.add("on"); bgs[bgi].classList.remove("on"); bgi ^= 1; };
    next.src = src.replace(/([^/]+)$/, "bg/$1");
  };
  setBg(0);
  const start = () => { clearInterval(timer); if (slides.length > 1) timer = setInterval(() => show((cur + 1) % slides.length), 3800); };
  slides[0].classList.add("on"); dots[0]?.setAttribute("aria-current", "true");
  dotsEl.hidden = slides.length < 2;
  dotsEl.addEventListener("click", (e) => { const i = dots.indexOf(e.target.closest("button")); if (i >= 0) { show(i); start(); } });
  document.addEventListener("visibilitychange", () => document.hidden ? clearInterval(timer) : start());
  start();

  // ---- ডার্ক/লাইট মোড ----
  const root = document.documentElement;
  $("themeBtn").addEventListener("click", () => {
    const dark = root.dataset.theme !== "light";
    root.dataset.theme = dark ? "light" : "dark";
    try { localStorage.setItem("theme", root.dataset.theme); } catch {}
  });

  // ---- স্ক্রল করলে নেভিগেশন গাঢ় হয় ----
  const nav = $("nav");
  const art = $("art"), still = matchMedia("(prefers-reduced-motion: reduce)").matches;
  const onScroll = () => {
    nav.classList.toggle("solid", scrollY > 40);
    if (!still && scrollY < innerHeight) art.style.transform = `translateY(${(scrollY * 0.08).toFixed(1)}px)`;
  };
  addEventListener("scroll", onScroll, { passive: true }); onScroll();

  // ---- স্ক্রল অ্যানিমেশন ----
  const motionOk = !matchMedia("(prefers-reduced-motion: reduce)").matches && "IntersectionObserver" in window;
  const io = motionOk ? new IntersectionObserver((list) => list.forEach((en) => {
    if (en.isIntersecting) { en.target.classList.add("reveal"); io.unobserve(en.target); }
  }), { threshold: 0.1 }) : null;
  function animate(els) { if (io) [...els].forEach((el) => io.observe(el)); }
  animate(document.querySelectorAll(".timeline li,.edu li,form,.mapcard,.statcard,.tquote,.dlists > div,#writing h2,#career h2,#education h2,#travel h2,#contact h2"));

  // ---- লেখালেখি ----
  let writings = S.writings || [];
  let current = "thought";
  const pickTab = () => { if (current === "thought" && !writings.some((w) => w.type === "thought")) current = "all"; };
  pickTab();
  let expanded = false, isSub = false;
  const LIMIT = 2; // প্রতিটি ভাগে প্রথমে কয়টা লেখা দেখাবে

  const renderTabs = () => {
    $("tabs").innerHTML = Object.entries(TYPES).map(([k, label]) =>
      `<button role="tab" aria-selected="${k === current}" data-type="${k}">${label}</button>`).join("");
  };
  const renderList = () => {
    const all = writings.map((w, i) => ({ ...tw(w), i })).filter((w) => current === "all" || w.type === current);
    const items = expanded ? all : all.slice(0, LIMIT);
    $("moreBtn").hidden = isSub || all.length <= LIMIT;
    $("moreBtn").textContent = expanded ? L("কম দেখুন ↑", "Show less ↑") : L(`আরও দেখুন (${num(all.length - LIMIT)}টি) ↓`, `See more (${all.length - LIMIT}) ↓`);
    $("list").innerHTML = items.length ? items.map((w) => w.type === "quote"
      ? `<figure class="piece q"><span class="t">${TYPE1.quote}</span><p>“${esc(w.body)}”</p><button class="mkq" type="button" data-q="${w.i}">${IMG_ICON}${L("ছবি বানান", "Make image")}</button></figure>`
      : `<button class="piece" data-i="${w.i}"><span class="t">${esc(TYPE1[w.type] || "")}${w.date ? " · " + esc(w.date) : ""}</span>
           <h3>${esc(w.title)}</h3><p>${esc(w.body)}</p><span class="more">${L("পুরোটা পড়ুন →", "Read in full →")}</span></button>`
    ).join("") : `<p class="empty">${writings.length ? L("এই ধরনের লেখা এখনো যোগ করা হয়নি।", "Nothing here yet.") : L("শীঘ্রই নতুন লেখা আসছে।", "New writing coming soon.")}</p>`;
    animate($("list").children);
  };

  $("tabs").addEventListener("click", (e) => {
    const b = e.target.closest("button[data-type]");
    if (!b) return;
    current = b.dataset.type; expanded = isSub; renderTabs(); renderList();
  });

  $("moreBtn").addEventListener("click", () => {
    expanded = !expanded; renderList();
    if (!expanded) $("writing").scrollIntoView();
  });

  // পড়ার জানালা
  const reader = $("reader");
  let openW = null;
  $("list").addEventListener("click", (e) => {
    const q = e.target.closest("button[data-q]");
    if (q) { makeCard(tw(writings[+q.dataset.q])); return; }
    const b = e.target.closest("button[data-i]");
    if (b) openReader(+b.dataset.i);
  });
  function openReader(i) {
    const w = openW = tw(writings[i]);
    $("rType").textContent = TYPE1[w.type] || "";
    $("rTitle").textContent = w.title || "";
    $("rDate").textContent = w.date || "";
    $("rBody").textContent = w.body || "";
    $("rBody").className = "rbody" + (w.type === "poem" ? " poem" : "");
    reader.showModal();
    reader.scrollTop = 0;
  }
  $("rClose").addEventListener("click", () => reader.close());
  $("rImg").addEventListener("click", () => { if (openW) makeCard(openW); });
  reader.addEventListener("click", (e) => { if (e.target === reader) reader.close(); });

  const draw = () => { renderTabs(); renderList(); };
  draw();

  // Supabase থাকলে সেখান থেকে লেখা আনা হয়
  if (hasDb) {
    api("writings?select=*&published=eq.true&order=created_at.desc")
      .then((r) => r.ok ? r.json() : Promise.reject(r.status))
      .then((rows) => { if (Array.isArray(rows) && rows.length) { writings = rows; current = "thought"; pickTab(); draw(); } })
      .catch(() => {});
  }

  // ---- আলাদা পেজ: মেনু থেকে খুললে শুধু ওই অংশ নিজের পেজে দেখায় ----
  const PAGES = EN ? {
    writing: ["Writings", "My thoughts, stories and quotes, all in one place."],
    career: ["Career", "Where I have worked, and what I learned."],
    education: ["Education", "From primary school to Honours."],
    travel: ["My Travels", "My story of exploring Bangladesh: the districts I have seen, and how many remain."],
    voter: ["Find your voter slip", "12 No. Chandra Union Parishad election: choose your ward, then search by name or date of birth to get your voter slip number."],
    contact: ["Contact", "If you liked a piece, or have an opinion or proposal, write to me."]
  } : {
    writing: ["লেখালেখি", "বিভিন্ন বিষয়ে আমার ভাবনা, গল্প আর উক্তি, সব এক জায়গায়।"],
    career: ["চাকরি জীবন", "যেখানে কাজ করেছি, যা শিখেছি।"],
    education: ["শিক্ষাগত যোগ্যতা", "প্রাথমিক বিদ্যালয় থেকে অনার্স পর্যন্ত।"],
    travel: ["আমার ভ্রমণ", "বাংলাদেশ ঘুরে দেখা আমার গল্প: কোন কোন জেলা ঘুরেছি, আর কতটা বাকি।"],
    voter: ["ভোটার স্লিপ খুঁজুন", "১২নং চান্দ্রা ইউনিয়ন পরিষদ নির্বাচন: ওয়ার্ড বেছে নিয়ে নাম বা জন্মতারিখ দিয়ে আপনার ভোটার স্লিপ নম্বর জেনে নিন।"],
    contact: ["যোগাযোগ", "কোনো লেখা ভালো লাগলে, মতামত বা প্রস্তাব থাকলে লিখুন।"]
  };
  const loader = $("loader");
  const calm = matchMedia("(prefers-reduced-motion: reduce)").matches;
  const stagger = (els) => [...els].forEach((el, i) => {
    el.classList.remove("reveal"); void el.offsetWidth;
    el.style.animationDelay = (i * 90) + "ms"; el.classList.add("reveal");
  });
  const route = () => {
    const key = location.hash.slice(1);
    const page = PAGES[key];
    isSub = !!page;
    document.body.classList.toggle("sub", isSub);
    $("phead").hidden = !isSub;
    document.querySelectorAll("main > section").forEach((sec) => sec.classList.toggle("current", sec.id === key));
    document.querySelectorAll(".links a").forEach((a) => a.toggleAttribute("aria-current", a.getAttribute("href") === "#" + key));
    if (page) { $("pTitle").textContent = page[0]; $("pSub").textContent = page[1]; }
    document.title = page ? page[0] + " · " + NAME : NAME;
    expanded = isSub; renderList(); careerAll(isSub); eduAll(isSub);
    scrollTo({ top: 0, behavior: "instant" });
    stagger(isSub
      ? [$("phead").querySelector(".wrap"), ...document.querySelectorAll(".current .piece, .current .tabs, .current .timeline li, .current .edu li, .current .mapcard, .current .statcard, .current .tquote, .current .dlists > div, .current .trip, .current form, .current .vside, .current .two > div:first-child")]
      : document.querySelectorAll(".hero .intro > *"));
  };
  let first = true;
  const go = () => {
    loader.classList.remove("done");
    setTimeout(() => { route(); loader.classList.add("done"); }, calm ? 0 : first ? 1000 : 850);
    first = false;
  };
  addEventListener("hashchange", go);
  $("toTop").addEventListener("click", (e) => { e.preventDefault(); scrollTo({ top: 0, behavior: calm ? "instant" : "smooth" }); });
  go();

  // ---- মোবাইল মেনু ----
  const btn = $("menuBtn"), links = $("links");
  const setMenu = (open) => {
    links.classList.toggle("open", open);
    document.body.classList.toggle("menu-open", open);
    btn.setAttribute("aria-expanded", open);
    btn.setAttribute("aria-label", open ? L("মেনু বন্ধ করুন", "Close menu") : L("মেনু খুলুন", "Open menu"));
  };
  $("mSoc").innerHTML = $("socials").innerHTML;
  btn.addEventListener("click", () => setMenu(!links.classList.contains("open")));
  document.addEventListener("keydown", (e) => { if (e.key === "Escape" && links.classList.contains("open")) setMenu(false); });
  links.addEventListener("click", (e) => {
    if (e.target.closest("a")) setMenu(false);
  });

  // ---- যোগাযোগ ফর্ম → Supabase messages টেবিল ----
  const form = $("form"), status = $("status"), send = $("sendBtn");
  const say = (msg, kind) => { status.textContent = msg; status.className = "status " + kind; };
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const data = { name: $("name").value.trim(), email: $("email").value.trim(), message: $("message").value.trim() };
    if (!data.name || !data.message || !/^\S+@\S+\.\S+$/.test(data.email)) { say(L("নাম, সঠিক ইমেইল আর বার্তা তিনটিই লিখুন।", "Please enter your name, a valid email and a message."), "err"); return; }
    if (!hasDb) { say(L("ফর্মটি এখনো চালু হয়নি। আপাতত ইমেইলে লিখুন: ", "The form is not active yet. For now, please email: ") + (S.email || ""), "err"); return; }
    send.disabled = true; say(L("পাঠানো হচ্ছে…", "Sending…"), "");
    try {
      const res = await api("messages", { method: "POST", headers: { Prefer: "return=minimal" }, body: JSON.stringify(data) });
      if (!res.ok) throw new Error(res.status);
      form.reset(); say(L("ধন্যবাদ! আপনার বার্তা পৌঁছেছে।", "Thank you! Your message has arrived."), "ok");
    } catch { say(L("বার্তা পাঠানো গেল না। একটু পরে আবার চেষ্টা করুন বা ইমেইল করুন।", "Could not send. Please try again later or email me."), "err"); }
    finally { send.disabled = false; }
  });
  // ---- ভোটার স্লিপ খুঁজুন: ১–৯ নং ওয়ার্ড আলাদা; Supabase-এর find_voter_slip শুধু বাছাই করা ওয়ার্ডে খোঁজে ----
  {
    const vRes = $("vRes"), vBtn = $("vBtn");
    let ward = 0, counts = {};
    let lastRows = [], slipBlob = null, slipUrl = "";
    const ELECTION = L("১২নং চান্দ্রা ইউনিয়ন পরিষদ নির্বাচন", "12 No. Chandra Union Parishad Election");
    // ---- নির্বাচনের কাউন্টডাউন ----
    {
      const at = S.electionAt ? new Date(S.electionAt) : null, hrs = +S.electionHours || 8;
      const ok = at && !isNaN(at), pad = (n) => (n < 10 ? num(0) : "") + num(n);
      const msg = (t) => { $("cdGrid").hidden = true; $("cdMsg").hidden = false; $("cdMsg").textContent = t; };
      if (ok) {
        const bd = new Date(+at + 6 * 3600e3), h = bd.getUTCHours(), m = bd.getUTCMinutes();
        const day = at.toLocaleDateString(LOC, { timeZone: "Asia/Dhaka", day: "numeric", month: "long", year: "numeric" });
        const part = h < 4 ? "রাত" : h < 12 ? "সকাল" : h < 15 ? "দুপুর" : h < 18 ? "বিকাল" : h < 20 ? "সন্ধ্যা" : "রাত";
        const h12 = h % 12 || 12, tm = EN ? at.toLocaleTimeString("en-US", { timeZone: "Asia/Dhaka", hour: "numeric", minute: "2-digit" }) : `${part} ${num(h12)}${m ? ":" + pad(m) : "টা"}`;
        $("cdDate").textContent = L("ভোটগ্রহণ: ", "Voting: ") + day + ", " + tm;
      }
      let timer;
      const tick = () => {
        if (!ok) { msg(L("নির্বাচনের তারিখ শীঘ্রই জানানো হবে।", "Election date will be announced soon.")); return; }
        const now = Date.now(), d = at - now, end = +at + hrs * 3600e3;
        if (d <= 0) { clearInterval(timer); $("cdown").classList.add("live"); msg(now < end ? L("আজ ভোট! ভোটগ্রহণ চলছে, আপনার ভোট দিন।", "Today is election day! Voting is open.") : L("নির্বাচন সম্পন্ন হয়েছে। সবাইকে ধন্যবাদ।", "The election is over. Thank you all.")); if (now < end) setTimeout(tick, end - now + 1000); return; }
        const s = Math.floor(d / 1000);
        $("cdD").textContent = num(Math.floor(s / 86400)); $("cdH").textContent = pad(Math.floor(s / 3600) % 24);
        $("cdM").textContent = pad(Math.floor(s / 60) % 60); $("cdS").textContent = pad(s % 60);
      };
      tick(); if (ok && at > Date.now()) timer = setInterval(tick, 1000);
    }
    const bnDate = (d) => { if (!d) return ""; const [y, m, dd] = String(d).split("-"); return `${num(+dd).padStart(2, L("০", "0"))}/${num(+m).padStart(2, L("০", "0"))}/${num(+y)}`; };
    const slipFields = (v) => [
      [L("নাম", "Name"), v.name], [L("পিতা", "Father"), v.father], [L("মাতা", "Mother"), v.mother],
      [L("জন্মতারিখ", "Date of birth"), bnDate(v.dob)], [L("ভোটার নং", "Voter no."), v.voter_no ? (EN ? v.voter_no : num(v.voter_no)) : ""],
      [L("ওয়ার্ড", "Ward"), wardName(ward)], [L("এলাকা", "Area"), v.center]
    ].filter(([, x]) => x);
    const openSlip = (v) => {
      $("slip").innerHTML = `<div class="slhead"><b>${L("ভোটার স্লিপ", "Voter Slip")}</b><span>${ELECTION}</span></div>
        <div class="slno"><span>${L("ক্রমিক নং", "Serial no.")}</span><b>${esc(v.slip_no)}</b></div>
        <dl>${slipFields(v).map(([k, x]) => `<div><dt>${k}</dt><dd>${esc(x)}</dd></div>`).join("")}</dl>
        <p class="slfoot">${L("ভোট দিতে যাওয়ার সময় এই স্লিপটি সাথে রাখুন।", "Bring this slip when you go to vote.")}</p>
        <p class="slcourt">${L("সৌজন্যে:", "Courtesy:")} <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path fill="currentColor" d="${ICONS.Facebook}"/></svg> <b>১২ নং চান্দ্রা ইউনিয়ন || CHANDRA</b></p>
        <p class="slsite">www.mirzaalamin.info</p>`;
      slipBlob = null; if (slipUrl) URL.revokeObjectURL(slipUrl); slipUrl = "";
      drawSlip(v).then((blob) => { slipBlob = blob; slipUrl = URL.createObjectURL(blob); $("slipDl").href = slipUrl; });
      $("slipDl").download = `voter-slip-${v.slip_no}.png`;
      $("slipDlg").showModal();
    };
    async function drawSlip(v) {
      const W = 1000, P = 60, ui = '"Anek Bangla","Hind Siliguri",sans-serif';
      try { await document.fonts.load(`600 40px ${ui}`, v.name); } catch {}
      const f = slipFields(v), rowH = 64, H = 330 + f.length * rowH + 200;
      const c = document.createElement("canvas"); c.width = W; c.height = H; const g = c.getContext("2d");
      g.fillStyle = "#fff"; g.fillRect(0, 0, W, H);
      g.strokeStyle = "#000"; g.lineWidth = 3; g.strokeRect(20, 20, W - 40, H - 40);
      g.setLineDash([10, 8]); g.lineWidth = 1.5; g.strokeRect(34, 34, W - 68, H - 68); g.setLineDash([]);
      g.fillStyle = "#000"; g.textAlign = "center"; g.textBaseline = "middle";
      g.font = `700 46px ${ui}`; g.fillText(L("ভোটার স্লিপ", "Voter Slip"), W / 2, 92);
      g.font = `500 28px ${ui}`; g.fillText(ELECTION, W / 2, 142);
      g.fillRect(P, 180, W - P * 2, 2);
      g.textAlign = "left"; g.font = `500 26px ${ui}`; g.fillText(L("ক্রমিক নং", "Serial no."), P, 228);
      g.font = `700 64px ${ui}`; g.fillText(v.slip_no, P, 282);
      let y = 340;
      f.forEach(([k, x]) => {
        g.font = `500 28px ${ui}`; g.fillStyle = "#444"; g.fillText(k + ":", P, y);
        g.fillStyle = "#000"; g.font = `600 32px ${ui}`;
        let t = String(x); while (g.measureText(t).width > W - P * 2 - 230 && t.length > 4) t = t.slice(0, -2);
        g.fillText(t === String(x) ? t : t + "…", P + 230, y); y += rowH;
      });
      g.fillRect(P, y - 20, W - P * 2, 1.5);
      g.textAlign = "center"; g.font = `500 24px ${ui}`; g.fillStyle = "#333";
      g.fillText(L("ভোট দিতে যাওয়ার সময় এই স্লিপটি সাথে রাখুন।", "Bring this slip when you go to vote."), W / 2, y + 30);
      const GRP = "১২ নং চান্দ্রা ইউনিয়ন || CHANDRA", pre = L("সৌজন্যে: ", "Courtesy: ");
      g.font = `600 28px ${ui}`; g.fillStyle = "#000";
      const pw = g.measureText(pre).width, gw = g.measureText(GRP).width, ic = 34, gap = 10, x0 = W / 2 - (pw + ic + gap + gw) / 2, cy = y + 80;
      g.textAlign = "left"; g.fillText(pre, x0, cy);
      g.save(); g.translate(x0 + pw, cy - ic / 2); g.scale(ic / 24, ic / 24); g.fill(new Path2D(ICONS.Facebook)); g.restore();
      g.fillText(GRP, x0 + pw + ic + gap, cy);
      g.textAlign = "center"; g.font = `600 24px ${ui}`; g.fillText("www.mirzaalamin.info", W / 2, y + 128);
      return new Promise((r) => c.toBlob(r, "image/png"));
    }
    $("vRes").addEventListener("click", (e) => { const b = e.target.closest("[data-s]"); if (b) openSlip(lastRows[+b.dataset.s]); });
    $("slipClose").addEventListener("click", () => $("slipDlg").close());
    $("slipDlg").addEventListener("click", (e) => { if (e.target === $("slipDlg")) $("slipDlg").close(); });
    $("slipShare").addEventListener("click", async () => {
      const blob = slipBlob || await new Promise((r) => setTimeout(() => r(slipBlob), 400));
      if (!blob) return;
      const file = new File([blob], $("slipDl").download, { type: "image/png" });
      try {
        if (navigator.canShare && navigator.canShare({ files: [file] })) { await navigator.share({ files: [file], title: L("ভোটার স্লিপ", "Voter slip"), text: "https://www.mirzaalamin.info/#voter" }); return; }
      } catch (err) { if (err && err.name === "AbortError") return; }
      $("slipDl").click();
    });
    const vSay = (m, k) => { $("vStatus").textContent = m; $("vStatus").className = "status " + (k || ""); };
    const MONTHS = EN ? ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"]
      : ["জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"];
    const opt = (v, t) => `<option value="${v}">${t}</option>`;
    const thisYear = new Date().getFullYear();
    $("vDay").innerHTML = opt("", L("তারিখ", "Day")) + Array.from({ length: 31 }, (_, i) => opt(i + 1, num(i + 1))).join("");
    $("vMonth").innerHTML = opt("", L("মাস", "Month")) + MONTHS.map((m, i) => opt(i + 1, m)).join("");
    $("vYear").innerHTML = opt("", L("সাল", "Year")) + Array.from({ length: thisYear - 17 - 1920 + 1 }, (_, i) => thisYear - 17 - i).map((y) => opt(y, num(y))).join("");
    const wardName = (n) => L(`${num(n)} নং ওয়ার্ড`, `Ward ${n}`);
    const drawWards = () => {
      $("wardGrid").innerHTML = Array.from({ length: 9 }, (_, i) => i + 1).map((n) => `<button class="wtile" type="button" data-w="${n}">
        <b>${num(n)}</b><span>${L("নং ওয়ার্ড", "Ward")}</span>${counts[n] ? `<small>${L(`${num(counts[n])} জন ভোটার`, `${counts[n]} voters`)}</small>` : ""}</button>`).join("");
    };
    drawWards();
    if (hasDb) api("rpc/voter_ward_counts", { method: "POST", body: "{}" }).then((r) => r.ok ? r.json() : []).then((rows) => {
      rows.forEach((r) => { counts[r.ward] = r.total; }); drawWards();
    }).catch(() => {});
    const openWard = (n) => {
      ward = n;
      $("vWards").hidden = !!n; $("vSearch").hidden = !n;
      if (n) { $("vWardTitle").textContent = wardName(n); vRes.innerHTML = ""; vSay(""); stagger([$("vSearch")]); $("voter").scrollIntoView({ block: "start" }); }
    };
    $("wardGrid").addEventListener("click", (e) => { const b = e.target.closest("[data-w]"); if (b) openWard(+b.dataset.w); });
    $("vBack").addEventListener("click", () => { openWard(0); stagger([$("vWards")]); });
    addEventListener("hashchange", () => { if (location.hash !== "#voter") openWard(0); });
    $("vForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      const name = $("vName").value.trim();
      const d = $("vDay").value, m = $("vMonth").value, y = $("vYear").value;
      vRes.innerHTML = "";
      const anyDob = d || m || y;
      if (anyDob && !(d && m && y)) { vSay(L("জন্মতারিখের তারিখ, মাস আর সাল তিনটিই বাছাই করুন।", "Please choose day, month and year."), "err"); return; }
      const dob = anyDob ? `${y}-${String(m).padStart(2, "0")}-${String(d).padStart(2, "0")}` : null;
      if (dob && new Date(dob + "T00:00:00Z").getUTCDate() !== +d) { vSay(L("এই তারিখটা সঠিক নয়।", "That date does not exist."), "err"); return; }
      if (name.replace(/\s/g, "").length < 2 && !dob) { vSay(L("নাম (অন্তত ২ অক্ষর) অথবা জন্মতারিখ দিন।", "Enter a name (at least 2 letters) or a date of birth."), "err"); return; }
      if (!hasDb) { vSay(L("এই ওয়ার্ডের ভোটার তালিকা এখনো যোগ করা হয়নি। শিগগিরই চালু হবে।", "This ward's voter list has not been added yet. Coming soon."), "err"); return; }
      vBtn.disabled = true; vSay(L("খোঁজা হচ্ছে…", "Searching…"));
      try {
        const r = await api("rpc/find_voter_slip", { method: "POST", body: JSON.stringify({ p_ward: ward, p_name: name || null, p_dob: dob }) });
        if (!r.ok) throw 0;
        const rows = await r.json();
        if (!rows.length) { vSay(L("এই ওয়ার্ডে মিল পাওয়া যায়নি। নামের বানান বদলে বা জন্মতারিখ দিয়ে দেখুন।", "No match in this ward. Try another spelling or the date of birth."), "err"); return; }
        vSay(rows.length >= 30 ? L("প্রথম ৩০টি ফলাফল দেখানো হচ্ছে। আরও নির্দিষ্ট করতে পুরো নাম বা জন্মতারিখ দিন।", "Showing the first 30. Add the full name or date of birth to narrow it.")
          : L(`${num(rows.length)}টি ফলাফল`, `${rows.length} result${rows.length > 1 ? "s" : ""}`), "ok");
        lastRows = rows;
        vRes.innerHTML = rows.map((v, i) => `<button class="vcard" type="button" data-s="${i}">
          <div><h3>${esc(v.name)}</h3>${v.father ? `<p>${L("পিতা", "Father")}: ${esc(v.father)}</p>` : ""}${v.mother ? `<p>${L("মাতা", "Mother")}: ${esc(v.mother)}</p>` : ""}</div>
          <div class="vnum"><span>${L("ক্রমিক নং", "Serial no.")}</span><b>${esc(v.slip_no)}</b><em>${L("স্লিপ দেখুন →", "View slip →")}</em></div>
        </button>`).join("");
        animate(vRes.children);
        if (innerWidth <= 900) vRes.scrollIntoView({ behavior: calm ? "instant" : "smooth", block: "start" });
      } catch { vSay(L("এখন খোঁজা গেল না। একটু পরে আবার চেষ্টা করুন।", "Could not search right now. Please try again later."), "err"); }
      finally { vBtn.disabled = false; }
    });
  }

  // ---- খোঁজা: লেখা, চাকরি, শিক্ষা, জেলা ----
  const sDlg = $("searchDlg"), sIn = $("sInput"), sRes = $("sResults");
  const fold = (t) => String(t || "").normalize("NFC").toLowerCase();
  const hi = (txt, q) => {
    const t = String(txt || ""), i = fold(t).indexOf(q);
    if (i < 0 || !q) return esc(t);
    return esc(t.slice(0, i)) + "<mark>" + esc(t.slice(i, i + q.length)) + "</mark>" + esc(t.slice(i + q.length));
  };
  const snip = (body, q) => {
    const t = String(body || "").replace(/\s+/g, " "), i = fold(t).indexOf(q);
    if (i < 0) return t.slice(0, 90) + (t.length > 90 ? "…" : "");
    let a = Math.max(0, i - 35);
    while (a > 0 && /[\u0981-\u0983\u09BC-\u09CD\u09D7]/.test(t[a])) a--;
    return (a ? "…" : "") + t.slice(a, i + q.length + 55) + (i + q.length + 55 < t.length ? "…" : "");
  };
  const runSearch = () => {
    const q = fold(sIn.value.trim());
    if (!q) { sRes.innerHTML = `<p class="shint">${L("ভাবনা, গল্প, উক্তি, চাকরি, পড়াশোনা বা জেলার নাম লিখুন।", "Type a thought, story, quote, job, school or district name.")}</p>`; return; }
    const out = [];
    writings.forEach((w0, i) => {
      const w = tw(w0);
      if (fold(w.title).includes(q) || fold(w.body).includes(q))
        out.push(`<button class="sres" data-k="w" data-v="${i}"><span class="st">${esc(TYPE1[w.type] || "")}</span><b>${w.title ? hi(w.title, q) : hi(snip(w.body, q), q)}</b>${w.title ? `<small>${hi(snip(w.body, q), q)}</small>` : ""}</button>`);
    });
    (S.career || []).forEach((c) => {
      if ([c.what, c.where, c.when].some((x) => fold(x).includes(q)))
        out.push(`<button class="sres" data-k="p" data-v="career"><span class="st">${L("চাকরি", "Career")}</span><b>${hi(c.what, q)}</b><small>${hi(c.where, q)} · ${hi(c.when, q)}</small></button>`);
    });
    (S.education || []).forEach((e) => {
      if ([e.degree, e.where, e.when, e.group].some((x) => fold(x).includes(q)))
        out.push(`<button class="sres" data-k="p" data-v="education"><span class="st">${L("পড়াশোনা", "Education")}</span><b>${hi(e.degree, q)}</b><small>${hi(e.where, q)} · ${hi(e.when, q)}</small></button>`);
    });
    MAP.forEach((d, i) => {
      if (fold(d.bn).includes(q) || fold(d.en).includes(q))
        out.push(`<button class="sres" data-k="d" data-v="${i}"><span class="st">${L("জেলা", "District")}</span><b>${hi(dn(d), q)}</b><small>${isV(d) ? L("ঘুরেছি ✓", "Visited ✓") : L("এখনো বাকি", "Not yet")}</small></button>`);
    });
    Object.entries(PAGES).forEach(([k, [t]]) => {
      if (fold(t).includes(q)) out.push(`<button class="sres" data-k="p" data-v="${k}"><span class="st">${L("পাতা", "Page")}</span><b>${hi(t, q)}</b></button>`);
    });
    sRes.innerHTML = out.length
      ? `<p class="scount">${L(`${num(out.length)}টি ফলাফল`, `${out.length} result${out.length > 1 ? "s" : ""}`)}</p>` + out.slice(0, 40).join("")
      : `<p class="shint">${L("কিছু পাওয়া যায়নি। অন্য শব্দ লিখে দেখুন।", "Nothing found. Try another word.")}</p>`;
  };
  $("searchBtn").addEventListener("click", () => { sIn.value = ""; runSearch(); sDlg.showModal(); setTimeout(() => sIn.focus(), 50); });
  $("sClose").addEventListener("click", () => sDlg.close());
  sDlg.addEventListener("click", (e) => { if (e.target === sDlg) sDlg.close(); });
  sIn.addEventListener("input", runSearch);
  sRes.addEventListener("click", (e) => {
    const b = e.target.closest(".sres"); if (!b) return;
    const { k, v } = b.dataset;
    sDlg.close();
    if (k === "w") openReader(+v);
    else if (k === "p") location.hash = "#" + v;
    else if (k === "d") {
      location.hash = "#travel";
      setTimeout(() => { const p = $("bdMap").querySelector(`path[data-i="${v}"]`); if (p) pick(p); }, 1100);
    }
  });

  // ---- উক্তি/লেখা থেকে ছবি-কার্ড (ডাউনলোড বা শেয়ার) ----
  const imgDlg = $("imgDlg");
  $("imgClose").addEventListener("click", () => imgDlg.close());
  imgDlg.addEventListener("click", (e) => { if (e.target === imgDlg) imgDlg.close(); });
  let cardBlob = null;
  $("imgShare").addEventListener("click", async () => {
    if (!cardBlob) return;
    const file = new File([cardBlob], "mirza-alamin.png", { type: "image/png" });
    try { await navigator.share({ files: [file], title: NAME, text: "https://www.mirzaalamin.info" }); } catch {}
  });
  async function makeCard(w) {
    const W = 1080, H = 1350, P = 110;
    const serif = '"Tiro Bangla","Hind Siliguri",Georgia,serif', ui = '"Anek Bangla","Hind Siliguri",sans-serif';
    try { await Promise.all([document.fonts.load(`60px ${serif}`, w.body), document.fonts.load(`600 34px ${ui}`, NAME), document.fonts.load('italic 500 40px "Cormorant Garamond"')]); } catch {}
    const c = document.createElement("canvas"); c.width = W; c.height = H;
    const g = c.getContext("2d");
    g.fillStyle = "#0b0a09"; g.fillRect(0, 0, W, H);
    let rg = g.createRadialGradient(W * 0.85, H * 0.1, 0, W * 0.85, H * 0.1, W * 0.9);
    rg.addColorStop(0, "rgba(201,169,106,.22)"); rg.addColorStop(1, "rgba(201,169,106,0)");
    g.fillStyle = rg; g.fillRect(0, 0, W, H);
    rg = g.createRadialGradient(W * 0.1, H, 0, W * 0.1, H, W * 0.7);
    rg.addColorStop(0, "rgba(201,169,106,.12)"); rg.addColorStop(1, "rgba(201,169,106,0)");
    g.fillStyle = rg; g.fillRect(0, 0, W, H);
    g.strokeStyle = "rgba(201,169,106,.75)"; g.lineWidth = 2; g.strokeRect(50, 50, W - 100, H - 100);
    g.strokeStyle = "rgba(201,169,106,.3)"; g.lineWidth = 1; g.strokeRect(64, 64, W - 128, H - 128);
    // উপরের লেবেল
    g.textAlign = "center"; g.textBaseline = "middle";
    g.fillStyle = "#c9a96a"; g.font = `500 30px ${ui}`;
    const label = TYPE1[w.type] || "";
    g.fillText(label, W / 2, 150);
    const lw = g.measureText(label).width / 2 + 24;
    g.fillRect(W / 2 - lw - 70, 150, 70, 1.5); g.fillRect(W / 2 + lw, 150, 70, 1.5);
    // লেখা ভাগ করে লাইন বানানো
    const isQ = w.type === "quote";
    const src = isQ ? w.body : String(w.body || "").split(/\n/).slice(0, 12).join("\n");
    const wrap = (txt, size) => {
      g.font = `${size}px ${serif}`;
      const out = [];
      String(txt).split("\n").forEach((para) => {
        if (!para.trim()) { out.push(""); return; }
        let line = "";
        para.split(/\s+/).forEach((word) => {
          const t = line ? line + " " + word : word;
          if (g.measureText(t).width > W - P * 2 && line) { out.push(line); line = word; } else line = t;
        });
        out.push(line);
      });
      return out;
    };
    const top = isQ ? 370 : 350, bottom = H - 300;
    let size = isQ ? 66 : 46, lines, lh;
    for (;;) { lines = wrap(src, size); lh = size * 1.6; if (lines.length * lh <= bottom - top || size <= 28) break; size -= 3; }
    let y = top + (bottom - top - lines.length * lh) / 2 + lh / 2;
    if (!isQ && w.title) {
      g.fillStyle = "#e3c98f"; g.font = `${Math.min(64, size + 16)}px ${serif}`;
      g.fillText(w.title, W / 2, 262);
    }
    if (isQ) {
      g.fillStyle = "rgba(201,169,106,.22)"; g.font = `italic 500 300px "Cormorant Garamond",Georgia,serif`;
      g.fillText("“", W / 2, 330);
    }
    g.fillStyle = "#eee8dd"; g.font = `${size}px ${serif}`;
    lines.forEach((ln) => { g.fillText(ln, W / 2, y); y += lh; });
    // নিচে নাম
    g.fillStyle = "#c9a96a"; g.fillRect(W / 2 - 40, H - 230, 80, 2);
    g.font = `600 40px ${ui}`; g.fillText(NAME, W / 2, H - 175);
    g.fillStyle = "#a39a8d"; g.font = `italic 500 30px "Cormorant Garamond",Georgia,serif`;
    g.fillText("www.mirzaalamin.info", W / 2, H - 125);
    const url = c.toDataURL("image/png");
    cardBlob = await new Promise((r) => c.toBlob(r, "image/png"));
    $("imgPrev").src = url; $("imgPrev").alt = (w.title || label) + " · " + NAME;
    $("imgDl").href = url;
    let canShare = false;
    try { canShare = !!(navigator.canShare && cardBlob && navigator.canShare({ files: [new File([cardBlob], "a.png", { type: "image/png" })] })); } catch {}
    $("imgShare").hidden = !canShare;
    if (reader.open) reader.close();
    imgDlg.showModal();
  }

}

// বক্সের উপর মাউসের আলো
if (matchMedia("(hover:hover)").matches) {
  document.addEventListener("pointermove", (e) => {
    const c = e.target.closest && e.target.closest(".piece,.timeline li,.edu li");
    if (!c) return;
    const r = c.getBoundingClientRect();
    c.style.setProperty("--mx", (e.clientX - r.left) + "px");
    c.style.setProperty("--my", (e.clientY - r.top) + "px");
  }, { passive: true });
}
