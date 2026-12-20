{
  const S = window.SITE || {};
  const $ = (id) => document.getElementById(id);
  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const TYPES = { all: "সব", poem: "কবিতা", story: "গল্প", quote: "উক্তি" };
  const hasDb = !!(S.supabaseUrl && S.supabaseAnonKey);
  const api = (path, opts = {}) => fetch(S.supabaseUrl.replace(/\/$/, "") + "/rest/v1/" + path, {
    ...opts,
    headers: { apikey: S.supabaseAnonKey, Authorization: "Bearer " + S.supabaseAnonKey, "Content-Type": "application/json", ...(opts.headers || {}) }
  });

  $("tagline").textContent = S.tagline || "";
  $("intro").textContent = S.intro || "";
  $("year").textContent = new Date().getFullYear().toLocaleString("bn-BD", { useGrouping: false });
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
    `<li>${c.logo ? `<img class="clogo" src="${esc(c.logo)}" alt="${esc(c.where)} লোগো" loading="lazy" onerror="this.remove()">` : ""}<em>${esc(c.when)}</em><b>${esc(c.what)}</b><i>${esc(c.where)}</i>${c.text ? `<span>${esc(c.text)}</span>` : ""}</li>`).join("");
  $("eduList").innerHTML = (S.education || []).map((e) => `
    <li><span class="yr${String(e.when).length > 6 ? " long" : ""}">${esc(e.when)}</span><h3>${esc(e.degree)}</h3><p>${esc(e.where)}</p>${e.result ? `<span class="res">${esc(e.result)}</span>` : ""}</li>`).join("");

  // ---- আমার ভ্রমণ: মানচিত্র আর হিসাব ----
  const bnNum = (n, d = 0) => Number(n).toLocaleString("bn-BD", { minimumFractionDigits: d, maximumFractionDigits: d, useGrouping: false });
  const nrm = (t) => String(t).normalize("NFC").replace(/\s+/g, "");
  const MAP = window.BD_MAP || [];
  const seen = new Set((S.visited || []).map(nrm));
  const isV = (d) => seen.has(nrm(d.bn));
  const vis = MAP.filter(isV), rem = MAP.filter((d) => !isV(d));
  const pv = MAP.length ? vis.length / MAP.length * 100 : 0;
  $("bdMap").innerHTML = MAP.map((d, i) => `<path d="${d.d}" class="${isV(d) ? "v" : "r"}" data-i="${i}" tabindex="0" aria-label="${esc(d.bn)}"><title>${esc(d.bn)}</title></path>`).join("")
    + vis.map((d) => `<text x="${d.x}" y="${d.y}">${esc(d.bn)}</text>`).join("");
  const info = $("mapInfo");
  const pick = (el) => {
    const d = MAP[+el.dataset.i]; if (!d) return;
    $("bdMap").querySelectorAll(".on").forEach((p) => p.classList.remove("on")); el.classList.add("on");
    info.textContent = d.bn + (isV(d) ? " · ঘুরেছি ✓" : " · এখনো বাকি");
    info.className = "mapinfo " + (isV(d) ? "iv" : "ir");
  };
  $("bdMap").addEventListener("click", (e) => { const p = e.target.closest("path"); if (p) pick(p); });
  $("bdMap").addEventListener("keydown", (e) => { if ((e.key === "Enter" || e.key === " ") && e.target.matches("path")) { e.preventDefault(); pick(e.target); } });
  $("ring").style.setProperty("--p", pv.toFixed(2));
  $("pctV").textContent = bnNum(pv, 2) + "%";
  $("nAll").textContent = bnNum(MAP.length) + "টি";
  $("nV").textContent = bnNum(vis.length) + "টি";
  $("nR").textContent = bnNum(rem.length) + "টি";
  $("barV").style.width = pv.toFixed(2) + "%";
  $("labV").textContent = `ঘুরেছি ${bnNum(vis.length)}টি (${bnNum(pv, 2)}%)`;
  $("labR").textContent = `বাকি ${bnNum(rem.length)}টি (${bnNum(100 - pv, 2)}%)`;
  $("hV").textContent = bnNum(vis.length); $("hR").textContent = bnNum(rem.length);
  const byBn = (a, b) => a.bn.localeCompare(b.bn, "bn");
  $("listV").innerHTML = vis.sort(byBn).map((d) => `<li>${esc(d.bn)}</li>`).join("");
  $("listR").innerHTML = rem.sort(byBn).map((d) => `<li>${esc(d.bn)}</li>`).join("");
  $("tripList").innerHTML = (S.travels || []).map((t) => `
    <article class="trip">
      ${t.photo ? `<div class="tpic"><img src="${esc(t.photo)}" alt="${esc(t.place)}" loading="lazy"></div>` : ""}
      <div class="tbody"><span class="when">${esc(t.when)}</span><h3>${esc(t.place)}</h3>${t.text ? `<p>${esc(t.text)}</p>` : ""}</div>
    </article>`).join("");

  // ---- আমার সম্পর্কে: বেন্টো গ্রিড (সব তথ্য config.js থেকে) ----
  {
    const c0 = (S.career || [])[0], e0 = (S.education || [])[0], W = S.writings || [];
    const cnt = (t) => W.filter((w) => w.type === t).length;
    const tiles = [
      `<div class="tile t-intro"><span class="tl">মির্জা আল আমিন</span><p>${esc(S.intro || "")}</p><img src="images/avatar.jpg" alt="" class="tav"></div>`,
      c0 && `<a class="tile t-job" href="#career">${c0.logo ? `<img src="${esc(c0.logo)}" alt="" class="tlogo" onerror="this.remove()">` : ""}<span class="tl">এখন কাজ করছি</span><b>${esc(c0.what)}</b><span class="ts">${esc(c0.where)}</span><span class="go">চাকরি জীবন →</span></a>`,
      e0 && `<a class="tile t-edu" href="#education"><span class="tl">পড়াশোনা</span><b>${esc(e0.degree)}</b><span class="ts">${esc(e0.where)}</span><span class="go">শিক্ষাগত যোগ্যতা →</span></a>`,
      MAP.length && `<a class="tile t-travel" href="#travel"><span class="tl">বাংলাদেশ ভ্রমণ</span><b class="big">${bnNum(vis.length)}<small>/${bnNum(MAP.length)}</small></b><span class="ts">জেলা ঘুরেছি · ${bnNum(pv, 2)}%</span><span class="tbar"><i style="width:${pv.toFixed(2)}%"></i></span><span class="go">মানচিত্র দেখুন →</span></a>`,
      `<a class="tile t-write" href="#writing"><span class="tl">লেখালেখি</span><div class="nums"><span><b>${bnNum(cnt("poem"))}</b>কবিতা</span><span><b>${bnNum(cnt("story"))}</b>গল্প</span><span><b>${bnNum(cnt("quote"))}</b>উক্তি</span></div><span class="go">লেখা পড়ুন →</span></a>`,
      `<a class="tile t-contact" href="#contact"><span class="tl">যোগাযোগ</span><b>চিঠি লিখুন</b><span class="ts">${esc(S.email || "")}</span><span class="go">লিখতে চাপুন →</span></a>`
    ].filter(Boolean);
    $("bento").innerHTML = tiles.join("");
  }

  // ---- চাকরি ও শিক্ষা: প্রথমে কয়েকটা দেখায়, "আরও দেখুন" চাপলে বাকিগুলো ----
  const collapse = (listId, btnId, limit) => {
    const items = [...$(listId).children], btn = $(btnId);
    let open = false;
    const draw = () => {
      items.forEach((li, i) => { li.hidden = !open && i >= limit; });
      btn.textContent = open ? "কম দেখুন ↑" : `আরও দেখুন (${(items.length - limit).toLocaleString("bn-BD")}টি) ↓`;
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
    ? photos.map((src, i) => `<figure class="slide"><img src="${esc(src)}" alt="মির্জা আল আমিনের ছবি ${(i + 1).toLocaleString("bn-BD")}" ${i ? 'loading="lazy"' : ""}></figure>`).join("")
    : [1, 2, 3].map((n) => `<figure class="slide ph"><svg width="44" height="44" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="5" width="18" height="14" rx="3"/><circle cx="9" cy="10" r="2"/><path d="M21 16l-5-5-8 8"/></svg><figcaption>আপনার ছবি ${n.toLocaleString("bn-BD")}</figcaption></figure>`).join("");
  const slides = [...slidesEl.children];
  dotsEl.innerHTML = slides.map((_, i) => `<button aria-label="ছবি ${(i + 1).toLocaleString("bn-BD")}"></button>`).join("");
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
  };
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
  animate(document.querySelectorAll(".timeline li,.edu li,form,.tile,.mapcard,.statcard,.tquote,.dlists > div,#about h2,#writing h2,#career h2,#education h2,#travel h2,#contact h2"));

  // ---- লেখালেখি ----
  let writings = S.writings || [];
  let current = "all";
  let expanded = false, isSub = false;
  const LIMIT = 2; // প্রতিটি ভাগে প্রথমে কয়টা লেখা দেখাবে

  const renderTabs = () => {
    $("tabs").innerHTML = Object.entries(TYPES).map(([k, label]) =>
      `<button role="tab" aria-selected="${k === current}" data-type="${k}">${label}</button>`).join("");
  };
  const renderList = () => {
    const all = writings.map((w, i) => ({ ...w, i })).filter((w) => current === "all" || w.type === current);
    const items = expanded ? all : all.slice(0, LIMIT);
    $("moreBtn").hidden = isSub || all.length <= LIMIT;
    $("moreBtn").textContent = expanded ? "কম দেখুন ↑" : `আরও দেখুন (${(all.length - LIMIT).toLocaleString("bn-BD")}টি) ↓`;
    $("list").innerHTML = items.length ? items.map((w) => w.type === "quote"
      ? `<figure class="piece q"><span class="t">${TYPES.quote}</span><p>“${esc(w.body)}”</p></figure>`
      : `<button class="piece" data-i="${w.i}"><span class="t">${esc(TYPES[w.type] || "")}${w.date ? " · " + esc(w.date) : ""}</span>
           <h3>${esc(w.title)}</h3><p>${esc(w.body)}</p><span class="more">পুরোটা পড়ুন →</span></button>`
    ).join("") : `<p class="empty">এই ধরনের লেখা এখনো যোগ করা হয়নি।</p>`;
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
  $("list").addEventListener("click", (e) => {
    const b = e.target.closest("button[data-i]");
    if (!b) return;
    const w = writings[+b.dataset.i];
    $("rType").textContent = TYPES[w.type] || "";
    $("rTitle").textContent = w.title || "";
    $("rDate").textContent = w.date || "";
    $("rBody").textContent = w.body || "";
    $("rBody").className = "rbody" + (w.type === "poem" ? " poem" : "");
    reader.showModal();
    reader.scrollTop = 0;
  });
  $("rClose").addEventListener("click", () => reader.close());
  reader.addEventListener("click", (e) => { if (e.target === reader) reader.close(); });

  const draw = () => { renderTabs(); renderList(); };
  draw();

  // Supabase থাকলে সেখান থেকে লেখা আনা হয়
  if (hasDb) {
    api("writings?select=type,title,body,date&published=eq.true&order=created_at.desc")
      .then((r) => r.ok ? r.json() : Promise.reject(r.status))
      .then((rows) => { if (Array.isArray(rows) && rows.length) { writings = rows; draw(); } })
      .catch(() => {});
  }

  // ---- আলাদা পেজ: মেনু থেকে খুললে শুধু ওই অংশ নিজের পেজে দেখায় ----
  const PAGES = {
    writing: ["লেখালেখি", "আমার লেখা কবিতা, গল্প আর উক্তি, সব এক জায়গায়।"],
    career: ["চাকরি জীবন", "যেখানে কাজ করেছি, যা শিখেছি।"],
    education: ["শিক্ষাগত যোগ্যতা", "প্রাথমিক বিদ্যালয় থেকে অনার্স পর্যন্ত।"],
    travel: ["আমার ভ্রমণ", "বাংলাদেশ ঘুরে দেখা আমার গল্প: কোন কোন জেলা ঘুরেছি, আর কতটা বাকি।"],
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
    document.title = page ? page[0] + " · মির্জা আল আমিন" : "মির্জা আল আমিন";
    expanded = isSub; renderList(); careerAll(isSub); eduAll(isSub);
    scrollTo({ top: 0, behavior: "instant" });
    stagger(isSub
      ? [$("phead").querySelector(".wrap"), ...document.querySelectorAll(".current .piece, .current .tabs, .current .timeline li, .current .edu li, .current .mapcard, .current .statcard, .current .tquote, .current .dlists > div, .current .trip, .current form, .current .two > div:first-child")]
      : document.querySelectorAll(".hero .intro > *"));
  };
  let first = true;
  const go = () => {
    loader.classList.remove("done");
    setTimeout(() => { route(); loader.classList.add("done"); }, calm ? 0 : first ? 650 : 550);
    first = false;
  };
  addEventListener("hashchange", go);
  $("toTop").addEventListener("click", (e) => { e.preventDefault(); scrollTo({ top: 0, behavior: calm ? "instant" : "smooth" }); });
  go();

  // ---- মোবাইল মেনু ----
  const btn = $("menuBtn"), links = $("links");
  btn.addEventListener("click", () => btn.setAttribute("aria-expanded", links.classList.toggle("open")));
  links.addEventListener("click", (e) => {
    if (e.target.closest("a")) { links.classList.remove("open"); btn.setAttribute("aria-expanded", "false"); }
  });

  // ---- যোগাযোগ ফর্ম → Supabase messages টেবিল ----
  const form = $("form"), status = $("status"), send = $("sendBtn");
  const say = (msg, kind) => { status.textContent = msg; status.className = "status " + kind; };
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const data = { name: $("name").value.trim(), email: $("email").value.trim(), message: $("message").value.trim() };
    if (!data.name || !data.message || !/^\S+@\S+\.\S+$/.test(data.email)) { say("নাম, সঠিক ইমেইল আর বার্তা তিনটিই লিখুন।", "err"); return; }
    if (!hasDb) { say("ফর্মটি এখনো চালু হয়নি। আপাতত ইমেইলে লিখুন: " + (S.email || ""), "err"); return; }
    send.disabled = true; say("পাঠানো হচ্ছে…", "");
    try {
      const res = await api("messages", { method: "POST", headers: { Prefer: "return=minimal" }, body: JSON.stringify(data) });
      if (!res.ok) throw new Error(res.status);
      form.reset(); say("ধন্যবাদ! আপনার বার্তা পৌঁছেছে।", "ok");
    } catch { say("বার্তা পাঠানো গেল না। একটু পরে আবার চেষ্টা করুন বা ইমেইল করুন।", "err"); }
    finally { send.disabled = false; }
  });
}
