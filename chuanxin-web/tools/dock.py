#!/usr/bin/env python3
"""按主题 × 位置截图，并单独裁出左下角小薪与首屏卡叠的 hover / active 态（设计评审用）"""
import sys
from pathlib import Path

from playwright.sync_api import sync_playwright

BASE = "http://localhost:5173/"
OUT = Path(sys.argv[1])
OUT.mkdir(parents=True, exist_ok=True)

SPOTS = [("hero", 0), ("scale", 1050), ("how", 2600)]

with sync_playwright() as p:
    b = p.chromium.launch()
    for theme in ("light", "dark"):
        pg = b.new_page(viewport={"width": 1280, "height": 800}, device_scale_factor=2)
        pg.goto(BASE, wait_until="networkidle")
        pg.evaluate(f"localStorage.setItem('cx-theme', {theme!r}); location.reload()")
        pg.wait_for_load_state("networkidle")
        pg.wait_for_timeout(1800)
        pg.evaluate("document.querySelectorAll('.cx-mascot').forEach(n => n.style.animation='none')")
        for name, y in SPOTS:
            pg.evaluate(f"window.scrollTo(0, {y})")
            pg.wait_for_timeout(1100)
            pg.screenshot(path=str(OUT / f"{theme}-{name}.png"))
            pg.screenshot(path=str(OUT / f"{theme}-{name}-dock.png"), clip={"x": 0, "y": 520, "width": 460, "height": 280})
            # 悬停小薪：说明条应当抬起来、描边转蓝
            pg.mouse.move(70, 700)
            pg.wait_for_timeout(500)
            pg.screenshot(path=str(OUT / f"{theme}-{name}-dock-hover.png"), clip={"x": 0, "y": 520, "width": 460, "height": 280})
        # 首屏卡叠：hover 抬起 / 按住压下的两段手感
        pg.evaluate("window.scrollTo(0, 0)")
        pg.wait_for_timeout(900)
        pg.mouse.move(1010, 330)
        pg.wait_for_timeout(600)
        pg.screenshot(path=str(OUT / f"{theme}-visual-hover.png"), clip={"x": 620, "y": 90, "width": 660, "height": 470})
        pg.mouse.down()
        pg.wait_for_timeout(300)
        pg.screenshot(path=str(OUT / f"{theme}-visual-press.png"), clip={"x": 620, "y": 90, "width": 660, "height": 470})
        pg.mouse.up()
        pg.close()
    b.close()
print("ok")
