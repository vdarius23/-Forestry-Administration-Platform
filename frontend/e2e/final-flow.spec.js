import { expect, test } from "@playwright/test";

const PASSWORD = "Password123!";
const SECURITY_PHRASES = {
  "contractor@forestapp.ro": "pine-ridge-echo",
  "ocol@forestapp.ro": "district-cedar-watch",
  "authority@forestapp.ro": "oversight-fir-signal",
};

async function loginAs(page, email) {
  await page.goto("/login");
  await expect(
    page.getByRole("heading", { name: "Access the final forestry platform" }),
  ).toBeVisible();
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Password").fill(PASSWORD);
  await page.getByRole("button", { name: "Start secure sign-in" }).click();

  const oneTimeCode = page.getByLabel("One-time code");
  await expect(oneTimeCode).toBeVisible();
  await expect.poll(async () => oneTimeCode.inputValue()).not.toBe("");
  await page.getByLabel("Security phrase").fill(SECURITY_PHRASES[email]);
  await page.getByRole("button", { name: "Verify and enter" }).click();
}

async function getAllowedMaximum(page) {
  const helperText = page.getByText(/Allowed maximum for this stand:/);
  await expect(helperText).toBeVisible();
  const content = await helperText.textContent();
  const match = content?.match(/([\d.]+)\s*mc/);
  expect(match, "allowed maximum text should contain a volume").toBeTruthy();
  return Number(match[1]);
}

function parseCookie(cookies, name) {
  const cookie = cookies.find((item) => item.name === name);
  expect(cookie, `${name} cookie should exist`).toBeTruthy();
  return JSON.parse(decodeURIComponent(cookie.value));
}

function futureLocalDateTime(daysAhead = 1) {
  const date = new Date();
  date.setDate(date.getDate() + daysAhead);
  date.setHours(9, 30, 0, 0);

  const pad = (value) => String(value).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(
    date.getDate()
  )}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

test.describe("final app behavior", () => {
  test("tracks landing-page preferences and visits in browser cookies", async ({
    context,
    page,
  }) => {
    await page.goto("/login");
    await expect(
      page.getByRole("heading", { name: "Access the final forestry platform" }),
    ).toBeVisible();

    await page.getByRole("button", { name: "Register", exact: true }).click();
    await expect(
      page.getByRole("heading", { name: "Secure Registration" }),
    ).toBeVisible();

    const cookies = await context.cookies();
    const activity = parseCookie(cookies, "forestapp_activity");
    const preferences = parseCookie(cookies, "forestapp_preferences");

    expect(activity.visitCount).toBeGreaterThanOrEqual(1);
    expect(activity.lastRoute).toBe("/login");
    expect(preferences.preferredLandingSection).toBe("Register");
  });

  test("validates contractor request input before saving", async ({ page }) => {
    await loginAs(page, "contractor@forestapp.ro");
    await expect(page.getByRole("heading", { name: "Contractor dashboard" })).toBeVisible();

    await page.getByRole("link", { name: "Requests" }).click();
    await page.getByRole("button", { name: "New request" }).click();
    const allowedMaximum = await getAllowedMaximum(page);
    await page
      .getByLabel("Requested volume (mc)")
      .fill(String(Math.ceil(allowedMaximum) + 100));
    await page.getByLabel("Reason").fill("This reason is long enough for validation.");
    await page.getByRole("button", { name: "Save request" }).click();

    await expect(
      page.getByText(
        `Requested volume cannot exceed ${allowedMaximum} mc for this stand.`,
      )
    ).toBeVisible();
  });

  test("creates, opens, and deletes a contractor cutting request", async ({ page }) => {
    const uniqueReason = `Playwright silver request ${Date.now()}`;

    await loginAs(page, "contractor@forestapp.ro");
    await page.getByRole("link", { name: "Requests" }).click();
    await page.getByRole("button", { name: "New request" }).click();
    const allowedMaximum = await getAllowedMaximum(page);
    const requestedVolume = String(Math.max(1, Math.floor(allowedMaximum - 1)));
    await page.getByLabel("Requested volume (mc)").fill(requestedVolume);
    await page.getByLabel("Reason").fill(uniqueReason);
    await page.getByRole("button", { name: "Save request" }).click();

    await expect(page.getByText(uniqueReason)).toBeVisible();
    const createdRow = page.locator("tbody tr").first();
    await expect(createdRow).toContainText(`${requestedVolume} mc`);
    await expect(createdRow).toContainText("Submitted");
    await expect(createdRow).toBeVisible();
    await createdRow.getByRole("button", { name: "View" }).click();
    await expect(page.getByText(uniqueReason)).toBeVisible();

    await page.getByRole("link", { name: "Requests" }).click();
    await page.locator("tbody tr").first().getByRole("button", { name: "Delete" }).click();
    await page.getByRole("button", { name: "Delete request" }).click();
    await expect(page.locator("tbody tr").first()).toContainText("Cancelled");
    await expect(
      page.locator("tbody tr").first().getByRole("button", { name: "Delete" }),
    ).toHaveCount(0);
  });

  test("allows an ocol user to schedule a marking visit", async ({ page }) => {
    await loginAs(page, "ocol@forestapp.ro");
    await expect(page.getByRole("heading", { name: "District dashboard" })).toBeVisible();

    await page.getByRole("link", { name: "Review Requests" }).click();
    await page
      .locator('input[type="datetime-local"]')
      .first()
      .fill(futureLocalDateTime());
    await page.getByRole("button", { name: "Schedule marking" }).first().click();

    await expect(page.getByText("Marking visit scheduled.")).toBeVisible();
  });
});
