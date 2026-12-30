// অ্যাডমিন প্যানেল: Supabase Auth দিয়ে লগইন, তারপর লেখা, বার্তা ও সাইটের তথ্য সম্পাদনা।
// নিরাপত্তা ডেটাবেসের RLS নিয়মে: শুধু admins টেবিলে থাকা ইউজার লিখতে পারে।
{
  const C = window.SITE || {};
  const URL0 = (C.supabaseUrl || "").replace(/\/$/, ""), KEY = C.supabaseAnonKey || "";
  const $ = (id) => document.getElementById(id);
  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const bn = (n) => Number(n).toLocaleString("bn-BD", { useGrouping: false });
  const TYPE = { thought: "ভাবনা", poem: "কবিতা", story: "গল্প", quote: "উক্তি" };

  // ---- টোস্ট ----
  let tt;
  const toast = (msg, err) => { const t = $("toast"); t.textContent = msg; t.classList.toggle("err", !!err); t.classList.add("show"); clearTimeout(tt); tt = setTimeout(() => t.classList.remove("show"), 2600); };

  // ---- সেশন ----
  let sess = null;
  try { sess = JSON.parse(localStorage.getItem("adm_session") || "null"); } catch {}
  const saveSess = (s) => { sess = s; try { s ? localStorage.setItem("adm_session", JSON.stringify(s)) : localStorage.removeItem("adm_session"); } catch {} };
  async function auth(grant, body) {
    const r = await fetch(`${URL0}/auth/v1/token?grant_type=${grant}`, { method: "POST", headers: { apikey: KEY, "Content-Type": "application/json" }, body: JSON.stringify(body) });
    const j = await r.json().catch(() => ({}));
    if (!r.ok) throw new Error(j.error_description || j.msg || j.error || "login failed");
    return { access_token: j.access_token, refresh_token: j.refresh_token, expires_at: j.expires_at || Math.floor(Date.now() / 1000) + (j.expires_in || 3600), email: j.user?.email };
  }
  async function token() {
    if (!sess) throw new Error("no session");
    if (sess.expires_at - 60 < Date.now() / 1000) {
      try { saveSess({ ...await auth("refresh_token", { refresh_token: sess.refresh_token }), email: sess.email }); }
      catch (e) { saveSess(null); showLogin(); throw e; }
    }
    return sess.access_token;
  }
  async function api(path, opts = {}) {
    const r = await fetch(`${URL0}/rest/v1/${path}`, { ...opts, headers: { apikey: KEY, Authorization: "Bearer " + await token(), "Content-Type": "application/json", ...(opts.headers || {}) } });
    if (r.status === 401) { saveSess(null); showLogin(); throw new Error("401"); }
    if (!r.ok) { const j = await r.json().catch(() => ({})); throw new Error(j.message || r.status); }
    return r.status === 204 ? null : r.json().catch(() => null);
  }
  const setting = (key, value) => api("site_settings", { method: "POST", headers: { Prefer: "resolution=merge-duplicates,return=minimal" }, body: JSON.stringify({ key, value, updated_at: new Date().toISOString() }) });

  // ---- লগইন ----
  function showLogin() { $("app").hidden = true; $("login").hidden = false; }
  $("eye").onclick = () => { const p = $("lPass"); p.type = p.type === "password" ? "text" : "password"; };
  $("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = $("lEmail").value.trim(), password = $("lPass").value;
    $("lErr").textContent = "";
    if (!email || !password) { $("lErr").textContent = "ইমেইল আর পাসওয়ার্ড দুটোই লিখুন।"; return; }
    const b = $("lBtn"); b.disabled = true; b.innerHTML = '<span class="spin"></span> ঢুকছি…';
    try { saveSess(await auth("password", { email, password })); await start(); }
    catch (err) { $("lErr").textContent = /invalid/i.test(err.message) ? "ইমেইল বা পাসওয়ার্ড ভুল।" : /confirm/i.test(err.message) ? "ইমেইলটি এখনো নিশ্চিত (confirm) করা হয়নি।" : "লগইন হয়নি: " + err.message; }
    finally { b.disabled = false; b.textContent = "লগইন করুন"; }
  });
  const logout = async () => {
    try { await fetch(`${URL0}/auth/v1/logout`, { method: "POST", headers: { apikey: KEY, Authorization: "Bearer " + sess?.access_token } }); } catch {}
    saveSess(null); $("moreDlg").close(); showLogin(); toast("লগআউট হয়েছে");
  };
  ["logout", "logout2", "logout3"].forEach((id) => $(id).onclick = logout);

  // ---- ডেটা ----
  let writings = [], messages = [], settings = {};
  const cfg = (k) => settings[k] !== undefined ? settings[k] : C[k];

  async function start() {
    try {
      const ok = await api("rpc/is_admin", { method: "POST", body: "{}" });
      if (ok !== true) { saveSess(null); showLogin(); $("lErr").textContent = "এই অ্যাকাউন্টটি অ্যাডমিন নয়।"; return; }
    } catch (e) { if (e.message !== "401") { showLogin(); $("lErr").textContent = "সংযোগে সমস্যা: " + e.message; } return; }
    $("login").hidden = true; $("app").hidden = false;
    await Promise.all([
      api("writings?select=*&order=created_at.desc").then((r) => writings = r || []).catch(() => toast("লেখা আনা যায়নি", 1)),
      api("messages?select=*&order=created_at.desc").then((r) => messages = r || []).catch(() => toast("বার্তা আনা যায়নি", 1)),
      api("site_settings?select=key,value").then((r) => (r || []).forEach((x) => settings[x.key] = x.value)).catch(() => {})
    ]);
    renderAll();
    go(location.hash.slice(1) || "home");
  }

  // ---- নেভিগেশন ----
  const VIEWS = { home: ["ড্যাশবোর্ড", "স্বাগতম, মির্জা"], writings: ["কন্টেন্ট", "লেখা"], messages: ["ইনবক্স", "বার্তা"], profile: ["সাইট", "পরিচিতি"], career: ["জীবন", "চাকরি"], education: ["জীবন", "শিক্ষা"], travel: ["আমার ভ্রমণ", "ভ্রমণ"], photos: ["হোমপেজ", "ছবি"], frames: ["ভোটার স্লিপ পেজ", "ফ্রেম"], app: ["ইউনিয়ন", "চান্দ্রা অ্যাপ"] };
  function go(v) {
    if (v === "more") { $("moreDlg").showModal(); return; }
    if (!VIEWS[v]) v = "home";
    if ($("moreDlg").open) $("moreDlg").close();
    document.querySelectorAll(".view").forEach((s) => s.hidden = s.id !== "v-" + v);
    document.querySelectorAll("[data-v]").forEach((b) => b.classList.toggle("on", b.dataset.v === v || (b.dataset.v === "more" && ["profile", "career", "education", "travel", "frames", "app"].includes(v))));
    [$("vKicker").textContent, $("vTitle").textContent] = VIEWS[v];
    history.replaceState(null, "", "#" + v);
    scrollTo({ top: 0 });
  }
  document.addEventListener("click", (e) => {
    const b = e.target.closest("[data-v],[data-go]"); if (b) { go(b.dataset.v || b.dataset.go); return; }
    const n = e.target.closest("[data-new]"); if (n) openW(null, n.dataset.new);
  });
  $("moreDlg").addEventListener("click", (e) => { if (e.target === $("moreDlg")) $("moreDlg").close(); });

  function renderAll() { renderHome(); renderW(); renderM(); renderProfile(); renderElection(); careerEd.render(); eduEd.render(); renderTravel(); renderPhotos(); renderFrames(); appEds.forEach((x) => x.render()); }

  // ---- ড্যাশবোর্ড ----
  function renderHome() {
    const st = [["writings", "✎", writings.length, "মোট লেখা"], ["messages", "✉", messages.length, "বার্তা"], ["travel", "⌖", (cfg("visited") || []).length, "ঘোরা জেলা"], ["photos", "▣", (cfg("photos") || []).length, "ছবি"]];
    $("stats").innerHTML = st.map(([v, i, n, t]) => `<button class="stat" data-go="${v}"><i>${i}</i><b>${bn(n)}</b><span>${t}</span></button>`).join("");
    $("recentMsgs").innerHTML = messages.length ? messages.slice(0, 3).map((m) => `<div class="rmsg"><b>${esc(m.name)}</b><span>${esc(m.message)}</span></div>`).join("") : '<p class="muted">এখনো কোনো বার্তা আসেনি।</p>';
    const n = messages.length;
    ["msgBadge", "msgBadge2"].forEach((id) => { $(id).hidden = !n; $(id).textContent = bn(n); });
  }

  // ---- লেখা ----
  let wType = "all";
  $("wFilter").addEventListener("click", (e) => { const b = e.target.closest("[data-t]"); if (!b) return; wType = b.dataset.t; $("wFilter").querySelectorAll("button").forEach((x) => x.classList.toggle("on", x === b)); renderW(); });
  $("wSearch").addEventListener("input", renderW);
  function renderW() {
    const q = $("wSearch").value.trim().toLowerCase();
    const list = writings.filter((w) => (wType === "all" || w.type === wType) && (!q || (w.title + " " + w.body).toLowerCase().includes(q)));
    $("wNote").hidden = writings.length > 0;
    $("wList").innerHTML = list.length ? list.map((w) => `<button class="witem" data-w="${w.id}">
      <span class="wt">${TYPE[w.type] || w.type}${w.date ? " · " + esc(w.date) : ""}${w.published ? "" : ' <span class="off">লুকানো</span>'}</span>
      ${w.title ? `<h4>${esc(w.title)}</h4>` : ""}<p>${esc(w.body)}</p></button>`).join("")
      : `<div class="empty">${writings.length ? "কিছু পাওয়া যায়নি।" : "এখনো কোনো লেখা নেই। উপরের “নতুন লেখা” বাটনে চাপ দিন।"}</div>`;
  }
  $("wList").addEventListener("click", (e) => { const b = e.target.closest("[data-w]"); if (b) openW(writings.find((w) => String(w.id) === b.dataset.w)); });
  $("wNew").onclick = () => openW(null, wType === "all" ? "thought" : wType);

  let editing = null, curType = "thought";
  const setType = (t) => { curType = t; $("wType").querySelectorAll("button").forEach((b) => b.classList.toggle("on", b.dataset.t === t)); $("wTitleHint").textContent = t === "quote" ? "(উক্তির জন্য ফাঁকা রাখতে পারেন)" : ""; };
  $("wType").addEventListener("click", (e) => { const b = e.target.closest("[data-t]"); if (b) setType(b.dataset.t); });
  $("wPub").onchange = () => $("wPubTxt").textContent = $("wPub").checked ? "হ্যাঁ, প্রকাশিত" : "না, লুকানো থাকবে";
  function openW(w, type) {
    editing = w;
    $("wDlgTitle").textContent = w ? "লেখা সম্পাদনা" : "নতুন লেখা";
    setType(w ? w.type : type || "thought");
    $("wTitle").value = w?.title || ""; $("wBody").value = w?.body || ""; $("wDate").value = w ? (w.date || "") : bn(new Date().getFullYear());
    $("wTitleEn").value = w?.title_en || ""; $("wBodyEn").value = w?.body_en || "";
    $("wPub").checked = w ? !!w.published : true; $("wPub").onchange();
    $("wDel").hidden = !w; $("wDel").classList.remove("sure"); $("wDel").textContent = "মুছে ফেলুন";
    $("wErr").textContent = "";
    $("wDlg").showModal();
    setTimeout(() => (w ? $("wBody") : (curType === "quote" ? $("wBody") : $("wTitle"))).focus(), 50);
  }
  $("wClose").onclick = () => $("wDlg").close();
  $("wDlg").addEventListener("click", (e) => { if (e.target === $("wDlg")) $("wDlg").close(); });
  $("wForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const row = { type: curType, title: $("wTitle").value.trim() || null, body: $("wBody").value.replace(/\s+$/, ""), date: $("wDate").value.trim() || null, published: $("wPub").checked, title_en: $("wTitleEn").value.trim() || null, body_en: $("wBodyEn").value.trim() || null };
    if (!row.body.trim()) { $("wErr").textContent = "লেখার ঘরটি ফাঁকা।"; return; }
    if (curType !== "quote" && !row.title) { $("wErr").textContent = "ভাবনা বা গল্পের একটা শিরোনাম দিন।"; return; }
    const b = $("wSave"); b.disabled = true;
    try {
      if (editing) { const [r] = await api(`writings?id=eq.${editing.id}`, { method: "PATCH", headers: { Prefer: "return=representation" }, body: JSON.stringify(row) }); Object.assign(editing, r); }
      else { const [r] = await api("writings", { method: "POST", headers: { Prefer: "return=representation" }, body: JSON.stringify(row) }); writings.unshift(r); }
      $("wDlg").close(); renderW(); renderHome(); toast(editing ? "লেখা আপডেট হয়েছে ✓" : "নতুন লেখা যোগ হয়েছে ✓");
    } catch (err) { $("wErr").textContent = "সংরক্ষণ হয়নি: " + err.message; }
    finally { b.disabled = false; }
  });
  $("wDel").onclick = async () => {
    const b = $("wDel");
    if (!b.classList.contains("sure")) { b.classList.add("sure"); b.textContent = "নিশ্চিত? আবার চাপুন"; return; }
    try { await api(`writings?id=eq.${editing.id}`, { method: "DELETE" }); writings = writings.filter((w) => w !== editing); $("wDlg").close(); renderW(); renderHome(); toast("লেখা মুছে ফেলা হয়েছে"); }
    catch (err) { $("wErr").textContent = "মোছা যায়নি: " + err.message; }
  };

  // ---- বার্তা ----
  const when = (t) => new Date(t).toLocaleString("bn-BD", { day: "numeric", month: "long", year: "numeric", hour: "numeric", minute: "2-digit" });
  function renderM() {
    $("mList").innerHTML = messages.length ? messages.map((m) => `<article class="msg">
      <div class="mh"><b>${esc(m.name)}</b><time>${when(m.created_at)}</time></div>
      <div class="me">${esc(m.email)}</div><p>${esc(m.message)}</p>
      <div class="ma"><a class="btn gold" href="mailto:${esc(m.email)}?subject=${encodeURIComponent("Re: আপনার বার্তা")}">উত্তর দিন</a><button class="btn danger" data-del="${m.id}">মুছুন</button></div></article>`).join("")
      : '<div class="empty">এখনো কোনো বার্তা আসেনি। সাইটের যোগাযোগ ফর্ম থেকে কেউ লিখলে এখানে দেখাবে।</div>';
  }
  $("mList").addEventListener("click", async (e) => {
    const b = e.target.closest("[data-del]"); if (!b) return;
    if (!b.classList.contains("sure")) { b.classList.add("sure"); b.textContent = "নিশ্চিত?"; return; }
    try { await api(`messages?id=eq.${b.dataset.del}`, { method: "DELETE" }); messages = messages.filter((m) => String(m.id) !== b.dataset.del); renderM(); renderHome(); toast("বার্তা মুছে ফেলা হয়েছে"); }
    catch (err) { toast("মোছা যায়নি: " + err.message, 1); }
  });

  // ---- পরিচিতি ----
  function renderProfile() {
    const p = { tagline: C.tagline, intro: C.intro, email: C.email, whatsapp: C.whatsapp, ...(settings.profile || {}) };
    const soc = cfg("socials") || [];
    $("pTag").value = p.tagline || ""; $("pIntro").value = p.intro || ""; $("pEmail").value = p.email || ""; $("pWa").value = p.whatsapp || "";
    $("pFb").value = (soc.find((s) => s.name === "Facebook") || {}).url || "";
  }
  $("pForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const profile = { tagline: $("pTag").value.trim(), intro: $("pIntro").value.trim(), email: $("pEmail").value.trim(), whatsapp: $("pWa").value.replace(/\D/g, "") };
    const fb = $("pFb").value.trim();
    const socials = [...(cfg("socials") || []).filter((s) => s.name !== "Facebook"), ...(fb ? [{ name: "Facebook", url: fb }] : [])];
    try { await setting("profile", profile); await setting("socials", socials); settings.profile = profile; settings.socials = socials; toast("পরিচিতি সংরক্ষণ হয়েছে ✓"); }
    catch (err) { toast("সংরক্ষণ হয়নি: " + err.message, 1); }
  });

  // ---- নির্বাচনের সময় ----
  function renderElection() {
    const e = settings.election || { at: C.electionAt, hours: C.electionHours };
    $("eAt").value = e.at ? new Date(new Date(e.at).getTime() + 6 * 3600e3).toISOString().slice(0, 16) : "";
    $("eHrs").value = e.hours || 8;
  }
  $("eForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const v = $("eAt").value, election = { at: v ? v + ":00+06:00" : "", hours: Math.max(1, Math.min(24, +$("eHrs").value || 8)) };
    try { await setting("election", election); settings.election = election; toast(v ? "নির্বাচনের সময় সংরক্ষণ হয়েছে ✓" : "সময় মুছে দেওয়া হয়েছে"); }
    catch (err) { toast("সংরক্ষণ হয়নি: " + err.message, 1); }
  });

  // ---- ফ্রেম চালু/বন্ধ ---- settings.frames = { support, vote, off: [বন্ধ করা ভোটের ফ্রেমের id] }
  const frames = () => ({ support: true, vote: false, off: [], ...C.frames, ...settings.frames });
  $("fGrid").innerHTML = window.VOTE_FRAMES.map((f) => `<div class="fitem" data-id="${f.id}"><canvas width="360" height="360" role="img" aria-label="${f.name}"></canvas><h4>${f.name}</h4>
    <label class="switch"><input type="checkbox" aria-label="${f.name}"><span></span><b></b></label></div>`).join("");
  const paintFrames = () => $("fGrid").querySelectorAll(".fitem").forEach((el) => {
    const g = el.querySelector("canvas").getContext("2d"); g.setTransform(1 / 3, 0, 0, 1 / 3, 0, 0);
    window.VOTE_FRAMES.find((f) => f.id === el.dataset.id).draw(g, { name: "", note: "আমার ভোট, আমার অধিকার", area: "১২ নং চান্দ্রা ইউনিয়ন" });
  });
  function renderFrames() {
    const f = frames(), put = (i, on) => { i.checked = on; i.parentNode.querySelector("b").textContent = on ? "চালু" : "বন্ধ"; };
    put($("fSupport"), f.support); put($("fVote"), f.vote);
    $("fGrid").classList.toggle("dim", !f.vote);
    $("fGrid").querySelectorAll(".fitem").forEach((el) => { const on = !f.off.includes(el.dataset.id); el.classList.toggle("isoff", !on); const i = el.querySelector("input"); put(i, on); i.disabled = !f.vote; });
    Promise.all([500, 600, 700, 800].map((w) => document.fonts.load(`${w} 40px "Anek Bangla"`, "আমি ভোট"))).catch(() => {}).then(paintFrames);
  }
  $("v-frames").addEventListener("change", async (e) => {
    const f = frames(), on = e.target.checked, id = e.target.closest(".fitem")?.dataset.id;
    if (e.target.id === "fSupport") f.support = on; else if (e.target.id === "fVote") f.vote = on;
    else f.off = on ? f.off.filter((x) => x !== id) : [...f.off, id];
    const all = $("v-frames").querySelectorAll("input"); all.forEach((i) => i.disabled = true);
    try { await setting("frames", f); settings.frames = f; toast(on ? "চালু হয়েছে ✓" : "বন্ধ হয়েছে ✓"); }
    catch (err) { toast("সংরক্ষণ হয়নি: " + err.message, 1); }
    all.forEach((i) => i.disabled = false); renderFrames();
  });

  // ---- তালিকা সম্পাদক (চাকরি ও শিক্ষা) ----
  function listEditor(key, mount, title, fields, blank) {
    let items = null;
    const ed = {
      render() {
        items = JSON.parse(JSON.stringify(cfg(key) || []));
        draw();
      }
    };
    function draw() {
      $(mount).innerHTML = items.map((it, i) => `<div class="litem" data-i="${i}">
        <div class="lh"><b>${title} ${bn(i + 1)}</b><div class="acts">
          <button class="ibtn" data-a="up" ${i ? "" : "disabled"} aria-label="উপরে">↑</button>
          <button class="ibtn" data-a="down" ${i < items.length - 1 ? "" : "disabled"} aria-label="নিচে">↓</button>
          <button class="ibtn" data-a="del" aria-label="মুছুন">✕</button></div></div>
        <div class="fgrid">${fields.map(([f, lab, full, type]) => `<div class="${full ? "full" : ""}"><label>${lab}</label>${type === "area" ? `<textarea data-f="${f}" rows="2">${esc(it[f])}</textarea>` : `<input data-f="${f}" value="${esc(it[f])}">`}
          ${f === "logo" ? `<div class="logoprev">${it.logo ? `<img src="${esc(it.logo)}" alt="">` : ""}<label class="btn ghost upl" style="margin:0">লোগো আপলোড<input type="file" accept="image/*" data-logo="${i}" hidden></label></div>` : ""}</div>`).join("")}</div></div>`).join("")
        + `<button class="addrow" data-a="add">＋ নতুন ${title} যোগ করুন</button><div class="savebar"><button class="btn gold" data-a="save">সংরক্ষণ করুন</button></div>`;
    }
    $(mount).addEventListener("input", (e) => { const f = e.target.dataset.f; if (!f) return; items[+e.target.closest("[data-i]").dataset.i][f] = e.target.value; });
    $(mount).addEventListener("change", async (e) => {
      const inp = e.target.closest("[data-logo]"); if (!inp || !inp.files[0]) return;
      try { toast("লোগো আপলোড হচ্ছে…"); const url = await upload(inp.files[0], 400, false); items[+inp.dataset.logo].logo = url; draw(); toast("লোগো আপলোড হয়েছে, এখন সংরক্ষণ করুন"); }
      catch (err) { toast("আপলোড হয়নি: " + err.message, 1); }
    });
    $(mount).addEventListener("click", async (e) => {
      const b = e.target.closest("[data-a]"); if (!b) return;
      const i = +b.closest("[data-i]")?.dataset.i;
      const a = b.dataset.a;
      if (a === "add") { items.push({ ...blank }); draw(); $(mount).querySelector(`[data-i="${items.length - 1}"] input`)?.focus(); }
      else if (a === "up") { [items[i - 1], items[i]] = [items[i], items[i - 1]]; draw(); }
      else if (a === "down") { [items[i + 1], items[i]] = [items[i], items[i + 1]]; draw(); }
      else if (a === "del") { if (!b.classList.contains("sure")) { b.classList.add("sure"); b.textContent = "?"; b.style.background = "var(--red)"; return; } items.splice(i, 1); draw(); }
      else if (a === "save") {
        const clean = items.map((it) => Object.fromEntries(Object.entries(it).map(([k, v]) => [k, typeof v === "string" ? v.trim() : v])));
        b.disabled = true;
        try { await setting(key, clean); settings[key] = clean; toast(title + " সংরক্ষণ হয়েছে ✓"); renderHome(); }
        catch (err) { toast("সংরক্ষণ হয়নি: " + err.message, 1); }
        finally { b.disabled = false; }
      }
    });
    return ed;
  }
  const careerEd = listEditor("career", "careerEd", "চাকরি", [["what", "পদ", 0], ["where", "প্রতিষ্ঠান", 0], ["when", "সময় (যেমন: ২০২৩ – ২০২৬)", 0], ["logo", "লোগোর লিংক (ঐচ্ছিক)", 0], ["text", "কাজের বিবরণ (ঐচ্ছিক)", 1, "area"]], { what: "", where: "", when: "", logo: "", text: "" });
  const eduEd = listEditor("education", "eduEd", "শিক্ষা", [["degree", "ডিগ্রি / পরীক্ষা", 0], ["where", "প্রতিষ্ঠান", 0], ["when", "সাল", 0], ["group", "বিভাগ (ঐচ্ছিক)", 0], ["result", "ফলাফল (ঐচ্ছিক)", 1]], { degree: "", where: "", when: "", group: "", result: "" });

  // ---- চান্দ্রা অ্যাপ ---- (android/ এর Live.kt এই key গুলো পড়ে)
  const appEds = [
    listEditor("app_notices", "appNotices", "নোটিশ", [["title", "শিরোনাম", 0], ["date", "তারিখ (ঐচ্ছিক)", 0], ["text", "বিস্তারিত", 1, "area"]], { title: "", date: "", text: "" }),
    listEditor("app_numbers", "appNumbers", "নম্বর", [["name", "কার নম্বর", 0], ["phone", "ফোন নম্বর", 0]], { name: "", phone: "" }),
    listEditor("app_markets", "appMarkets", "বাজার", [["name", "বাজারের নাম", 0], ["days", "হাটের দিন (ঐচ্ছিক)", 0]], { name: "", days: "" }),
    listEditor("app_schools", "appSchools", "প্রতিষ্ঠান", [["name", "নাম", 0], ["note", "ঠিকানা বা অন্য কথা (ঐচ্ছিক)", 0]], { name: "", note: "" }),
    listEditor("app_donors", "appDonors", "রক্তদাতা", [["name", "নাম", 0], ["group", "রক্তের গ্রুপ (যেমন: O+)", 0], ["phone", "ফোন নম্বর", 0]], { name: "", group: "", phone: "" })
  ];

  // ---- ভ্রমণ ----
  const MAP = window.BD_MAP || [];
  let visited = null;
  function renderTravel() {
    visited = new Set(cfg("visited") || []);
    $("aMap").innerHTML = MAP.map((d, i) => `<path d="${d.d}" data-d="${i}"><title>${esc(d.bn)}</title></path>`).join("");
    drawTravel();
  }
  function drawTravel() {
    $("aMap").querySelectorAll("path").forEach((p) => p.classList.toggle("v", visited.has(MAP[+p.dataset.d].bn)));
    const q = $("tSearch").value.trim();
    const names = MAP.map((d) => d.bn).sort((a, b) => a.localeCompare(b, "bn"));
    $("dChips").innerHTML = names.filter((n) => !q || n.includes(q)).map((n) => `<button class="${visited.has(n) ? "v" : ""}" data-n="${esc(n)}">${esc(n)}</button>`).join("");
    $("tSum").innerHTML = `<b>${bn(visited.size)}</b><span class="muted">/ ${bn(MAP.length)} জেলা ঘোরা হয়েছে</span>`;
  }
  const toggleD = (n) => { visited.has(n) ? visited.delete(n) : visited.add(n); drawTravel(); };
  $("aMap").addEventListener("click", (e) => { const p = e.target.closest("path"); if (p) toggleD(MAP[+p.dataset.d].bn); });
  $("dChips").addEventListener("click", (e) => { const b = e.target.closest("[data-n]"); if (b) toggleD(b.dataset.n); });
  $("tSearch").addEventListener("input", drawTravel);
  $("tSave").onclick = async () => {
    const order = MAP.map((d) => d.bn), list = [...visited].sort((a, b) => order.indexOf(a) - order.indexOf(b));
    try { await setting("visited", list); settings.visited = list; toast("ভ্রমণের জেলা সংরক্ষণ হয়েছে ✓"); renderHome(); }
    catch (err) { toast("সংরক্ষণ হয়নি: " + err.message, 1); }
  };

  // ---- ছবি ----
  let photos = [];
  const absUrl = (p) => /^https?:/.test(p) ? p : p;
  function renderPhotos() { photos = [...(cfg("photos") || [])]; drawPhotos(); }
  function drawPhotos() {
    $("pGrid").innerHTML = photos.map((p, i) => `<div class="ph"><img src="${esc(absUrl(p))}" alt="" loading="lazy"><span class="n">${bn(i + 1)}</span>
      <div class="pa"><button data-p="left" data-i="${i}" aria-label="আগে">←</button><button class="del" data-p="del" data-i="${i}" aria-label="সরান">✕</button><button data-p="right" data-i="${i}" aria-label="পরে">→</button></div></div>`).join("")
      || '<div class="empty">কোনো ছবি নেই। উপরের বাটন দিয়ে ছবি আপলোড করুন।</div>';
  }
  $("pGrid").addEventListener("click", (e) => {
    const b = e.target.closest("[data-p]"); if (!b) return; const i = +b.dataset.i;
    if (b.dataset.p === "left" && i > 0) [photos[i - 1], photos[i]] = [photos[i], photos[i - 1]];
    else if (b.dataset.p === "right" && i < photos.length - 1) [photos[i + 1], photos[i]] = [photos[i], photos[i + 1]];
    else if (b.dataset.p === "del") { if (!b.classList.contains("sure")) { b.classList.add("sure"); b.textContent = "?"; return; } photos.splice(i, 1); }
    drawPhotos();
  });
  $("pUp").addEventListener("change", async () => {
    const files = [...$("pUp").files]; $("pUp").value = "";
    for (const [k, f] of files.entries()) {
      try { toast(`ছবি আপলোড হচ্ছে… (${bn(k + 1)}/${bn(files.length)})`); photos.push(await upload(f, 1200, true)); drawPhotos(); }
      catch (err) { toast("আপলোড হয়নি: " + err.message, 1); return; }
    }
    toast("আপলোড শেষ। এখন “সংরক্ষণ করুন” চাপুন।");
  });
  $("phSave").onclick = async () => {
    try { await setting("photos", photos); settings.photos = photos; toast("ছবির তালিকা সংরক্ষণ হয়েছে ✓"); renderHome(); }
    catch (err) { toast("সংরক্ষণ হয়নি: " + err.message, 1); }
  };

  // ছবি ছোট করে Supabase Storage এ তোলা; হিরোর ঝাপসা পটভূমির জন্য bg/ ফোল্ডারে ছোট ঝাপসা কপিও
  const loadImg = (file) => new Promise((ok, no) => { const u = URL.createObjectURL(file), im = new Image(); im.onload = () => ok(im); im.onerror = () => no(new Error("ছবি পড়া যায়নি")); im.src = u; });
  const toBlob = (c, q) => new Promise((ok) => c.toBlob(ok, "image/jpeg", q));
  function scaled(im, max) { const s = Math.min(1, max / Math.max(im.naturalWidth, im.naturalHeight)); const c = document.createElement("canvas"); c.width = Math.round(im.naturalWidth * s); c.height = Math.round(im.naturalHeight * s); c.getContext("2d").drawImage(im, 0, 0, c.width, c.height); return c; }
  async function put(path, blob) {
    const r = await fetch(`${URL0}/storage/v1/object/photos/${path}`, { method: "POST", headers: { apikey: KEY, Authorization: "Bearer " + await token(), "Content-Type": "image/jpeg" }, body: blob });
    if (!r.ok) { const j = await r.json().catch(() => ({})); throw new Error(j.message || j.error || r.status); }
  }
  async function upload(file, max, withBg) {
    const im = await loadImg(file);
    const name = `${Date.now().toString(36)}${Math.random().toString(36).slice(2, 6)}.jpg`;
    await put(name, await toBlob(scaled(im, max), .86));
    if (withBg) {
      const tiny = scaled(im, 36), c = document.createElement("canvas"); c.width = 360; c.height = Math.round(360 * tiny.height / tiny.width);
      const g = c.getContext("2d"); g.imageSmoothingQuality = "high"; g.drawImage(tiny, 0, 0, c.width, c.height);
      await put("bg/" + name, await toBlob(c, .7));
    }
    return `${URL0}/storage/v1/object/public/photos/${name}`;
  }

  // ---- শুরু ----
  if (!URL0 || !KEY) { showLogin(); $("lErr").textContent = "config.js এ Supabase এর তথ্য নেই।"; }
  else if (sess) start(); else showLogin();
}
