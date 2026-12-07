import assert from "node:assert/strict";
import { execFile } from "node:child_process";
import { mkdir, mkdtemp, rm, writeFile } from "node:fs/promises";
import { createServer } from "node:http";
import type { AddressInfo } from "node:net";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { afterEach, describe, test } from "node:test";
import { promisify } from "node:util";

const issueTitle = "Japanese README translations are out of date";
const siteRepository = "yuyuyuyuyu-dev/portfolio";

describe("checkReadmeTranslations", () => {
	const cleanUps: (() => Promise<void>)[] = [];
	afterEach(async () => {
		await Promise.all(cleanUps.splice(0).map((cleanUp) => cleanUp()));
	});

	test("should open an issue with the changes of each English README that changed since its translation", async () => {
		// Arrange
		const fakeGitHub = await startFakeGitHub({
			currentReadmes: {
				ComposePWA: { blob: "new-pwa", text: "# ComposePWA\n\nNew line\n" },
				html2pdf: { blob: "same-html2pdf", text: "# html2pdf\n" },
			},
			pastReadmes: { "old-pwa": "# ComposePWA\n\nOld line\n" },
			openIssues: [],
		});
		const site = await createSite({
			translatedFrom: { ComposePWA: "old-pwa", html2pdf: "same-html2pdf" },
		});

		// Act
		await runCheck({ site, fakeGitHub });

		// Assert
		assert.equal(fakeGitHub.issueWrites.length, 1);
		const [issueWrite] = fakeGitHub.issueWrites;
		assert.equal(issueWrite.method, "POST");
		assert.equal(issueWrite.path, `/repos/${siteRepository}/issues`);
		assert.equal(issueWrite.body.title, issueTitle);
		assert.match(issueWrite.body.body, /^## ComposePWA$/m);
		assert.match(issueWrite.body.body, /`new-pwa`/);
		assert.match(issueWrite.body.body, /^-Old line$/m);
		assert.match(issueWrite.body.body, /^\+New line$/m);
		assert.doesNotMatch(issueWrite.body.body, /^## html2pdf$/m);
	});

	test("should update the open issue instead of opening another", async () => {
		// Arrange
		const fakeGitHub = await startFakeGitHub({
			currentReadmes: {
				ComposePWA: { blob: "new-pwa", text: "# ComposePWA\n\nNew line\n" },
			},
			pastReadmes: { "old-pwa": "# ComposePWA\n\nOld line\n" },
			openIssues: [{ number: 7, title: issueTitle }],
		});
		const site = await createSite({
			translatedFrom: { ComposePWA: "old-pwa" },
		});

		// Act
		await runCheck({ site, fakeGitHub });

		// Assert
		assert.equal(fakeGitHub.issueWrites.length, 1);
		const [issueWrite] = fakeGitHub.issueWrites;
		assert.equal(issueWrite.method, "PATCH");
		assert.equal(issueWrite.path, `/repos/${siteRepository}/issues/7`);
		assert.match(issueWrite.body.body, /^\+New line$/m);
	});

	test("should show the whole English README when the translation has no record of its source", async () => {
		// Arrange
		const fakeGitHub = await startFakeGitHub({
			currentReadmes: {
				ComposePWA: { blob: "new-pwa", text: "# ComposePWA\n" },
			},
			pastReadmes: {},
			openIssues: [],
		});
		const site = await createSite({ translatedFrom: {} });
		await writeFile(
			join(
				site,
				"shared/src/commonMain/composeResources/files/readmes/ja/ComposePWA.md",
			),
			"# ComposePWA\n",
		);

		// Act
		await runCheck({ site, fakeGitHub });

		// Assert
		assert.equal(fakeGitHub.issueWrites.length, 1);
		assert.match(fakeGitHub.issueWrites[0].body.body, /^\+# ComposePWA$/m);
	});

	test("should keep a code fence in the changes from ending the diff block", async () => {
		// Arrange
		const fakeGitHub = await startFakeGitHub({
			currentReadmes: {
				ComposePWA: {
					blob: "new-pwa",
					text: "```shell\n./gradlew build\n```\n",
				},
			},
			pastReadmes: { "old-pwa": "```shell\n./gradlew\n```\n" },
			openIssues: [],
		});
		const site = await createSite({
			translatedFrom: { ComposePWA: "old-pwa" },
		});

		// Act
		await runCheck({ site, fakeGitHub });

		// Assert
		assert.match(fakeGitHub.issueWrites[0].body.body, /^````diff$/m);
		assert.match(fakeGitHub.issueWrites[0].body.body, /^````$/m);
	});

	test("should close the open issue once every translation follows its English README", async () => {
		// Arrange
		const fakeGitHub = await startFakeGitHub({
			currentReadmes: {
				ComposePWA: { blob: "new-pwa", text: "# ComposePWA\n" },
			},
			pastReadmes: {},
			openIssues: [{ number: 7, title: issueTitle }],
		});
		const site = await createSite({
			translatedFrom: { ComposePWA: "new-pwa" },
		});

		// Act
		await runCheck({ site, fakeGitHub });

		// Assert
		assert.deepEqual(fakeGitHub.issueWrites, [
			{
				method: "PATCH",
				path: `/repos/${siteRepository}/issues/7`,
				body: { state: "closed", state_reason: "completed" },
			},
		]);
	});

	test("should leave the issues alone when every translation follows its English README and no issue is open", async () => {
		// Arrange
		const fakeGitHub = await startFakeGitHub({
			currentReadmes: {
				ComposePWA: { blob: "new-pwa", text: "# ComposePWA\n" },
			},
			pastReadmes: {},
			openIssues: [{ number: 8, title: "Another issue" }],
		});
		const site = await createSite({
			translatedFrom: { ComposePWA: "new-pwa" },
		});

		// Act
		await runCheck({ site, fakeGitHub });

		// Assert
		assert.deepEqual(fakeGitHub.issueWrites, []);
	});

	type IssueWrite = {
		method: string;
		path: string;
		body: Record<string, string>;
	};

	type FakeGitHub = {
		apiUrl: string;
		issueWrites: IssueWrite[];
	};

	async function startFakeGitHub({
		currentReadmes,
		pastReadmes,
		openIssues,
	}: {
		currentReadmes: Record<string, { blob: string; text: string }>;
		pastReadmes: Record<string, string>;
		openIssues: { number: number; title: string }[];
	}): Promise<FakeGitHub> {
		const issueWrites: IssueWrite[] = [];
		const server = createServer(async (request, response) => {
			const chunks: Buffer[] = [];
			for await (const chunk of request) {
				chunks.push(chunk);
			}
			const requestBody = Buffer.concat(chunks).toString("utf8");
			const { pathname } = new URL(request.url ?? "", "http://fake");
			const respond = (status: number, body: unknown) => {
				response.writeHead(status, { "Content-Type": "application/json" });
				response.end(JSON.stringify(body));
			};
			const encode = (text: string) =>
				Buffer.from(text, "utf8").toString("base64");

			const currentReadmePath = pathname.match(
				/^\/repos\/yuyuyuyuyu-dev\/([^/]+)\/contents\/README\.md$/,
			);
			const pastReadmePath = pathname.match(
				/^\/repos\/yuyuyuyuyu-dev\/[^/]+\/git\/blobs\/([^/]+)$/,
			);
			if (request.method === "GET" && currentReadmePath) {
				const readme = currentReadmes[currentReadmePath[1]];
				return readme === undefined
					? respond(404, {})
					: respond(200, { sha: readme.blob, content: encode(readme.text) });
			}
			if (request.method === "GET" && pastReadmePath) {
				const text = pastReadmes[pastReadmePath[1]];
				return text === undefined
					? respond(404, {})
					: respond(200, { content: encode(text) });
			}
			if (
				request.method === "GET" &&
				pathname === `/repos/${siteRepository}/issues`
			) {
				return respond(200, openIssues);
			}
			if (pathname.startsWith(`/repos/${siteRepository}/issues`)) {
				issueWrites.push({
					method: request.method ?? "",
					path: pathname,
					body: JSON.parse(requestBody),
				});
				return respond(request.method === "POST" ? 201 : 200, { number: 1 });
			}
			respond(404, {});
		});
		await new Promise<void>((resolve) =>
			server.listen(0, "127.0.0.1", resolve),
		);
		cleanUps.push(
			() => new Promise<void>((resolve) => server.close(() => resolve())),
		);
		const { port } = server.address() as AddressInfo;
		return { apiUrl: `http://127.0.0.1:${port}`, issueWrites };
	}

	async function createSite({
		translatedFrom,
	}: {
		translatedFrom: Record<string, string>;
	}): Promise<string> {
		const site = await mkdtemp(join(tmpdir(), "site-"));
		cleanUps.push(() => rm(site, { recursive: true, force: true }));
		const translationsDirectory = join(
			site,
			"shared/src/commonMain/composeResources/files/readmes/ja",
		);
		await mkdir(translationsDirectory, { recursive: true });
		for (const name of Object.keys(translatedFrom)) {
			await writeFile(join(translationsDirectory, `${name}.md`), `# ${name}\n`);
		}
		await writeFile(
			join(site, "readme-translations.json"),
			JSON.stringify(
				Object.fromEntries(
					Object.entries(translatedFrom).map(([name, blob]) => [
						name,
						{ translatedFrom: blob },
					]),
				),
			),
		);
		return site;
	}

	async function runCheck({
		site,
		fakeGitHub,
	}: {
		site: string;
		fakeGitHub: FakeGitHub;
	}): Promise<void> {
		await promisify(execFile)(
			process.execPath,
			[join(import.meta.dirname, "../checkReadmeTranslations.ts")],
			{
				cwd: site,
				env: {
					...process.env,
					GITHUB_API_URL: fakeGitHub.apiUrl,
					GITHUB_REPOSITORY: siteRepository,
					GITHUB_TOKEN: "fake-token",
				},
			},
		);
	}
});
