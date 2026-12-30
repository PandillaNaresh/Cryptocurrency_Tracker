// Playwright configuration for Cryptocurrency Tracker tests
const { defineConfig } = require("@playwright/test");

module.exports = defineConfig({
    testDir: "./",
    timeout: 30000,
    reporter: "list",
    use: {
        baseURL: "http://localhost:8080",
        headless: true,
        screenshot: "only-on-failure",
    },
});
