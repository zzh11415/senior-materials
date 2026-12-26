"""生态互链验收：资料详情侧栏 + 资料库侧栏。"""
import argparse, pathlib, sys
from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parents[1]

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--url", default="http://localhost:5173/")
    ap.add_argument("--out", default="shots/cross")
    args = ap.parse_args()
    out = ROOT / args.out
    out.mkdir(parents=True, exist_ok=True)

    with sync_playwright() as p:
        b = p.chromium.launch()
        pg = b.new_page(viewport={"width": 1440, "height": 900}, device_scale_factor=2)
        pg.context.add_cookies([{"name": "CX_SESSION", "value": "1", "url": args.url}])

        # 1) 资料详情：右侧 Ask 卡
        pg.goto(args.url.rstrip("/") + "/materials/1001", wait_until="networkidle")
        pg.wait_for_timeout(1200)
        geo = pg.evaluate("""() => {
          const side = document.querySelector('.cx-detail__side');
          const ask = [...document.querySelectorAll('.cx-side-card')].find(c => c.textContent.includes('没看明白'));
          const btn = ask?.querySelector('.cx-btn');
          return { cards: side ? side.querySelectorAll('.cx-side-card').length : 0,
                   ask: ask && [Math.round(ask.getBoundingClientRect().width), Math.round(ask.getBoundingClientRect().height)],
                   btnText: btn?.textContent.trim(),
                   overflow: document.documentElement.scrollWidth - document.documentElement.clientWidth };
        }""")
        print("DETAIL", geo)
        pg.evaluate("() => { const a=[...document.querySelectorAll('.cx-side-card')].find(c=>c.textContent.includes('没看明白')); a?.scrollIntoView({block:'center'}); }")
        pg.wait_for_timeout(600)
        pg.screenshot(path=str(out / "detail-ask.png"), clip={"x": 700, "y": 0, "width": 740, "height": 900})

        # 2) 点提问 -> 讨论区应带标题打开撰写框
        pg.locator(".cx-side-card", has_text="没看明白").locator(".cx-btn").click()
        pg.wait_for_timeout(1400)
        st = pg.evaluate("""() => ({
          url: location.pathname + location.search,
          modal: !!document.querySelector('.cx-modal, [role=dialog]'),
          titleVal: document.querySelector('.cx-modal input, [role=dialog] input')?.value ?? null,
        })""")
        print("ASK-JUMP", st)
        pg.screenshot(path=str(out / "ask-jump.png"), clip={"x": 0, "y": 0, "width": 1440, "height": 900})

        # 3) 资料库侧栏：没找到卡
        pg.goto(args.url.rstrip("/") + "/materials", wait_until="networkidle")
        pg.wait_for_timeout(1200)
        pg.evaluate("() => { const a=[...document.querySelectorAll('.cx-aside-card')].find(c=>c.textContent.includes('没找到')); a?.scrollIntoView({block:'center'}); }")
        pg.wait_for_timeout(600)
        m = pg.evaluate("""() => {
          const cards = [...document.querySelectorAll('.cx-aside .cx-aside-card')];
          return { count: cards.length, last: cards.at(-1)?.querySelector('h3')?.textContent.trim(),
                   overflow: document.documentElement.scrollWidth - document.documentElement.clientWidth };
        }""")
        print("LIB-ASIDE", m)
        pg.screenshot(path=str(out / "lib-aside.png"), full_page=True)
        b.close()

if __name__ == "__main__":
    sys.exit(main())
