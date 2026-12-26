#!/usr/bin/env python3
"""传薪 · 真实截图捕获（设计评审用）
用法: python tools/shoot.py --url http://localhost:5175 --out evidence/before --scroll 0 700 1400 2100
"""
import argparse
import json
from pathlib import Path

from playwright.sync_api import sync_playwright

ap = argparse.ArgumentParser()
ap.add_argument("--url", default="http://localhost:5175")
ap.add_argument("--out", required=True, type=Path)
ap.add_argument("--path", dest="route", default="/")
ap.add_argument("--scroll", type=int, nargs="*", default=[0])
ap.add_argument("--full", action="store_true", help="同时输出整页长图")
ap.add_argument("--login", action="store_true", help="先走一次 mock 登录")
a = ap.parse_args()
a.out.mkdir(parents=True, exist_ok=True)

errors = []
with sync_playwright() as p:
    b = p.chromium.launch()
    for name, w, h in (("desktop", 1280, 800), ("mobile", 390, 844)):
        pg = b.new_page(viewport={"width": w, "height": h}, device_scale_factor=1)
        pg.on("pageerror", lambda e, n=name: errors.append(f"{n}: {e}"))
        pg.on(
            "console",
            lambda m, n=name: errors.append(f"{n} console.{m.type}: {m.text}") if m.type == "error" else None,
        )
        if a.login:
            pg.goto(a.url + "/api/login", wait_until="domcontentloaded")
            pg.request.post(a.url + "/api/login", data="username=a&password=b")
        pg.goto(a.url + a.route, wait_until="networkidle")
        pg.evaluate("document.fonts.ready")
        pg.wait_for_timeout(1700)  # 700ms 会截到进场动画中途（mask-line 900ms / CxReveal 1.1s），整屏字都是糊的
        over = pg.evaluate("document.documentElement.scrollWidth - innerWidth")
        for s in a.scroll:
            pg.evaluate(f"window.scrollTo(0, {s})")
            pg.wait_for_timeout(900)
            pg.screenshot(path=str(a.out / f"{name}-s{s}.png"))
        if a.full:
            pg.screenshot(path=str(a.out / f"{name}-full.png"), full_page=True)
        print(f"{name}: overflow={over}px  shots={len(a.scroll)}")
        pg.close()
    b.close()

(a.out / "capture.json").write_text(
    json.dumps({"url": a.url, "route": a.route, "login": a.login, "page_errors": errors}, ensure_ascii=False, indent=2)
)
print("PAGE ERRORS:", errors if errors else "none")
