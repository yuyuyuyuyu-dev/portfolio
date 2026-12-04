import { expect, test } from "./site";

test.use({ locale: "en-US" });

test("should put the page in the URL and go back with the browser", async ({
	page,
}) => {
	// Arrange
	await page.goto("/");
	await page
		.getByRole("button", { name: "See what I made" })
		.click({ force: true });
	await expect(page).toHaveURL(/#\/gallery$/);

	// Act
	await page
		.getByRole("button", { name: "Read the README" })
		.first()
		.click({ force: true });
	await expect(page).toHaveURL(/#\/gallery\/input-source-handler$/);
	await page.goBack();

	// Assert
	await expect(page).toHaveURL(/#\/gallery$/);
	await expect(page.getByRole("heading", { name: "Works" })).toBeVisible();
});

test("should open the gallery for a work that is not in it", async ({
	page,
}) => {
	// Act
	await page.goto("/#/gallery/no-such-work");

	// Assert
	await expect(page.getByRole("heading", { name: "Works" })).toBeVisible();
});

test("should remember the language the visitor switched to", async ({
	page,
}) => {
	// Arrange
	await page.goto("/");
	await expect(
		page.getByRole("heading", { name: "Yu Kobayashi" }),
	).toBeVisible();

	// Act
	await page.getByRole("tab", { name: "日本語" }).click({ force: true });
	await page.reload();

	// Assert
	await expect(page.getByRole("heading", { name: "小林 勇" })).toBeVisible();
	await expect(page.locator("html")).toHaveAttribute("lang", "ja");
});

test("should list the fonts and the libraries with their licenses", async ({
	page,
}) => {
	// Arrange
	await page.goto("/");
	const licensesLink = page.getByRole("button", { name: "Licenses" });
	await expect(licensesLink).toBeAttached();
	await page.mouse.wheel(0, 100_000);
	await expect(licensesLink).toBeInViewport();

	// Act
	await licensesLink.click({ force: true });

	// Assert
	await expect(page).toHaveURL(/#\/licenses$/);
	await expect(
		page.getByRole("heading", { name: "M PLUS 1 Code" }),
	).toBeVisible();
	await expect(
		page.getByRole("heading", { name: "Noto Sans JP" }),
	).toBeVisible();
	await expect(
		page.getByRole("heading", { name: "AboutLibraries Core Library" }),
	).toBeAttached();
});
