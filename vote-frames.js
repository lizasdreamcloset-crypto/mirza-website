// "আমি ভোট দিয়েছি" ফ্রেম: ১০৮০×১০৮০, মূল লেখা মাঝের গোল অংশের ভেতরে। সাইট আর অ্যাডমিন প্যানেল দুটোই এটি ব্যবহার করে।
{
  const S = 1080, UI = '"Anek Bangla","Hind Siliguri",sans-serif', SITE_URL = "www.mirzaalamin.info", MAIN = "আমি ভোট দিয়েছি";

  function text(g, t, x, y, weight, size, max, color, align = "center") {
    do { g.font = `${weight} ${size}px ${UI}`; size -= 1; } while (size > 14 && g.measureText(t).width > max);
    g.fillStyle = color; g.textAlign = align; g.textBaseline = "alphabetic"; g.fillText(t, x, y + (size + 1) * 0.33);
  }
  // v.x, v.y: বাক্সের মাপের অনুপাতে সরানো
  function photo(g, d, x, y, w, h, a, b) {
    g.save(); g.beginPath(); g.rect(x, y, w, h); g.clip(); fillPhoto(g, d, x, y, w, h, a, b); g.restore();
  }
  function fillPhoto(g, d, x, y, w, h, a, b) {
    g.fillStyle = b; g.fillRect(x, y, w, h);
    if (!d.photo) {
      const gr = g.createLinearGradient(0, y, 0, y + h); gr.addColorStop(0, a); gr.addColorStop(1, b); g.fillStyle = gr; g.fillRect(x, y, w, h);
      const u = Math.min(w, h), cx = x + w / 2; g.fillStyle = "rgba(255,255,255,.42)";
      g.beginPath(); g.ellipse(cx, y + h * 0.36, u * 0.155, u * 0.19, 0, 0, 7); g.fill();
      g.beginPath(); g.ellipse(cx, y + h * 0.36 + u * 0.55, u * 0.35, u * 0.31, 0, 0, 7); g.fill(); return;
    }
    const im = d.photo, v = d.view, k = Math.max(w / im.width, h / im.height) * v.z, dw = im.width * k, dh = im.height * k;
    const mx = Math.abs(dw - w) / 2 / w + 0.35, my = Math.abs(dh - h) / 2 / h + 0.35;
    v.x = Math.max(-mx, Math.min(mx, v.x)); v.y = Math.max(-my, Math.min(my, v.y));
    g.drawImage(im, x + (w - dw) / 2 + v.x * w, y + (h - dh) / 2 + v.y * h, dw, dh);
  }
  function inCircle(g, x, y, r, draw) { g.save(); g.beginPath(); g.arc(x, y, r, 0, 7); g.clip(); draw(); g.restore(); }
  function dot(g, x, y, r, c) { g.fillStyle = c; g.beginPath(); g.arc(x, y, r, 0, 7); g.fill(); }
  function tick(g, x, y, r, c, w = 0.24) {
    g.strokeStyle = c; g.lineWidth = r * w; g.lineCap = g.lineJoin = "round";
    g.beginPath(); g.moveTo(x - r * 0.48, y + r * 0.04); g.lineTo(x - r * 0.12, y + r * 0.4); g.lineTo(x + r * 0.52, y - r * 0.36); g.stroke();
    g.lineCap = "butt"; g.lineJoin = "miter";
  }
  function star(g, x, y, r, c) {
    g.fillStyle = c; g.beginPath();
    for (let i = 0; i < 10; i++) { const a = -Math.PI / 2 + i * Math.PI / 5, q = i % 2 ? r * 0.42 : r; g.lineTo(x + Math.cos(a) * q, y + Math.sin(a) * q); }
    g.fill();
  }
  function url(g, c, right = S - 30) { g.font = `600 27px ${UI}`; g.textAlign = "right"; g.textBaseline = "alphabetic"; g.fillStyle = c; g.fillText(SITE_URL, right, S - 30); }
  function grad(g, x0, y0, x1, y1, ...cs) { const q = g.createLinearGradient(x0, y0, x1, y1); cs.forEach((c, i) => q.addColorStop(i / (cs.length - 1), c)); return q; }

  window.VOTE_FRAMES = [
    { id: "gold", name: "সোনালি", en: "Gold", draw(g, d) {
      g.fillStyle = "#0b0a09"; g.fillRect(0, 0, S, S);
      const gl = g.createRadialGradient(540, 420, 200, 540, 420, 760); gl.addColorStop(0, "rgba(201,169,106,.36)"); gl.addColorStop(1, "rgba(201,169,106,0)");
      g.fillStyle = gl; g.fillRect(0, 0, S, S);
      const ring = grad(g, 150, 40, 930, 810, "#f0dcab", "#a07c3a", "#f0dcab");
      inCircle(g, 540, 424, 384, () => photo(g, d, 156, 40, 768, 768, "#5b5040", "#2b251c"));
      g.strokeStyle = ring; g.lineWidth = 14; g.beginPath(); g.arc(540, 424, 384, 0, 7); g.stroke();
      g.lineWidth = 2; g.beginPath(); g.arc(540, 424, 402, 0, 7); g.stroke();
      g.fillStyle = "#7d5f28";
      for (const s of [-1, 1]) { g.beginPath(); g.moveTo(540 + s * 400, 734); g.lineTo(540 + s * 470, 734); g.lineTo(540 + s * 440, 796); g.lineTo(540 + s * 462, 858); g.lineTo(540 + s * 360, 858); g.fill(); }
      g.fillStyle = grad(g, 130, 0, 950, 0, "#b8924c", "#f0dcab", "#b8924c"); g.fillRect(130, 706, 820, 136);
      text(g, MAIN, 540, 780, 800, 106, 770, "#0b0a09");
      dot(g, 860, 596, 92, ring); dot(g, 860, 596, 82, "#12663f"); tick(g, 860, 596, 82, "#fff");
      text(g, d.name || d.note, 540, 908, 700, 64, 640, "#fff");
      text(g, d.area, 540, 978, 500, 37, 540, "#f0dcab"); url(g, "#f0dcab");
    } },
    { id: "flag", name: "লাল-সবুজ", en: "Red and green", draw(g, d) {
      photo(g, d, 0, 0, S, 780, "#cfe0d6", "#6f9484");
      const hill = (y, c) => { g.fillStyle = c; g.beginPath(); g.moveTo(0, y + 70); g.quadraticCurveTo(400, y - 100, S, y); g.lineTo(S, S); g.lineTo(0, S); g.fill(); };
      hill(662, "#fff"); hill(676, "#005a41");
      dot(g, 238, 748, 152, "#fff"); dot(g, 238, 748, 138, "#d3202f"); tick(g, 238, 748, 138, "#fff");
      text(g, "আমি", 418, 726, 700, 62, 300, "#fff", "left");
      text(g, "ভোট দিয়েছি", 418, 826, 800, 116, 560, "#ffe27a", "left");
      text(g, d.name || d.note, 540, 938, 700, 56, 650, "#fff");
      text(g, d.area, 540, 1000, 500, 36, 500, "#c9ecdd"); url(g, "#c9ecdd");
    } },
    { id: "ink", name: "কালির আঙুল", en: "Inked finger", draw(g, d) {
      g.fillStyle = grad(g, 0, 0, 0, S, "#6a3fd0", "#33137d"); g.fillRect(0, 0, S, S);
      dot(g, 580, 392, 384, "#ffd23f"); inCircle(g, 580, 392, 366, () => photo(g, d, 214, 26, 732, 732, "#b9a4ee", "#7c5fc9"));
      g.fillStyle = "#33137d"; g.beginPath(); g.moveTo(0, 730); g.quadraticCurveTo(540, 620, S, 730); g.lineTo(S, S); g.lineTo(0, S); g.fill();
      // ভোটের কালি লাগানো আঙুল
      g.save(); g.translate(214, 560); g.rotate(-0.1);
      g.fillStyle = "#fff"; g.beginPath(); g.moveTo(-86, 620); g.lineTo(-86, 0); g.arc(0, 0, 86, Math.PI, 0); g.lineTo(86, 620); g.fill();
      g.fillStyle = grad(g, -74, 0, 74, 0, "#b9764a", "#e2a573", "#c98557"); g.beginPath(); g.moveTo(-74, 620); g.lineTo(-74, 0); g.arc(0, 0, 74, Math.PI, 0); g.lineTo(74, 620); g.fill();
      g.strokeStyle = "rgba(110,60,30,.45)"; g.lineWidth = 5;
      for (const y of [168, 184, 202]) { g.beginPath(); g.moveTo(-42, y); g.quadraticCurveTo(0, y + 14, 42, y); g.stroke(); }
      g.fillStyle = "#f6cfae"; g.beginPath(); g.moveTo(-44, 66); g.lineTo(-44, -8); g.arc(0, -8, 44, Math.PI, 0); g.lineTo(44, 66); g.quadraticCurveTo(0, 96, -44, 66); g.fill();
      g.fillStyle = "#24106b"; g.beginPath(); g.moveTo(-17, -46); g.bezierCurveTo(4, -62, 24, -38, 20, 0); g.bezierCurveTo(28, 40, 22, 92, 6, 118); g.bezierCurveTo(-16, 128, -24, 84, -18, 46); g.bezierCurveTo(-26, 12, -28, -28, -17, -46); g.fill();
      g.restore();
      text(g, "আমি", 640, 728, 700, 58, 300, "#fff");
      text(g, "ভোট দিয়েছি", 640, 832, 800, 120, 590, "#ffd23f");
      text(g, d.name || d.note, 620, 938, 700, 54, 500, "#fff");
      text(g, d.area, 600, 1000, 500, 35, 400, "#d9ccff"); url(g, "#d9ccff");
    } },
    { id: "seal", name: "ব্যালটের সিল", en: "Ballot seal", draw(g, d) {
      g.fillStyle = "#f3ecd9"; g.fillRect(0, 0, S, S);
      g.strokeStyle = "#ded2b4"; g.lineWidth = 3; for (let y = 60; y < S; y += 90) { g.beginPath(); g.moveTo(0, y); g.lineTo(S, y); g.stroke(); }
      g.save(); g.translate(540, 396); g.rotate(-0.045);
      g.shadowColor = "rgba(60,40,10,.35)"; g.shadowBlur = 36 * g.getTransform().a; g.shadowOffsetY = 14 * g.getTransform().a;
      g.fillStyle = "#fff"; g.fillRect(-350, -312, 700, 650); g.shadowColor = "transparent";
      g.beginPath(); g.rect(-326, -288, 652, 602); g.clip(); photo(g, d, -326, -288, 652, 602, "#c8d3cd", "#8fa39a"); g.restore();
      // রাবার স্ট্যাম্প
      const c = document.createElement("canvas"); c.width = c.height = 420; const q = c.getContext("2d"), R = "#c8102e"; q.translate(210, 210);
      dot(q, 0, 0, 192, "rgba(255,255,255,.86)"); q.strokeStyle = R; q.lineWidth = 14; q.beginPath(); q.arc(0, 0, 186, 0, 7); q.stroke(); q.lineWidth = 5; q.beginPath(); q.arc(0, 0, 164, 0, 7); q.stroke();
      tick(q, 0, -56, 96, R, 0.26); q.fillStyle = R; q.fillRect(-176, 22, 352, 78); text(q, "গর্বিত ভোটার", 0, 62, 800, 60, 300, "#fff"); for (const x of [-46, 0, 46]) star(q, x, 130, x ? 13 : 17, R);
      q.globalCompositeOperation = "destination-out"; let n = 7;
      for (let i = 0; i < 420; i++) { n = (n * 16807) % 2147483647; const a = n % 6283 / 1000; n = (n * 16807) % 2147483647; dot(q, Math.cos(a) * (n % 195), Math.sin(a) * (n % 195), 0.8 + n % 3 * 0.7, "rgba(0,0,0,.8)"); }
      g.save(); g.translate(806, 584); g.rotate(-0.22); g.drawImage(c, -200, -200, 400, 400); g.restore();
      text(g, MAIN, 540, 850, 800, 110, 830, "#0b4a36");
      text(g, d.name || d.note, 540, 938, 700, 56, 620, "#c8102e"); text(g, d.area, 540, 1000, 600, 36, 470, "#3b352a"); url(g, "#3b352a");
    } },
    { id: "rosette", name: "ভোটার ব্যাজ", en: "Voter badge", draw(g, d) {
      g.fillStyle = "#ffefc4"; g.fillRect(0, 0, S, S);
      g.fillStyle = "#ffe19a"; for (let i = 0; i < 24; i += 2) { const a = i * Math.PI / 12; g.beginPath(); g.moveTo(540, 430); g.arc(540, 430, 1100, a, a + Math.PI / 12); g.fill(); }
      const N = 28; for (let i = 0; i < N; i++) { if (i > 4 && i < 10) continue; const a = i * 2 * Math.PI / N; dot(g, 540 + Math.cos(a) * 366, 430 + Math.sin(a) * 366, 48, i % 2 ? "#d3202f" : "#00694c"); }
      dot(g, 540, 430, 366, "#00694c"); dot(g, 540, 430, 346, "#fff"); dot(g, 540, 430, 332, "#d3202f");
      inCircle(g, 540, 430, 322, () => photo(g, d, 218, 108, 644, 644, "#9cc4b4", "#4f8a74"));
      g.fillStyle = "#8c0f1b"; for (const s of [-1, 1]) { g.beginPath(); g.moveTo(540 + s * 380, 744); g.lineTo(540 + s * 476, 744); g.lineTo(540 + s * 444, 806); g.lineTo(540 + s * 466, 868); g.lineTo(540 + s * 340, 868); g.fill(); }
      g.fillStyle = "#d3202f"; g.beginPath(); g.moveTo(126, 724); g.quadraticCurveTo(540, 676, 954, 724); g.lineTo(954, 852); g.quadraticCurveTo(540, 804, 126, 852); g.fill();
      text(g, MAIN, 540, 768, 800, 108, 760, "#fff");
      text(g, d.name || d.note, 540, 912, 800, 62, 650, "#00513a"); text(g, d.area, 540, 982, 600, 37, 520, "#8c0f1b"); url(g, "#00513a");
    } },
    { id: "box", name: "ব্যালট বাক্স", en: "Ballot box", draw(g, d) {
      g.fillStyle = grad(g, 0, 0, 0, 760, "#0a63b8", "#3aa0ea"); g.fillRect(0, 0, S, S);
      g.fillStyle = "rgba(255,255,255,.09)"; for (let i = 0; i < 20; i += 2) { const a = Math.PI + i * Math.PI / 20; g.beginPath(); g.moveTo(540, 690); g.arc(540, 690, 1200, a, a + Math.PI / 20); g.fill(); }
      g.fillStyle = "#c3dcf1"; g.beginPath(); g.moveTo(170, 626); g.lineTo(910, 626); g.lineTo(1000, 724); g.lineTo(80, 724); g.fill();
      g.fillStyle = "#0b2f55"; g.fillRect(212, 660, 656, 26);
      g.fillStyle = "#fff"; g.fillRect(238, 52, 604, 622); photo(g, d, 260, 74, 560, 600, "#c5d6e6", "#7f9db9");
      g.fillStyle = grad(g, 0, 600, 0, 674, "rgba(5,25,50,0)", "rgba(5,25,50,.5)"); g.fillRect(238, 600, 604, 74);
      g.fillStyle = "#c3dcf1"; g.fillRect(150, 674, 780, 12); g.fillStyle = "#0b2f55"; g.fillRect(212, 674, 656, 8);
      g.fillStyle = "#f4f9fe"; g.fillRect(80, 724, 920, 356); g.fillStyle = "#e4572e"; g.fillRect(80, 724, 920, 14);
      dot(g, 806, 170, 84, "#fff"); dot(g, 806, 170, 74, "#1c9a55"); tick(g, 806, 170, 74, "#fff");
      text(g, MAIN, 540, 814, 800, 118, 820, "#0a3d73"); text(g, d.name || d.note, 540, 915, 700, 58, 660, "#d43d14"); text(g, d.area, 540, 982, 600, 37, 520, "#0a3d73"); url(g, "#0a3d73", 976);
    } },
  ];
}
