"""拼贴几何体检：列位置、卡片尺寸、重叠、空白塌陷"""
import argparse
from pathlib import Path
from playwright.sync_api import sync_playwright

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--url", default="http://localhost:5173/")
    ap.add_argument("--out", default="shots/mos")
    a = ap.parse_args()
    out = Path(a.out); out.mkdir(parents=True, exist_ok=True)
    with sync_playwright() as p:
        b = p.chromium.launch()
        pg = b.new_page(viewport={"width":1440,"height":900}, device_scale_factor=2)
        pg.goto(a.url, wait_until="networkidle")
        pg.wait_for_timeout(2600)
        info = pg.evaluate("""() => {
          const mos = document.querySelector('.cx-mos');
          if (!mos) return {error: 'no .cx-mos'};
          const mr = mos.getBoundingClientRect();
          const cols = [...mos.querySelectorAll('.cx-mos__col')].map(c => {
            const r = c.getBoundingClientRect();
            return {x: Math.round(r.x), y: Math.round(r.y), w: Math.round(r.width), h: Math.round(r.height)};
          });
          const cards = [...mos.querySelectorAll('.cx-mc')].map(c => {
            const r = c.getBoundingClientRect();
            const cls = [...c.classList].find(k => k.startsWith('cx-mc--')) || '?';
            return {cls, x: Math.round(r.x), y: Math.round(r.y), w: Math.round(r.width), h: Math.round(r.height),
                    txt: (c.querySelector('.cx-mc__h, .cx-mc__pname, .cx-mc__ltext b')?.textContent || '').trim().slice(0,14)};
          });
          const hero = document.querySelector('.cx-hero').getBoundingClientRect();
          // 重叠检测：任意两卡片矩形相交
          const ov = [];
          for (let i=0;i<cards.length;i++) for (let j=i+1;j<cards.length;j++) {
            const A=cards[i], B=cards[j];
            const ix = Math.max(0, Math.min(A.x+A.w, B.x+B.w) - Math.max(A.x, B.x));
            const iy = Math.max(0, Math.min(A.y+A.h, B.y+B.h) - Math.max(A.y, B.y));
            if (ix > 2 && iy > 2) ov.push([A.cls, B.cls, ix, iy]);
          }
          return {mos:{w:Math.round(mr.width), h:Math.round(mr.height), x:Math.round(mr.x)},
                  heroH: Math.round(hero.height), cols, cards, overlaps: ov};
        }""")
        print("MOS", info.get("mos"), "heroH", info.get("heroH"))
        print("COLS")
        for c in info["cols"]:
            print("  ", c)
        print("CARDS")
        for c in info["cards"]:
            print("  ", c)
        print("OVERLAPS", info["overlaps"])
        # 截两张：整幅拼贴 + 首屏
        pg.screenshot(path=str(out/"first.png"))
        box = pg.evaluate("""() => { const m=document.querySelector('.cx-mos'); const r=m.getBoundingClientRect();
          return {x: Math.max(0,r.x), y: Math.max(0,r.y + window.scrollY), width: r.width, height: r.height}; }""")
        pg.evaluate("window.scrollTo(0, document.querySelector('.cx-mos').getBoundingClientRect().top + window.scrollY - 20)")
        pg.wait_for_timeout(1200)
        pg.screenshot(path=str(out/"mosaic.png"))
        b.close()

main()
