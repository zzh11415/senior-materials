"""上传页：填表 -> 提交 -> 等成功回执 -> 截图。"""
import argparse, pathlib, sys
from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parents[1]

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--url", default="http://localhost:5173/")
    ap.add_argument("--out", default="shots/upload")
    args = ap.parse_args()
    out = ROOT / args.out
    out.mkdir(parents=True, exist_ok=True)

    f = out / "数据结构期末复习笔记.pdf"
    f.write_bytes(b"%PDF-1.4\n" + b"0" * (1_240_000))

    with sync_playwright() as p:
        b = p.chromium.launch()
        pg = b.new_page(viewport={"width": 1440, "height": 900}, device_scale_factor=2)
        # 上传页有登录门：先塞 mock 会话 cookie（POST /api/login 就是设这个）
        pg.context.add_cookies([{"name": "CX_SESSION", "value": "1", "url": args.url}])
        pg.goto(args.url.rstrip("/") + "/upload", wait_until="networkidle")
        pg.wait_for_timeout(900)
        pg.screenshot(path=str(out / "form.png"), full_page=True)

        pg.set_input_files("input[type=file]", str(f))
        pg.wait_for_timeout(500)
        pg.screenshot(path=str(out / "form-file.png"), clip={"x": 0, "y": 0, "width": 1440, "height": 900})

        pg.click(".cx-form .cx-btn--primary, .cx-form button[type=submit]")
        pg.wait_for_selector(".cx-done", timeout=15000)
        pg.wait_for_timeout(1400)
        # 成功卡可能不在首屏：滚到它中间再拍
        pg.evaluate("() => document.querySelector('.cx-done')?.scrollIntoView({block:'center'})")
        pg.wait_for_timeout(700)
        geo = pg.evaluate("""() => {
          const c = document.querySelector('.cx-done');
          if (!c) return null;
          const r = c.getBoundingClientRect();
          const st = document.querySelector('.cx-done__stamp')?.getBoundingClientRect();
          const rec = document.querySelector('.cx-receipt')?.getBoundingClientRect();
          return { card:[Math.round(r.x),Math.round(r.y),Math.round(r.width),Math.round(r.height)],
                   stamp: st && [Math.round(st.x),Math.round(st.y),Math.round(st.width)],
                   receipt: rec && [Math.round(rec.width),Math.round(rec.height)],
                   rows: document.querySelectorAll('.cx-receipt__row').length,
                   overflow: document.documentElement.scrollWidth - document.documentElement.clientWidth };
        }""")
        print("GEO", geo)
        pg.screenshot(path=str(out / "done.png"), clip={"x": 0, "y": 0, "width": 1440, "height": 900})
        pg.screenshot(path=str(out / "done-full.png"), full_page=True)
        b.close()

if __name__ == "__main__":
    sys.exit(main())
