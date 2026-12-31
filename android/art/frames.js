// "আমি ভোট দিয়েছি" ফ্রেম: ওয়েবসাইটের vote-frames.js থেকে অ্যাপের জন্য স্বচ্ছ ছবি বানায়।
// ছবির জায়গা ফাঁকা থাকে, নাম আর এলাকা অ্যাপ নিজে লেখে (Frames.kt)।
// চালানো: node android/art/frames.js <আউটপুট ফোল্ডার>  (playwright লাগে)
const fs = require("fs"), path = require("path"), { chromium } = require("playwright");
const root = path.join(__dirname, "../.."), out = process.argv[2], font = (f) => "data:font/ttf;base64," + fs.readFileSync(path.join(root, "android/app/src/main/res/font", f)).toString("base64");
(async () => {
  const src = fs.readFileSync(path.join(root, "vote-frames.js"), "utf8");
  const hook = "  function fillPhoto(g, d, x, y, w, h, a, b) {\n";
  if (!src.includes(hook)) throw new Error("fillPhoto বদলে গেছে");
  const js = src.replace(hook, hook + '    if (d.hole) { g.globalCompositeOperation = "destination-out"; g.fillStyle = "#000"; g.fillRect(x, y, w, h); g.globalCompositeOperation = "source-over"; return; }\n');
  const b = await chromium.launch(), p = await b.newPage();
  await p.setContent(`<style>@font-face{font-family:"Anek Bangla";src:url(${font("anek_medium.ttf")});font-weight:500}@font-face{font-family:"Anek Bangla";src:url(${font("anek_bold.ttf")});font-weight:600 800}</style>`);
  await p.addScriptTag({ content: js });
  const made = await p.evaluate(async () => {
    await Promise.all([500, 700, 800].map((w) => document.fonts.load(`${w} 40px "Anek Bangla"`, "আমি")));
    const draw = (f, size, d) => { const c = document.createElement("canvas"); c.width = c.height = size; const g = c.getContext("2d"); g.setTransform(size / 1080, 0, 0, size / 1080, 0, 0); f.draw(g, { photo: null, view: { z: 1, x: 0, y: 0 }, name: "", area: "", ...d }); return c.toDataURL("image/webp", 0.9); };
    return VOTE_FRAMES.map((f) => [f.id, draw(f, 1080, { note: "", hole: true }), draw(f, 320, { note: "আমার ভোট, আমার অধিকার", area: "১২ নং চান্দ্রা ইউনিয়ন" })]);
  });
  for (const [id, big, small] of made) for (const [n, u] of [["vf_" + id, big], ["vt_" + id, small]]) fs.writeFileSync(path.join(out, n + ".webp"), Buffer.from(u.split(",")[1], "base64"));
  await b.close();
})();
