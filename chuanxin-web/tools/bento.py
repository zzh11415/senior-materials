import argparse
from playwright.sync_api import sync_playwright

ap = argparse.ArgumentParser()
ap.add_argument("--url", default="http://localhost:5173/")
a = ap.parse_args()
with sync_playwright() as p:
    b = p.chromium.launch()
    pg = b.new_page(viewport={"width":1440,"height":900})
    pg.goto(a.url, wait_until="networkidle")
    pg.wait_for_timeout(2500)
    rows = pg.evaluate("""() => [...document.querySelectorAll('.cx-bento__cell')].map(c => {
      const r = c.getBoundingClientRect();
      const f = c.querySelector('.cx-bento__foot').getBoundingClientRect();
      const d = c.querySelector('.cx-bento__desc').getBoundingClientRect();
      const n = c.querySelector('.cx-bento__num').getBoundingClientRect();
      const bar = c.querySelector('.cx-bento__share i').getBoundingClientRect();
      const tr = c.querySelector('.cx-bento__share').getBoundingClientRect();
      return {
        name: c.querySelector('.cx-bento__name').textContent.trim(),
        num: c.querySelector('.cx-bento__num').textContent.trim(),
        pct: c.querySelector('.cx-bento__pct').textContent.trim(),
        h: Math.round(r.height),
        numSize: Math.round(n.height),
        gapDescToFoot: Math.round(f.top - d.bottom),
        bar: Math.round(bar.width), track: Math.round(tr.width),
        barRatio: +(bar.width / tr.width).toFixed(3),
      };
    })""")
    for x in rows: print(x)
    b.close()
