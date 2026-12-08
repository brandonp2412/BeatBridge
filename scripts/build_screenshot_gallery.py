#!/usr/bin/env python3
"""Build the GitHub Pages screenshot gallery from the E2E captures."""

import shutil
import sys
from pathlib import Path

THEMES = {"light": "Light", "dark": "Dark"}
PROFILES = {"phone": "Phone", "sevenInch": "7-inch tablet", "tenInch": "10-inch tablet"}
SCREENS = {
    "01_empty_state": "No paired devices",
    "02_devices_found": "Paired devices",
    "03_device_selected": "Device selected",
    "04_full_list": "Full device list",
    "05_any_device": "Any Bluetooth device",
    "06_launch_delay": "Launch delay",
    "07_global_apps": "Music apps",
    "08_language_picker": "Language picker",
    "09_per_device_apps": "Per-device apps",
    "10_ask_on_connection": "Ask on connect",
    "11_equalizer": "Equalizer",
    "12_whats_new": "What's new",
}

STYLE = (
    "body{font:16px system-ui;margin:24px;background:#17161b;color:#eee}"
    "a{color:#d3bfff;text-decoration:none}"
    "nav{display:flex;flex-wrap:wrap;gap:16px}"
    ".screens{display:grid;grid-template-columns:repeat(auto-fill,minmax(220px,1fr));gap:16px}"
    "figure{margin:0;background:#25242b;border-radius:12px;padding:12px}"
    "img{display:block;width:100%;height:auto;border-radius:5px}"
)


def build(source: Path, site: Path) -> None:
    """Copy every expected capture into site/screenshots and write its index."""
    gallery = site / "screenshots"
    links, sections = [], []
    for theme, theme_name in THEMES.items():
        for profile, profile_name in PROFILES.items():
            anchor = f"{theme}-{profile}"
            title = f"{profile_name}, {theme_name.lower()}"
            (gallery / theme / profile).mkdir(parents=True, exist_ok=True)
            figures = []
            for screen, caption in SCREENS.items():
                path = f"{theme}/{profile}/{screen}.png"
                image = source / path
                if not image.is_file() or image.stat().st_size == 0:
                    raise SystemExit(f"Missing screenshot: {image}")
                shutil.copyfile(image, gallery / path)
                figures.append(
                    f'<figure><a href="{path}"><img src="{path}" alt="{caption}, {title}"'
                    f' loading="lazy"></a><figcaption>{caption}</figcaption></figure>'
                )
            links.append(f'<a href="#{anchor}">{title}</a>')
            sections.append(
                f'<section id="{anchor}"><h2>{title}</h2>'
                f'<div class="screens">{"".join(figures)}</div></section>'
            )

    head = (
        '<!doctype html><html lang="en"><meta charset="utf-8">'
        '<meta name="viewport" content="width=device-width,initial-scale=1">'
    )
    (gallery / "index.html").write_text(
        f"{head}<title>BeatBridge screenshots</title><style>{STYLE}</style>"
        "<h1>BeatBridge screenshots</h1>"
        "<p>Sample data. Click any image for full resolution.</p>"
        f"<nav>{''.join(links)}</nav>{''.join(sections)}</html>\n",
        encoding="utf-8",
    )
    (site / "index.html").write_text(
        f'{head}<meta http-equiv="refresh" content="0; url=screenshots/">'
        '<title>BeatBridge</title><a href="screenshots/">BeatBridge screenshots</a></html>\n',
        encoding="utf-8",
    )


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("usage: build_screenshot_gallery.py <screenshots-dir> <site-dir>")
    build(Path(sys.argv[1]), Path(sys.argv[2]))
