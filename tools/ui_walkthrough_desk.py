# NOOK-21 UI check (DoD rule 7): desk cancels a student's booking with a reason; block reasons that
# contain HTML are shown as text, not executed. Usage: app on port 8089, then
#   python tools/ui_walkthrough_desk.py <output-folder>
import base64
import json
import sys
import urllib.request

from playwright.sync_api import sync_playwright

out, base, day = sys.argv[1], "http://localhost:8089", "2026-12-12"


def call(user, method, path, body=None):
    req = urllib.request.Request(base + path, method=method, data=json.dumps(body).encode() if body else None,
                                 headers={"Authorization": "Basic " + base64.b64encode(f"{user}:nook-demo".encode()).decode(),
                                          "Content-Type": "application/json"})
    with urllib.request.urlopen(req) as r:
        return json.loads(r.read() or b"null")


booking = call("mert", "POST", "/api/reservations", {"roomCode": "B-2", "start": f"{day}T10:00", "end": f"{day}T11:00"})
call("desk", "POST", "/api/admin/blocks", {"roomCode": "B-3", "start": f"{day}T08:00", "end": f"{day}T09:00",
                                           "reason": "<img src=x onerror=\"window.injected=1\">Cleaning"})
with sync_playwright() as p:
    b = p.chromium.launch(channel="chrome", headless=True)
    pg = b.new_page(viewport={"width": 1280, "height": 900})
    pg.goto(base + "/")
    pg.fill("input[name=username]", "desk"); pg.fill("input[name=password]", "nook-demo")
    pg.click("#login-form button"); pg.wait_for_selector("table.grid")
    pg.fill("#day", day); pg.dispatch_event("#day", "change"); pg.wait_for_timeout(800)
    print("injected script ran:", pg.evaluate("window.injected === 1"))
    print("block row text:", pg.inner_text("#day-list tbody").split("\n")[-1])
    pg.click(f'#day-list button[data-act=cancel][data-id="{booking["id"]}"]'); pg.wait_for_timeout(600)
    print("without reason:", pg.inner_text("#message"))
    pg.fill("#desk-reason", "Room flooded")
    pg.click(f'#day-list button[data-act=cancel][data-id="{booking["id"]}"]'); pg.wait_for_timeout(600)
    print("with reason:", pg.inner_text("#message"))
    pg.screenshot(path=out + "/ui-6-desk-cancel-reason.png", full_page=True)
    b.close()
