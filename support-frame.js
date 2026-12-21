// সমর্থনকারী ফ্রেম (#voter পেজের শুরুতে): সব লেখা, ছবি আর রং ব্যবহারকারী নিজে বসায়।
// ছবি ব্যবহারকারীর ফোনেই থাকে, কোথাও আপলোড হয় না।
{
  const EN = document.documentElement.lang === "en", L = (bn, en) => EN ? en : bn;
  const $ = (id) => document.getElementById(id);
  const S = 1080, UI = '"Anek Bangla","Hind Siliguri",sans-serif';
  // bg: পেছনের রং, hi: উজ্জ্বল, mid: মাঝারি, low: ফিতার ভাঁজ, on: ফিতার লেখা
  const COLORS = [
    { name: L("সোনালি", "Gold"), bg: "#0b0a09", glow: "201,169,106", hi: "#f0dcab", mid: "#b8924c", low: "#7d5f28", on: "#0b0a09" },
    { name: L("সবুজ", "Green"), bg: "#04251b", glow: "60,190,130", hi: "#f6e7b8", mid: "#d0a94f", low: "#86671f", on: "#04251b" },
    { name: L("লাল", "Red"), bg: "#3a070c", glow: "230,70,70", hi: "#ffe9c2", mid: "#dcae5a", low: "#8f6420", on: "#3a070c" },
    { name: L("নীল", "Blue"), bg: "#07173a", glow: "80,130,240", hi: "#ffffff", mid: "#b9c9ea", low: "#5d73a6", on: "#07173a" }
  ];
  const text = (g, t, x, y, weight, size, max, color) => {
    do { g.font = `${weight} ${size}px ${UI}`; size -= 1; } while (size > 14 && g.measureText(t).width > max);
    g.fillStyle = color; g.textAlign = "center"; g.textBaseline = "alphabetic";
    g.fillText(t, x, y + (size + 1) * 0.33); // y = লেখার মাঝখান
  };
  // v: { z: বড়-ছোট, x, y: সরানো } (বাক্সের মাপের অনুপাতে)
  const photo = (g, im, x, y, w, v, contain) => {
    const k = (contain ? w / Math.max(im.width, im.height) * 0.7 : w / Math.min(im.width, im.height)) * v.z;
    const dw = im.width * k, dh = im.height * k;
    const mx = Math.abs(dw - w) / 2 / w + 0.35, my = Math.abs(dh - w) / 2 / w + 0.35;
    v.x = Math.max(-mx, Math.min(mx, v.x)); v.y = Math.max(-my, Math.min(my, v.y));
    g.drawImage(im, x + (w - dw) / 2 + v.x * w, y + (w - dh) / 2 + v.y * w, dw, dh);
  };
  const person = (g, x, y, w) => {
    const cx = x + w / 2; g.fillStyle = "rgba(255,255,255,.3)";
    g.beginPath(); g.ellipse(cx, y + w * 0.37, w * 0.15, w * 0.185, 0, 0, 7); g.fill();
    g.beginPath(); g.ellipse(cx, y + w * 0.92, w * 0.35, w * 0.31, 0, 0, 7); g.fill();
  };
  const disc = (g, x, y, r, bg, draw) => {
    g.save(); g.beginPath(); g.arc(x, y, r, 0, 7); g.clip();
    g.fillStyle = bg; g.fillRect(x - r, y - r, r * 2, r * 2); draw(); g.restore();
  };
  // ফিতার উপরে বসানো নামফলক: "আমি" সোনালি, নিজের নাম সাদা
  const plate = (g, mine, C, ring) => {
    const gap = 14, me = "আমি", wide = (t, z) => { g.font = `700 ${z}px ${UI}`; return g.measureText(t).width; };
    let size = 56;
    while (mine && size > 42 && wide(me, size) + gap + wide(mine, size) > 350) size -= 1;
    const two = !!mine && wide(me, size) + gap + wide(mine, size) > 350; // লম্বা নাম আলাদা লাইনে
    if (two) { size = 50; while (size > 16 && wide(mine, size) > 396) size -= 1; }
    const a = wide(me, two ? 38 : size), b = mine ? wide(mine, size) : 0, row = two ? a : a + (mine ? gap + b : 0);
    const half = two ? Math.max(a / 2 + 58, b / 2 + 24) : row / 2 + 58, top = two ? 614 : 650, bot = 731, cut = 26, mid = two ? 646 : 692;
    g.beginPath(); g.moveTo(540 - half, bot); g.lineTo(540 - half, top + cut);
    g.quadraticCurveTo(540 - half + cut, top + cut, 540 - half + cut, top); g.lineTo(540 + half - cut, top);
    g.quadraticCurveTo(540 + half - cut, top + cut, 540 + half, top + cut); g.lineTo(540 + half, bot); g.closePath();
    g.fillStyle = C.bg; g.fill(); g.strokeStyle = ring; g.lineWidth = 5; g.stroke();
    g.fillStyle = C.mid;
    for (const s of [-1, 1]) { // দুই পাশে ছোট হীরা-নকশা
      const x = 540 + s * (row / 2 + 28);
      g.beginPath(); g.moveTo(x, mid - 9); g.lineTo(x + 9, mid); g.lineTo(x, mid + 9); g.lineTo(x - 9, mid); g.fill();
    }
    g.textAlign = "left"; g.textBaseline = "alphabetic";
    const put = (t, x, y, z, color) => { g.font = `700 ${z}px ${UI}`; g.fillStyle = color; g.fillText(t, x, y + z * 0.33); };
    put(me, 540 - row / 2, mid, two ? 38 : size, C.hi);
    if (mine) put(mine, two ? 540 - b / 2 : 540 - row / 2 + a + gap, two ? 694 : mid, size, "#fff");
  };
  // সব লেখা মাঝের গোল অংশের ভেতরে, যাতে ফেসবুকের গোল প্রোফাইল ছবিতে না কাটে
  const paint = (c, d) => {
    const g = c.getContext("2d"), C = d.color, k = c.width / S;
    g.setTransform(k, 0, 0, k, 0, 0);
    g.fillStyle = C.bg; g.fillRect(0, 0, S, S);
    const gl = g.createRadialGradient(540, 420, 200, 540, 420, 760);
    gl.addColorStop(0, `rgba(${C.glow},.36)`); gl.addColorStop(1, `rgba(${C.glow},0)`);
    g.fillStyle = gl; g.fillRect(0, 0, S, S);
    const cx = 540, cy = 424, r = 384;
    disc(g, cx, cy, r, "#38332b", () => {
      d.me.im ? photo(g, d.me.im, cx - r, cy - r, r * 2, d.me.v) : person(g, cx - r, cy - r, r * 2);
      const sh = g.createLinearGradient(0, 570, 0, 800);
      sh.addColorStop(0, "rgba(0,0,0,0)"); sh.addColorStop(1, "rgba(0,0,0,.85)");
      g.fillStyle = sh; g.fillRect(0, 570, S, 260);
    });
    const ring = g.createLinearGradient(150, 40, 930, 810);
    ring.addColorStop(0, C.hi); ring.addColorStop(0.5, C.mid); ring.addColorStop(1, C.hi);
    g.strokeStyle = ring; g.lineWidth = 14; g.beginPath(); g.arc(cx, cy, r, 0, 7); g.stroke();
    g.lineWidth = 2; g.beginPath(); g.arc(cx, cy, r + 18, 0, 7); g.stroke();
    const badge = (x, bg, draw) => { g.fillStyle = ring; g.beginPath(); g.arc(x, 606, 105, 0, 7); g.fill(); disc(g, x, 606, 96, bg, draw); };
    if (d.cand.im || d.demo) badge(196, "#5d5850", () => d.cand.im ? photo(g, d.cand.im, 100, 510, 192, d.cand.v) : person(g, 100, 510, 192));
    if (d.sym.im) badge(884, "#fff", () => photo(g, d.sym.im, 788, 510, 192, d.sym.v, true));
    else if (d.symbol || d.demo) badge(884, "#fff", () => {
      if (d.symbol) { text(g, "মার্কা", 884, 568, 500, 33, 140, "#333"); text(g, d.symbol, 884, 620, 800, 58, 168, "#111"); }
      else text(g, "মার্কা", 884, 606, 700, 48, 150, "#111");
    });
    g.save(); g.translate(0, -12); // ফিতা একটু উপরে, নিচের বড় লেখার জায়গা রাখতে
    g.fillStyle = C.low;
    for (const s of [-1, 1]) {
      g.beginPath(); g.moveTo(540 + s * 400, 752); g.lineTo(540 + s * 470, 752); g.lineTo(540 + s * 440, 808);
      g.lineTo(540 + s * 462, 862); g.lineTo(540 + s * 360, 862); g.fill();
    }
    const rb = g.createLinearGradient(130, 0, 950, 0);
    rb.addColorStop(0, C.mid); rb.addColorStop(0.5, C.hi); rb.addColorStop(1, C.mid);
    g.fillStyle = rb; g.fillRect(130, 730, 820, 116);
    plate(g, d.mine, C, ring);
    text(g, (d.name || "প্রার্থীর নাম") + "-কে", 540, 796, 800, 88, 780, C.on);
    g.restore();
    text(g, "সমর্থন করি", 540, 885, 800, 76, 640, C.hi);
    // ডান নিচের কোনায় ওয়েবসাইটের ঠিকানা (গোল প্রোফাইল ছবিতে কোনা কাটা পড়ে, পোস্টে পুরোটা দেখা যায়)
    g.font = `600 27px ${UI}`; g.textAlign = "right"; g.textBaseline = "alphabetic"; g.fillStyle = C.hi;
    g.fillText("www.mirzaalamin.info", S - 30, S - 30);
    const big = d.note ? 0 : 3; // নিচের লেখা না থাকলে বাকি দুই লাইন একটু বড়
    const lines = [[d.post, 600, 39 + big, "#fff"], [d.area, 500, 33 + big, C.hi], [d.note, 500, 27, C.hi]].filter((l) => l[0]);
    lines.forEach(([t, w, z, c], i) => text(g, t, 540, (d.note ? [953, 996, 1033] : [960, 1010])[i], w, z, [640, 500, 390][i], c));
  };

  // ---- অবস্থা ----
  const view = () => ({ z: 1, x: 0, y: 0 });
  const pics = { me: { im: null, v: view() }, cand: { im: null, v: view() }, sym: { im: null, v: view() } };
  let color = COLORS[0], target = "me", queued = 0, outUrl = "", outBlob = null;
  const val = (id) => $(id).value.trim();
  const data = () => {
    const p = $("sfPost").value === "other" ? val("sfOther") : $("sfPost").value + " পদপ্রার্থী", w = $("sfWard").value;
    return { ...pics, color, name: val("sfName"), mine: val("sfMine"), symbol: val("sfSymbol"), area: val("sfArea"), note: val("sfNote"),
      post: [w && w + " নং ওয়ার্ড", p].filter(Boolean).join(" · ") };
  };
  const canvas = $("sfCanvas");
  const draw = () => { queued = queued || requestAnimationFrame(() => { queued = 0; paint(canvas, data()); }); };
  const fonts = () => Promise.all([500, 600, 700, 800].map((w) => document.fonts.load(`${w} 40px "Anek Bangla"`, "আমি সমর্থন করি ২"))).catch(() => {});
  const teaser = () => paint($("sfTeaser"), { ...{ me: {}, cand: {}, sym: {} }, demo: true, color: COLORS[0], post: "চেয়ারম্যান পদপ্রার্থী", area: val("sfArea"), note: val("sfNote") });
  teaser(); fonts().then(() => { teaser(); draw(); });

  const say = (m, bad) => { $("sfMsg").textContent = m; $("sfMsg").className = "status " + (bad ? "err" : ""); };
  // চেয়ারম্যান: ওয়ার্ড লাগে না; মহিলা মেম্বার: ৩টি সংরক্ষিত আসন; মেম্বার: সব ওয়ার্ড; নিজে লিখলে ঐচ্ছিক
  const wards = () => {
    const p = $("sfPost").value, keep = $("sfWard").value;
    const list = p === "চেয়ারম্যান" ? [""] : p === "মহিলা মেম্বার" ? ["১, ২, ৩", "৪, ৫, ৬", "৭, ৮, ৯"] : [...(p === "other" ? [""] : []), ..."১২৩৪৫৬৭৮৯"];
    $("sfWard").innerHTML = list.map((x) => `<option value="${x}">${x ? x + L(" নং ওয়ার্ড", " (ward)") : L("ওয়ার্ড নেই", "No ward")}</option>`).join("");
    if (list.includes(keep)) $("sfWard").value = keep;
    $("sfWardBox").hidden = p === "চেয়ারম্যান";
    $("sfOtherBox").hidden = p !== "other";
  };
  wards();

  // ---- ছবি ----
  const pick = (t) => {
    target = t;
    document.querySelectorAll("#sfTabs button").forEach((b) => { b.setAttribute("aria-pressed", b.dataset.t === t); b.hidden = !pics[b.dataset.t].im; });
    $("sfTabs").hidden = Object.values(pics).filter((p) => p.im).length < 2;
    $("sfAdjust").hidden = !pics[t].im; $("sfZoom").value = pics[t].v.z;
  };
  const load = (key, file) => {
    if (!file) return;
    const im = new Image(), u = URL.createObjectURL(file);
    im.onload = () => {
      const k = Math.min(1, 1600 / Math.max(im.width, im.height)), c = document.createElement("canvas");
      c.width = Math.max(1, Math.round(im.width * k)); c.height = Math.max(1, Math.round(im.height * k));
      c.getContext("2d").drawImage(im, 0, 0, c.width, c.height); URL.revokeObjectURL(u);
      pics[key] = { im: c, v: view() }; document.querySelector(`[data-l=${key}]`).textContent = L("ছবি বদলান", "Change photo");
      say(""); pick(key); draw();
      if (key !== "me") $("sfAdjust").scrollIntoView({ block: "end" }); // সরানোর বোতামগুলো সামনে আনা
    };
    im.onerror = () => { URL.revokeObjectURL(u); say(L("ছবিটি খোলা গেল না। JPG বা PNG ছবি দিন।", "Could not open that picture. Use a JPG or PNG."), true); };
    im.src = u;
  };
  document.querySelectorAll("#sfDlg input[type=file]").forEach((i) => i.addEventListener("change", () => { load(i.dataset.k, i.files[0]); i.value = ""; }));
  $("sfTabs").addEventListener("click", (e) => { const b = e.target.closest("button"); if (b) pick(b.dataset.t); });
  const zoom = (z) => { const v = pics[target].v; v.z = Math.max(0.5, Math.min(4, z)); $("sfZoom").value = v.z; draw(); };
  $("sfZoom").addEventListener("input", () => zoom(+$("sfZoom").value));
  $("sfMove").addEventListener("click", (e) => {
    const b = e.target.closest("button"); if (!b) return;
    const v = pics[target].v, m = b.dataset.m;
    if (m === "in") zoom(v.z * 1.1); else if (m === "out") zoom(v.z / 1.1);
    else if (m === "reset") { pics[target].v = view(); zoom(1); }
    else { v.x += { left: -0.04, right: 0.04 }[m] || 0; v.y += { up: -0.04, down: 0.04 }[m] || 0; draw(); }
  });
  // আঙুলে টেনে সরানো, দুই আঙুলে ছোট-বড়
  const pts = new Map(), span = () => { const [a, b] = [...pts.values()]; return Math.hypot(a.x - b.x, a.y - b.y); };
  canvas.addEventListener("pointerdown", (e) => { if (!pics[target].im) return; pts.set(e.pointerId, { x: e.clientX, y: e.clientY }); canvas.setPointerCapture(e.pointerId); });
  canvas.addEventListener("pointermove", (e) => {
    const p = pts.get(e.pointerId); if (!p) return;
    const before = pts.size === 2 ? span() : 0, dx = e.clientX - p.x, dy = e.clientY - p.y;
    p.x = e.clientX; p.y = e.clientY;
    if (before) { zoom(pics[target].v.z * span() / before); return; }
    const box = (target === "me" ? 768 : 192) * canvas.clientWidth / S, v = pics[target].v;
    v.x += dx / box; v.y += dy / box; draw();
  });
  for (const t of ["pointerup", "pointercancel"]) canvas.addEventListener(t, (e) => pts.delete(e.pointerId));

  // ---- লেখা ও রং ----
  $("sfForm").addEventListener("input", (e) => { if (e.target.id === "sfPost") wards(); if (e.target.type !== "file") { say(""); draw(); } });
  $("sfForm").addEventListener("submit", (e) => { e.preventDefault(); make(); });
  $("sfColors").innerHTML = COLORS.map((c, i) => `<button type="button" data-c="${i}" aria-pressed="${!i}"><i style="background:linear-gradient(135deg,${c.bg} 50%,${c.mid} 50%)"></i>${c.name}</button>`).join("");
  $("sfColors").addEventListener("click", (e) => {
    const b = e.target.closest("button"); if (!b) return;
    color = COLORS[+b.dataset.c]; $("sfColors").querySelectorAll("button").forEach((x) => x.setAttribute("aria-pressed", x === b)); draw();
  });

  // ---- তৈরি, ডাউনলোড, শেয়ার ----
  const FILE = "somorthon-frame.jpg";
  const step = (done) => { $("sfEdit").hidden = done; $("sfDone").hidden = !done; $("sfDlg").scrollTop = 0; };
  async function make() {
    if (!pics.me.im) { say(L("আগে আপনার ছবি দিন।", "Add your photo first."), true); return; }
    if (!val("sfName")) { say(L("প্রার্থীর নাম লিখুন।", "Enter the candidate's name."), true); $("sfName").focus(); return; }
    await fonts(); paint(canvas, data());
    outBlob = await new Promise((r) => canvas.toBlob(r, "image/jpeg", 0.94));
    outUrl = canvas.toDataURL("image/jpeg", 0.94);
    $("sfOut").src = outUrl; $("sfDl").href = outUrl;
    let can = false;
    try { can = !!(outBlob && navigator.canShare && navigator.canShare({ files: [new File([outBlob], FILE, { type: "image/jpeg" })] })); } catch {}
    $("sfShare").hidden = !can; step(true);
  }
  $("sfShare").addEventListener("click", async () => {
    try { await navigator.share({ files: [new File([outBlob], FILE, { type: "image/jpeg" })], text: "https://www.mirzaalamin.info/#voter" }); } catch {}
  });
  $("sfBack").addEventListener("click", () => step(false));
  $("sfOpen").addEventListener("click", () => { step(false); pick(target); draw(); $("sfDlg").showModal(); });
  $("sfClose").addEventListener("click", () => $("sfDlg").close());
}
