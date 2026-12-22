"""Run with Python and Playwright Chromium. Optional arguments are page URL and browser channel."""
import sys
from pathlib import Path
from playwright.sync_api import sync_playwright

PAGE = sys.argv[1] if len(sys.argv) > 1 else (Path(__file__).resolve().parents[1] / "docs/index.html").as_uri()
APK = "https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.5/go-reconnect-0-5.apk"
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
    # Isolate the test from the computer's actual clipboard, even on a live page.
    page.add_init_script("""
        window.testShares = [];
        Object.defineProperty(navigator, 'canShare', {value: () => !window.noShare});
        Object.defineProperty(navigator, 'share', {configurable: true, value: async data => {
            window.testShares.push(data);
            if (window.shareError) throw new DOMException('Share error', window.shareError);
        }});
        window.testWrites = [];
        Object.defineProperty(navigator, 'clipboard', {value: {
            writeText: async text => {
                window.testWrites.push(text);
                if (window.rejectWrite) throw new Error('Clipboard permission denied');
            }
        }});
    """)
    requests, errors = [], []
    page.on("pageerror", lambda error: errors.append(str(error)))

    def capture(route):
        requests.append(route.request.url)
        route.fulfill(status=204)

    page.route("**/*.apk", capture)
    page.goto(PAGE + "#install", timeout=40000)
    button = page.locator("#download")
    assert button.is_visible() and not requests
    assert not page.locator('a[href$=".apk"],a[href*="/releases"]').count()
    if name == "NoJS":
        assert button.is_disabled()
    else:
        button.click()
        page.wait_for_timeout(180)
        warning = page.locator("#platform-alert")
        assert warning.is_visible() == (not allowed), name
        if not allowed:
            assert warning.evaluate("e => e.scrollWidth <= e.clientWidth")
            desktop = name not in ("Older Android", "Explicit older", "Version withheld", "Version denied")
            if desktop:
                url = "https://a-nn-iartsy.github.io/go-reconnect/?start=5#install"
                share = warning.get_by_role("button", name="Share to Android")
                assert share.is_visible() and not warning.locator("#copy-url").is_visible()
                assert page.evaluate("window.testShares") == [{"url":url}]
                assert "After sharing" in warning.locator("#share-status").inner_text()
                warning.locator("summary").click()
                assert warning.locator("#copy-url").is_visible()
                warning.locator("summary").click()
                page.evaluate("window.shareError = 'AbortError'")
                share.click()
                assert not warning.locator("#share-status").inner_text()
                assert "Send to your devices" in warning.inner_text()
                if name == "Desktop mode":
                    assert "Desktop site" in warning.inner_text()
                page.evaluate("window.shareError = 'NotAllowedError'")
                share.click()
                assert "Sharing isn’t available" in warning.inner_text()
                copy = warning.get_by_role("button", name="Copy URL", exact=True)
                assert page.evaluate("window.testWrites") == []
                if name == "Windows":
                    copy.hover()
                    tip = copy.locator(".tooltip")
                    assert tip.is_visible() and tip.inner_text() == "Copy URL"
                    copy.click()
                else:
                    copy.tap()
                assert page.evaluate("window.testWrites") == [url]
                assert warning.locator("#copy-status").inner_text().startswith("Copied on this device.")
                assert warning.is_visible() and not requests
                page.evaluate("window.rejectWrite = true")
                copy.press("Enter")
                assert page.evaluate("window.getSelection().toString()") == url
                assert warning.locator("#copy-status").get_attribute("data-state") == "manual"
                assert page.evaluate("window.testWrites") == [url, url]
                if name == "Linux":
                    page.evaluate("Object.defineProperty(navigator, 'share', {value: undefined})")
                else:
                    page.evaluate("window.noShare = true")
            else:
                assert not warning.locator("#share-link").is_visible()
                assert page.evaluate("window.testShares") == []
            page.keyboard.press("Escape")
            assert not warning.is_visible()
            button.press("Enter")
            if desktop:
                assert not warning.locator("#share-link").is_visible()
                assert warning.locator("#copy-url").is_visible()
                assert "can’t open the share menu" in warning.inner_text()
            assert warning.locator("#copy-status").get_attribute("data-state") is None
            warning.get_by_role("button", name="Got it").click()
        assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
    if name in ("Windows", "Linux", "Mac", "Android tablet"):
        page.goto(PAGE.split("?")[0] + "?open=android#install", timeout=40000)
        assert warning.is_visible() == (name != "Android tablet")
        assert page.evaluate("window.testShares.length + window.testWrites.length") == 0
        if name != "Android tablet":
            assert warning.locator("#share-link").is_visible()
            warning.locator("#share-link").click()
            assert page.evaluate("window.testShares") == [{"url":url}]
            assert not warning.locator("#copy-url").is_visible()
        else:
            assert button.is_enabled()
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
