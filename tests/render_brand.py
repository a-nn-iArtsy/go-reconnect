"""Export one loop of the repository's animated SVG for the offline Android app."""
from pathlib import Path
import subprocess
from playwright.sync_api import sync_playwright

root = Path(__file__).resolve().parents[1]
frames = root / "build" / "brand"
frames.mkdir(parents=True, exist_ok=True)
with sync_playwright() as pw:
    browser = pw.chromium.launch(channel="chrome")
    page = browser.new_page(viewport={"width":1024,"height":368})
    page.goto((root / "docs" / "wake.svg").as_uri())
    page.evaluate("document.documentElement.pauseAnimations()")
    for n in range(100):
        page.evaluate("t=>document.documentElement.setCurrentTime(t)", n/20)
        page.screenshot(path=frames/f"{n:03d}.png")
    browser.close()
subprocess.run(["ffmpeg","-loglevel","error","-y","-framerate","20","-i",str(frames/"%03d.png"),
                "-frames:v","100","-c:v","libwebp_anim","-quality","86","-loop","1",
                str(frames/"wake.webp")],check=True)
data = (frames/"wake.webp").read_bytes()
assert data[:4] == b"RIFF" and data[8:12] == b"WEBP" and data.count(b"ANMF") >= 30
(root/"assets"/"wake.webp").write_bytes(data)
print(len(data),"bytes,",data.count(b"ANMF"),"animation frames")
