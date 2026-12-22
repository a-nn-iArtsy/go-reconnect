"""Run with Python and Playwright Chromium. Optional arguments are page URL and browser channel."""
import sys
from pathlib import Path
from playwright.sync_api import sync_playwright

PAGE = sys.argv[1] if len(sys.argv) > 1 else (Path(__file__).resolve().parents[1] / "docs/index.html").as_uri()
APK = "https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.7-preview/go-reconnect-0-7-preview.apk"
CASES = [
    # Browser description, OS hint, version hint, user agent, expected result
    ("Windows", "Windows", "17", "Windows NT 10.0", False),
    ("Shadow touch", "Windows", "", "Windows NT 10.0", False),
    ("Contradiction", "Android", "17", "Windows NT 10.0", False),
    ("Hidden Windows", "Android", "17", "Android 17", False),
    ("Android tablet", "Android", "17.0.0", "Linux; Android 10; K", True),
    ("Future Android", "Android", "18", "Linux; Android 10; K", True),
    ("Older Android", "Android", "16.0.0", "Linux; Android 10; K", False),
    ("Explicit version", None, None, "Android 17; Tablet", True),
    ("Explicit older", None, None, "Android 15; Tablet", False),
    ("Version withheld", "Android", "", "Linux; Android 10; K", False),
    ("Version denied", "Android", "reject", "Linux; Android 10; K", False),
    ("Desktop mode", "Linux", "17", "X11; Linux x86_64", False),
    ("Linux", None, None, "X11; Linux x86_64", False),
    ("Android platform desktop UA", "Android", "17.0", "X11; Linux x86_64", True),
    ("Mac", "macOS", "17", "Macintosh; Intel Mac OS X", False),
    ("iPad", None, None, "iPad; CPU OS 17", False),
    ("ChromeOS", "Chrome OS", "17", "CrOS x86_64", False),
    ("Unknown", None, None, "Unknown", False),
    ("NoJS", "Windows", "", "Windows NT 10.0", False)
]


def test_case(browser, name, os, version, ua, allowed):
    width = 320 if name in ("Shadow touch", "Android tablet") else 1000
    page = browser.new_page(viewport={"width":width, "height":800}, has_touch=True,
                            reduced_motion="reduce", java_script_enabled=name!="NoJS",
                            user_agent=f"Mozilla/5.0 ({ua}) AppleWebKit/537.36")
    page.set_default_timeout(5000)
    legacy = "Win32" if name in ("Hidden Windows", "Shadow touch") else "Linux armv8l"
    info = "undefined" if not os else """{
        platform: '%s',
        getHighEntropyValues: async () => {
            if ('%s' === 'reject') throw new Error('blocked');
            return {platformVersion:'%s'};
        }
    }""" % (os, version, version)
    if name != "Windows":
        page.add_init_script(f"""
            Object.defineProperty(navigator, 'platform', {{value: '{legacy}'}});
            Object.defineProperty(navigator, 'userAgentData', {{value: {info}}});
        """)
    # Prevent accidental sharing or clipboard writes even during live page checks.
    page.add_init_script("""
        window.transfers = [];
        Object.defineProperty(navigator, 'share', {value: async () => window.transfers.push('share')});
        Object.defineProperty(navigator, 'clipboard', {value: {
            writeText: async () => window.transfers.push('copy')
        }});
    """)
    requests, errors = [], []
    page.on("pageerror", lambda error: errors.append(str(error)))

    def capture(route):
        requests.append(route.request.url)
        route.fulfill(status=204)

    page.route("**/*.apk", capture)
    button = page.locator("#download")
    warning = page.locator("#platform-alert")
    is_android = allowed or name in ("Older Android", "Explicit older", "Version withheld", "Version denied")
    for suffix in ("#install", "?open=android&guide=7#install", "?start=5#install"):
        requests.clear()
        page.goto(PAGE.split("?")[0] + suffix, timeout=40000)
        assert button.is_visible() and not requests
        assert button.inner_text() == "Download for Android · 0.7 Preview"
        assert APK.split("/")[-1] in page.locator("#android-steps").text_content()
        assert "Type “hello” in the app" in page.locator(".walkthrough").text_content()
        assert "Start 5-minute test" in page.locator(".finish").text_content()
        assert "No thanks" in page.locator(".finish").text_content()
        assert "GO Ready Test" in page.locator("#install").text_content()
        assert page.locator("#checksum code").text_content() == "67437a323f2dc31362d64399280938ad74285b6b1a7bb962daefd9b36a8fa7a8"
        assert page.locator(".shots img").evaluate_all("imgs => imgs.length === 8 && imgs.every(i => i.naturalWidth > 0)")
        assert not page.locator('a[href$=".apk"],a[href*="/releases"],#share-link,#copy-url').count()
        assert "Share to Android" not in page.locator("body").inner_text()
        if name == "NoJS":
            assert button.is_disabled()
            continue
        auto_notice = suffix.startswith("?open=") and not is_android
        assert warning.is_visible() == auto_notice, name
        if not auto_notice:
            button.click()
            page.wait_for_timeout(180)
        assert warning.is_visible() == (not allowed), name
        if not allowed:
            assert warning.evaluate("e => e.scrollWidth <= e.clientWidth")
            assert warning.locator("button").count() == 1
            assert not warning.locator("a,img,details").count()
            assert "Android 17 or newer" in warning.inner_text()
            if not is_android:
                assert "return to this GitHub repository" in warning.inner_text()
            elif name in ("Older Android", "Explicit older"):
                assert "Bluetooth reconnect" in warning.inner_text()
            else:
                assert "verify" in warning.inner_text()
            warning.get_by_role("button", name="OK", exact=True).click()
            assert not warning.is_visible()
            if auto_notice:
                button.press("Enter")
                assert warning.is_visible()
                page.keyboard.press("Escape")
                assert not warning.is_visible()
        assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
        assert page.evaluate("window.transfers") == []
        assert requests == ([APK] if allowed else []), (name, requests)
    assert not errors, errors
    print(name, "PASS", len(requests), flush=True)
    page.close()


if __name__ == "__main__":
    with sync_playwright() as pw:
        browser = pw.chromium.launch(channel=sys.argv[2] if len(sys.argv)>2 else "chromium")
        for case in CASES:
            test_case(browser, *case)
        browser.close()
