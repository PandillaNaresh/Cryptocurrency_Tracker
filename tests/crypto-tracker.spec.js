// Simple, fresher-friendly Playwright tests covering:
//   1. Backend API Smoke Test
//   2. API 404 Handling ("Currency Not Present")
//   3. UI Smoke & Market Table Load
//   4. End-to-End Search & Coin Details Modal

const { test, expect } = require("@playwright/test");

const BACKEND_API = "http://localhost:8080/api";

test("API Smoke: health endpoint returns UP", async ({ request }) => {
    const res = await request.get(`${BACKEND_API}/crypto/health`);
    expect(res.ok()).toBeTruthy();

    const body = await res.json();
    expect(body.status).toBe("UP");
});

test("API Test: returns coins list with price and market cap", async ({ request }) => {
    const res = await request.get(`${BACKEND_API}/crypto/coins?currency=usd&limit=5`);
    expect(res.ok()).toBeTruthy();

    const body = await res.json();
    expect(body.coins.length).toBe(5);
    expect(body.coins[0]).toHaveProperty("id");
    expect(body.coins[0]).toHaveProperty("current_price");
    expect(body.coins[0]).toHaveProperty("market_cap");
});

test("API Negative Test: unknown coin returns 404 Currency Not Present", async ({ request }) => {
    const res = await request.get(`${BACKEND_API}/crypto/coins/nonexistentcoinxyz`);
    expect(res.status()).toBe(404);

    const body = await res.json();
    expect(body.error).toBe("Currency Not Present");
});

test("UI E2E: loads market table, searches Bitcoin, and opens details modal", async ({ page }) => {
    await page.goto("/");

    // Wait for market table to populate
    await expect(page.locator("#marketTableBody tr").first()).toBeVisible();

    // Search for Bitcoin
    await page.fill("#marketSearchInput", "bitcoin");
    await page.click('#marketSearchForm button[type="submit"]');
    await expect(page.locator("#marketTableBody")).toContainText("Bitcoin");

    // Click the Bitcoin row to open the details modal
    await page.locator("#marketTableBody tr").first().click();
    await expect(page.locator("#coinModal")).toBeVisible();
    await expect(page.locator("#modalCoinName")).toContainText("Bitcoin");

    // Close modal
    await page.click("#closeModalBtn");
    await expect(page.locator("#coinModal")).toBeHidden();
});

test("UI Negative Test: unknown search shows Currency Not Present banner", async ({ page }) => {
    await page.goto("/");
    await page.fill("#marketSearchInput", "fakecoin999");
    await page.click('#marketSearchForm button[type="submit"]');

    await expect(page.locator("#searchMessage")).toBeVisible();
    await expect(page.locator("#searchMessage")).toContainText("Currency Not Present");
});
