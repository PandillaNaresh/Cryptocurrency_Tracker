// Playwright configuration for Cryptocurrency Tracker tests
const { defineConfig } = require("@playwright/test");

module.exports = defineConfig({
    testDir: "./",
    timeout: 30000,
    reporter: "list",
    use: {
        baseURL: "http://127.0.0.1:5500/frontend/index.html",
        headless: true,
        screenshot: "only-on-failure",
    },
});
