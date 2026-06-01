import { defineConfig, devices } from "@playwright/test";

const manageWebServer = process.env.PLAYWRIGHT_SKIP_WEBSERVER !== "1";

export default defineConfig({
  testDir: "./e2e",
  timeout: 45_000,
  reporter: [
    ["list"],
    ["html", { outputFolder: "playwright-report", open: "never" }],
  ],
  expect: {
    timeout: 10_000,
  },
  use: {
    baseURL: "https://127.0.0.1:8443",
    ignoreHTTPSErrors: true,
    trace: "on-first-retry",
  },
  webServer: manageWebServer
    ? {
        command: "powershell -ExecutionPolicy Bypass -File .\\start-final-app.ps1 -SkipInstall",
        cwd: "..",
        url: "https://127.0.0.1:8443/login",
        ignoreHTTPSErrors: true,
        reuseExistingServer: true,
        timeout: 180_000,
      }
    : undefined,
  projects: [
    {
      name: "chromium",
      use: { ...devices["Desktop Chrome"] },
    },
  ],
});
