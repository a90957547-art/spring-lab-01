import csv, sys, os
from playwright.sync_api import sync_playwright

L = sys.argv[1]

def rows(path):
    with open(path) as f:
        return list(csv.DictReader(f))

def pct(m, c):
    m, c = int(m), int(c)
    return f"{c}/{m + c} = {100 * c / (m + c):.1f} %" if m + c else "n/a"

for label in ("before", "after"):
    data = rows(f"{L}/jacoco_{label}.csv")
    pkg = [r for r in data if r["PACKAGE"] == "kz.iitu.springlab.review"]
    lm = sum(int(r["LINE_MISSED"]) for r in pkg); lc = sum(int(r["LINE_COVERED"]) for r in pkg)
    bm = sum(int(r["BRANCH_MISSED"]) for r in pkg); bc = sum(int(r["BRANCH_COVERED"]) for r in pkg)
    tl = sum(int(r["LINE_MISSED"]) for r in data), sum(int(r["LINE_COVERED"]) for r in data)
    tb = sum(int(r["BRANCH_MISSED"]) for r in data), sum(int(r["BRANCH_COVERED"]) for r in data)
    print(f"[{label}] package kz.iitu.springlab.review: lines {pct(lm, lc)}, branches {pct(bm, bc)}")
    for r in pkg:
        if r["CLASS"] == "ReviewService":
            print(f"[{label}]   class ReviewService: lines {pct(r['LINE_MISSED'], r['LINE_COVERED'])}, branches {pct(r['BRANCH_MISSED'], r['BRANCH_COVERED'])}")
    print(f"[{label}] whole project: lines {pct(*tl)}, branches {pct(*tb)}")

with sync_playwright() as pw:
    br = pw.chromium.launch()
    page = br.new_page(viewport={"width": 1250, "height": 900})
    for label in ("before", "after"):
        site = f"{L}/jacoco_{label}_site"
        page.goto(f"file://{os.path.abspath(site)}/index.html")
        page.screenshot(path=f"{L}/s_{label}_index.png", full_page=True)
        page.goto(f"file://{os.path.abspath(site)}/kz.iitu.springlab.review/ReviewService.java.html")
        loc = page.locator("text=request.comment() == null")
        if loc.count():
            loc.first.scroll_into_view_if_needed()
            title = loc.first.evaluate("e => (e.closest('span') || e).className + ' | ' + ((e.closest('span') || e).title || '')")
            print(f"[{label}] the comment line: {title}")
        page.screenshot(path=f"{L}/s_{label}_ReviewService.png", full_page=True)
    br.close()
