// ছবির ফ্রেম বানানোর সাধারণ অংশ (support-frame.js আর vote-frame.js দুটোই ব্যবহার করে)
window.FrameTools = (() => {
  const S = 1080;
  const fonts = () => Promise.all([500, 600, 700, 800].map((w) => document.fonts.load(`${w} 40px "Anek Bangla"`, "আমি সমর্থন করি ২"))).catch(() => {});
  const view = () => ({ z: 1, x: 0, y: 0 });

  // ফোনের ছবি পড়ে সর্বোচ্চ ১৬০০ পিক্সেলের canvas বানায়
  const readPhoto = (file) => new Promise((ok, fail) => {
    const im = new Image(), u = URL.createObjectURL(file);
    im.onload = () => {
      const k = Math.min(1, 1600 / Math.max(im.width, im.height)), c = document.createElement("canvas");
      c.width = Math.max(1, Math.round(im.width * k)); c.height = Math.max(1, Math.round(im.height * k));
      c.getContext("2d").drawImage(im, 0, 0, c.width, c.height); URL.revokeObjectURL(u); ok(c);
    };
    im.onerror = () => { URL.revokeObjectURL(u); fail(new Error("image")); };
    im.src = u;
  });

  // ছোট-বড় ও সরানো: স্লাইডার, বোতাম, আঙুলে টানা, দুই আঙুলে ছোট-বড়।
  // pic(): { im, v } যেটা এখন সরানো হচ্ছে; box(): ফ্রেমে সেই ছবির ঘরের মাপ
  const adjuster = ({ canvas, slider, buttons, pic, box, draw }) => {
    const zoom = (z) => { const v = pic().v; v.z = Math.max(0.5, Math.min(4, z)); slider.value = v.z; draw(); };
    slider.addEventListener("input", () => zoom(+slider.value));
    buttons.addEventListener("click", (e) => {
      const b = e.target.closest("button"); if (!b) return;
      const v = pic().v, m = b.dataset.m;
      if (m === "in") zoom(v.z * 1.1); else if (m === "out") zoom(v.z / 1.1);
      else if (m === "reset") { pic().v = view(); zoom(1); }
      else { v.x += { left: -0.04, right: 0.04 }[m] || 0; v.y += { up: -0.04, down: 0.04 }[m] || 0; draw(); }
    });
    const pts = new Map(), span = () => { const [a, b] = [...pts.values()]; return Math.hypot(a.x - b.x, a.y - b.y); };
    canvas.addEventListener("pointerdown", (e) => { if (!pic().im) return; pts.set(e.pointerId, { x: e.clientX, y: e.clientY }); canvas.setPointerCapture(e.pointerId); });
    canvas.addEventListener("pointermove", (e) => {
      const p = pts.get(e.pointerId); if (!p) return;
      const before = pts.size === 2 ? span() : 0, dx = e.clientX - p.x, dy = e.clientY - p.y;
      p.x = e.clientX; p.y = e.clientY;
      if (before) { zoom(pic().v.z * span() / before); return; }
      const px = box() * canvas.clientWidth / S, v = pic().v;
      v.x += dx / px; v.y += dy / px; draw();
    });
    for (const t of ["pointerup", "pointercancel"]) canvas.addEventListener(t, (e) => pts.delete(e.pointerId));
  };

  // তৈরি ছবি দেখানো, ডাউনলোড আর শেয়ার
  const output = ({ canvas, img, link, share }) => {
    let blob = null;
    const file = () => new File([blob], link.download, { type: "image/jpeg" });
    share.addEventListener("click", async () => { try { await navigator.share({ files: [file()], text: "https://www.mirzaalamin.info/#voter" }); } catch {} });
    return async () => {
      blob = await new Promise((r) => canvas.toBlob(r, "image/jpeg", 0.94));
      img.src = link.href = canvas.toDataURL("image/jpeg", 0.94);
      let can = false;
      try { can = !!(blob && navigator.canShare && navigator.canShare({ files: [file()] })); } catch {}
      share.hidden = !can;
    };
  };
  return { fonts, view, readPhoto, adjuster, output };
})();
