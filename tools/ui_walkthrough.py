# Manual-check helper: drives the demo page in headless Chrome (Playwright) and saves screenshots.
# Usage: start the app on port 8089, then: python tools/ui_walkthrough.py <output-folder>
import sys
from playwright.sync_api import sync_playwright
out = sys.argv[1]
with sync_playwright() as p:
    b = p.chromium.launch(channel="chrome", headless=True)
    pg = b.new_page(viewport={"width": 1280, "height": 900})
    msgs = []
    pg.on("console", lambda m: msgs.append(m.type + ": " + m.text))
    pg.goto("http://localhost:8089/")
    pg.screenshot(path=out + "/ui-1-login.png")
    pg.fill("input[name=username]", "ayse"); pg.fill("input[name=password]", "nook-demo")
    pg.click("#login-form button"); pg.wait_for_selector("table.grid")
    pg.fill("#day", "2026-12-11"); pg.dispatch_event("#day", "change"); pg.wait_for_timeout(800)
    pg.click('td[data-room="A-1"][data-start="2026-12-11T14:00:00"]')
    pg.click('td[data-room="A-1"][data-start="2026-12-11T15:30:00"]')
    pg.click("#confirm"); pg.wait_for_timeout(800)
    print("msg after booking:", pg.inner_text("#message"))
    # second booking overlapping -> should show error
    pg.click('td[data-room="A-2"][data-start="2026-12-11T09:00:00"]'); pg.click('td[data-room="A-2"][data-start="2026-12-11T13:00:00"]')
    pg.click("#confirm"); pg.wait_for_timeout(800)
    print("msg after too-long:", pg.inner_text("#message"))
    pg.screenshot(path=out + "/ui-2-student.png", full_page=True)
    pg.click("#sign-out"); pg.wait_for_selector("#login-form")
    pg.fill("input[name=username]", "desk"); pg.fill("input[name=password]", "nook-demo")
    pg.click("#login-form button"); pg.wait_for_selector("table.grid")
    pg.fill("#day", "2026-12-11"); pg.dispatch_event("#day", "change"); pg.wait_for_timeout(800)
    pg.select_option("#block-form select", "B-1"); pg.fill("#block-form input[name=reason]", "Deep cleaning")
    pg.click("#block-form button"); pg.wait_for_timeout(800)
    print("msg after block:", pg.inner_text("#message"))
    print("desk rows:", pg.inner_text("#day-list tbody").replace("\n", " | "))
    pg.screenshot(path=out + "/ui-3-desk.png", full_page=True)
    print("console:", [m for m in msgs if not m.startswith("log")])
    b.close()
