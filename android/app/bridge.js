// Added only in the Android app.
navigator.share = d => { DeepDown.share(d.text); return Promise.resolve(); };
{ let last = "", due = 0;
  const at = y => { for (let n = document.elementFromPoint(innerWidth / 2, y); n; n = n.parentElement) { const c = getComputedStyle(n).backgroundColor; if (c !== "transparent" && !/, 0\)$|\/ 0\)$/.test(c)) return c; } return "rgb(255, 255, 255)"; };
  const cv = document.createElement("canvas"); cv.width = cv.height = 1; const cx = cv.getContext("2d", { willReadFrequently: true });
  const hex = c => { cx.fillStyle = c; cx.fillRect(0, 0, 1, 1); const [r, g, b] = cx.getImageData(0, 0, 1, 1).data; return "#" + [r, g, b].map(v => v.toString(16).padStart(2, "0")).join(""); };
  const bars = () => { due = 0; const a = hex(at(1)), b = hex(at(innerHeight - 2)); if (a + b !== last) { last = a + b; DeepDown.bars(a, b); } };
  const soon = () => { if (!due) due = requestAnimationFrame(bars); };
  addEventListener("scroll", soon, { passive: true }); addEventListener("resize", soon);
  addEventListener("DOMContentLoaded", () => { new MutationObserver(soon).observe(document.body, { childList: true, subtree: true }); soon(); setTimeout(soon, 600); });
}
