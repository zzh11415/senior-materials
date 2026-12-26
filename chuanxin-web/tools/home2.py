"""首屏 + 分类 Bento + 索引轨 三处验收图"""
import sys, argparse
from pathlib import Path
from playwright.sync_api import sync_playwright

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--url", default="http://localhost:5173/")
    ap.add_argument("--out", required=True)
    a = ap.parse_args()
    out = Path(a.out); out.mkdir(parents=True, exist_ok=True)
    with sync_playwright() as p:
        b = p.chromium.launch()
        pg = b.new_page(viewport={"width":1440,"height":900}, device_scale_factor=2)
        pg.goto(a.url, wait_until="networkidle")
        pg.wait_for_timeout(2400)
        pg.screenshot(path=str(out/"home-first.png"))
        # 滚到分类区
        pg.eval_on_selector("#types", "el => el.scrollIntoView({block:'start'})")
        pg.wait_for_timeout(900)
        pg.eval_on_selector("#types", "el => el.scrollBy(0, -110)")
        pg.wait_for_timeout(600)
        pg.screenshot(path=str(out/"home-types.png"))
        # 索引轨：停在讨论区，看填充是否落在第 5 格
        pg.eval_on_selector("#discuss", "el => el.scrollIntoView({block:'center'})")
        pg.wait_for_timeout(1100)
        r = pg.eval_on_selector(".cx-rail", "el => { const b = el.getBoundingClientRect(); return {x:b.x, y:b.y, w:b.width, h:b.height}; }")
        pg.screenshot(path=str(out/"home-rail.png"), clip={"x":max(0,r["x"]-24), "y":max(0,r["y"]-30), "width":r["w"]+260, "height":r["h"]+60})
        # 几何复核
        geo = pg.evaluate("""() => {
          const g = s => { const e = document.querySelector(s); if(!e) return null; const r = e.getBoundingClientRect(); return {top: Math.round(r.top + scrollY), bottom: Math.round(r.bottom + scrollY), h: Math.round(r.height)}; };
          return { hero: g('.cx-hero'), band: g('.cx-band'), scale: g('#scale'), types: g('#types') };
        }""")
        print("GEO", geo)
        fill = pg.eval_on_selector(".cx-rail__fill", "el => el.getBoundingClientRect().height")
        print("RAIL fill height at #discuss:", round(fill, 1))
        b.close()

main()
