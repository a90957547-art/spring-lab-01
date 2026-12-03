import sys, re
from playwright.sync_api import sync_playwright

out = sys.argv[1]
B = "http://localhost:8080"

def login(page, u, p):
    page.goto(B + "/login")
    page.fill("input[name=username]", u)
    page.fill("input[name=password]", p)
    page.click("button[type=submit]")
    page.wait_for_load_state()

with sync_playwright() as pw:
    br = pw.chromium.launch()
    ctx = br.new_context(viewport={"width": 1100, "height": 700})
    page = ctx.new_page()
    page.goto(B + "/books")
    print("anonymous /books ->", page.url)
    page.screenshot(path=f"{out}/s1_anonymous_books_redirect.png")

    login(page, "user", "user123")
    page.goto(B + "/books")
    print("user /books ->", page.url)
    page.screenshot(path=f"{out}/s2_user_books.png")
    r = page.goto(B + "/admin")
    print("user /admin ->", r.status, page.url)
    page.screenshot(path=f"{out}/s3_user_admin_403.png")
    ctx.close()

    ctx = br.new_context(viewport={"width": 1100, "height": 700})
    page = ctx.new_page()
    login(page, "admin", "admin123")
    r = page.goto(B + "/admin")
    print("admin /admin ->", r.status)
    page.screenshot(path=f"{out}/s4_admin_users.png", full_page=True)
    page.goto(B + "/books/new")
    src = page.content()
    m = re.search(r'<input[^>]*name="_csrf"[^>]*>', src)
    print("csrf field:", m.group(0) if m else None)
    page.goto("view-source:" + B + "/books/new")
    page.screenshot(path=f"{out}/s5_csrf_source.png")
    br.close()
