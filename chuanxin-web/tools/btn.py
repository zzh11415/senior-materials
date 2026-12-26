#!/usr/bin/env python3
"""带图标的按钮：悬停/按住时图标的微位移特写（评审用）
用法: python tools/btn.py --url http://localhost:5173 --out evidence/btn
"""
import argparse
from pathlib import Path

from playwright.sync_api import FloatRect, sync_playwright

ap = argparse.ArgumentParser()
ap.add_argument("--url", default="http://localhost:5173")
ap.add_argument("--out", required=True, type=Path)
a = ap.parse_args()
a.out.mkdir(parents=True, exist_ok=True)

# (标签, 路由, 选择器) —— 每个都挑一个"带图标"的元素
TARGETS = [
    ("hero-primary", "/", ".cx-hero__cta .cx-btn--primary"),
    ("bento-go", "/", ".cx-bento__lead"),
    ("pager-next", "/materials", ".cx-pager__btn.is-next"),
    ("pager-prev", "/materials", ".cx-pager__btn.is-prev"),
]


def clip_around(box: FloatRect, vw: int = 1280, pad: int = 24) -> FloatRect:
    x = max(0.0, box["x"] - pad)
    y = max(0.0, box["y"] - pad)
    return FloatRect(
        x=x,
        y=y,
        width=min(float(vw) - x, box["width"] + pad * 2),
        height=box["height"] + pad * 2,
    )


with sync_playwright() as p:
    b = p.chromium.launch()
    pg = b.new_page(viewport={"width": 1280, "height": 800}, device_scale_factor=2)
    for label, route, sel in TARGETS:
        pg.goto(f"{a.url}/#{route}", wait_until="networkidle")
        pg.wait_for_timeout(1700)
        el = pg.locator(sel).first
        if el.count() == 0:
            print(f"  {label}: NOT FOUND ({sel})")
            continue
        el.scroll_into_view_if_needed()
        pg.wait_for_timeout(400)
        box = el.bounding_box()
        if box is None:
            print(f"  {label}: no bounding box")
            continue
        clip = clip_around(box)
        # 静止
        pg.mouse.move(5, 5)
        pg.wait_for_timeout(500)
        pg.screenshot(path=a.out / f"{label}-rest.png", clip=clip)
        # 悬停
        el.hover()
        pg.wait_for_timeout(450)
        pg.screenshot(path=a.out / f"{label}-hover.png", clip=clip)
        print(f"  {label}: ok")
    pg.close()
    b.close()
print("saved ->", a.out)
