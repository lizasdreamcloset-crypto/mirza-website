// "আমি ভোট দিয়েছি" ফ্রেম (#voter পেজ): ডিজাইন vote-frames.js-এ, চালু/বন্ধ অ্যাডমিন প্যানেল থেকে (SITE.frames)
{
  const EN = document.documentElement.lang === "en", L = (bn, en) => EN ? en : bn;
  const $ = (id) => document.getElementById(id), val = (id) => $(id).value.trim();
  const { fonts, view, readPhoto, adjuster, output } = window.FrameTools;
  const cfg = (window.SITE || {}).frames || {}, off = cfg.off || [];
  const list = cfg.vote === false ? [] : window.VOTE_FRAMES.filter((f) => !off.includes(f.id));

  if (list.length) {
    const canvas = $("vfCanvas"), pic = { im: null, v: view() };
    let frame = list[0], queued = 0;
    $("vfWard").innerHTML = `<option value="">${L("ওয়ার্ড নেই", "No ward")}</option>` + [..."১২৩৪৫৬৭৮৯"].map((x) => `<option value="${x}">${x}${L(" নং ওয়ার্ড", " (ward)")}</option>`).join("");
    const data = () => ({ photo: pic.im, view: pic.v, name: val("vfName"), note: val("vfNote"), area: [val("vfWard") && val("vfWard") + " নং ওয়ার্ড", val("vfArea")].filter(Boolean).join(", ") });
    const paint = (c, f, d) => { const g = c.getContext("2d"), k = c.width / 1080; g.setTransform(k, 0, 0, k, 0, 0); f.draw(g, d); };
    const draw = () => { queued = queued || requestAnimationFrame(() => { queued = 0; paint(canvas, frame, data()); }); };

    // পেজের কার্ডে সব চালু ডিজাইন
    const name = (f) => L(f.name, f.en);
    $("vfGrid").innerHTML = list.map((f) => `<button type="button" data-f="${f.id}"><canvas width="400" height="400" aria-hidden="true"></canvas>${name(f)}</button>`).join("");
    const thumbs = () => $("vfGrid").querySelectorAll("canvas").forEach((c, i) => paint(c, list[i], { ...data(), photo: null, name: "" }));
    thumbs(); fonts().then(thumbs);
    $("vfCard").hidden = false;

    const say = (m, bad) => { $("vfMsg").textContent = m; $("vfMsg").className = "status " + (bad ? "err" : ""); };
    const step = (done) => { $("vfEdit").hidden = done; $("vfDone").hidden = !done; $("vfDlg").scrollTop = 0; };
    $("vfPick").innerHTML = list.map((f) => `<button type="button" data-f="${f.id}">${name(f)}</button>`).join("");
    const pick = (id) => {
      frame = list.find((f) => f.id === id);
      $("vfPick").querySelectorAll("button").forEach((b) => b.setAttribute("aria-pressed", b.dataset.f === id)); draw();
    };
    $("vfPick").addEventListener("click", (e) => { const b = e.target.closest("button"); if (b) pick(b.dataset.f); });
    $("vfGrid").addEventListener("click", (e) => { const b = e.target.closest("button"); if (b) { step(false); pick(b.dataset.f); $("vfDlg").showModal(); } });

    $("vfPhoto").addEventListener("change", async () => {
      const file = $("vfPhoto").files[0]; if (!file) return;
      try { pic.im = await readPhoto(file); pic.v = view(); }
      catch { say(L("ছবিটি খোলা গেল না। JPG বা PNG ছবি দিন।", "Could not open that picture. Use a JPG or PNG."), true); return; }
      finally { $("vfPhoto").value = ""; }
      $("vfPhotoL").textContent = L("ছবি বদলান", "Change photo"); $("vfZoom").value = 1; $("vfAdjust").hidden = false; say(""); draw();
    });
    adjuster({ canvas, slider: $("vfZoom"), buttons: $("vfMove"), pic: () => pic, box: () => 740, draw });

    const render = output({ canvas, img: $("vfOut"), link: $("vfDl"), share: $("vfShare") });
    $("vfForm").addEventListener("input", (e) => { if (e.target.type !== "file") { say(""); draw(); } });
    $("vfForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      if (!pic.im) { say(L("আগে আপনার ছবি দিন।", "Add your photo first."), true); return; }
      await fonts(); paint(canvas, frame, data()); await render(); step(true);
    });
    $("vfBack").addEventListener("click", () => step(false));
    $("vfClose").addEventListener("click", () => $("vfDlg").close());
  }
}
