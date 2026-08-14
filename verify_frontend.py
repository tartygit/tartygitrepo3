from playwright.sync_api import sync_playwright

def run_cuj(page):
    page.goto("http://localhost:8080")
    page.wait_for_timeout(1000)

    # Click Phase 2
    page.get_by_role("button", name="Phase 2 (P201..204)").click()
    page.wait_for_timeout(500)

    # Click Submit Document link
    page.get_by_role("link", name="Submit Document").click()
    page.wait_for_timeout(500)

    # Click Maker & Checker Flow link
    page.get_by_role("link", name="Maker & Checker Flow").click()
    page.wait_for_timeout(500)

    # Click Online / PDF Reports link
    page.get_by_role("link", name="Online / PDF Reports").click()
    page.wait_for_timeout(500)

    # Click AI RAG & Recommendations link
    page.get_by_role("link", name="AI RAG & Recommendations").click()
    page.wait_for_timeout(500)

    # Return to SDM 7 Phases link
    page.get_by_role("link", name="SDM 7 Phases").click()
    page.wait_for_timeout(1000)

    # Screenshot
    page.screenshot(path="/home/jules/verification/screenshots/verification.png")
    page.wait_for_timeout(1000)

if __name__ == "__main__":
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True)
        context = browser.new_context(
            record_video_dir="/home/jules/verification/videos"
        )
        page = context.new_page()
        try:
            run_cuj(page)
        finally:
            context.close()
            browser.close()
