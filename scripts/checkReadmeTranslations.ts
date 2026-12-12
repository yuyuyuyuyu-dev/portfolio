import { readdir, readFile } from "node:fs/promises";
import { createPatch } from "diff";

type OutdatedTranslation = {
	name: string;
	currentReadmeBlob: string;
	readmeChanges: string;
};

type Issue = {
	number: number;
};

const readmeOwner = "yuyuyuyuyu-dev";
const translationsDirectory =
	"shared/src/commonMain/composeResources/files/readmes/ja";
const translationSourcesFile = "readme-translations.json";
const issueTitle = "Japanese README translations are out of date";

const github = {
	apiUrl: process.env.GITHUB_API_URL ?? "https://api.github.com",
	repository: requireEnvironmentVariable("GITHUB_REPOSITORY"),
	token: requireEnvironmentVariable("GITHUB_TOKEN"),
};

const outdatedTranslations = await findOutdatedTranslations();
const openIssue = await findOpenIssue();

if (outdatedTranslations.length > 0) {
	await reportOutdatedTranslations({ outdatedTranslations, openIssue });
	console.log(
		`Outdated: ${outdatedTranslations.map(({ name }) => name).join(", ")}`,
	);
} else {
	if (openIssue !== undefined) {
		await closeIssue(openIssue);
	}
	console.log("Every translation follows its English README.");
}

async function findOutdatedTranslations(): Promise<OutdatedTranslation[]> {
	const translationSources: Record<string, { translatedFrom?: string }> =
		JSON.parse(await readFile(translationSourcesFile, "utf8"));
	const translatedNames = (await readdir(translationsDirectory))
		.filter((fileName) => fileName.endsWith(".md"))
		.map((fileName) => fileName.slice(0, -".md".length))
		.sort();

	const outdated: OutdatedTranslation[] = [];
	for (const name of translatedNames) {
		const currentReadme = await fetchCurrentReadme(name);
		const translatedFrom = translationSources[name]?.translatedFrom;
		if (currentReadme.blob === translatedFrom) {
			continue;
		}
		const translatedReadmeText =
			translatedFrom === undefined
				? ""
				: await fetchReadmeBlobText({ name, blob: translatedFrom });
		outdated.push({
			name,
			currentReadmeBlob: currentReadme.blob,
			readmeChanges: createPatch(
				"README.md",
				translatedReadmeText,
				currentReadme.text,
			),
		});
	}
	return outdated;
}

async function fetchCurrentReadme(
	name: string,
): Promise<{ blob: string; text: string }> {
	const { sha, content } = await requestGitHub({
		path: `/repos/${readmeOwner}/${name}/contents/README.md`,
	});
	return { blob: sha, text: decodeBase64(content) };
}

async function fetchReadmeBlobText({
	name,
	blob,
}: {
	name: string;
	blob: string;
}): Promise<string> {
	const { content } = await requestGitHub({
		path: `/repos/${readmeOwner}/${name}/git/blobs/${blob}`,
	});
	return decodeBase64(content);
}

async function findOpenIssue(): Promise<Issue | undefined> {
	const issues: { number: number; title: string; pull_request?: unknown }[] =
		await requestGitHub({
			path: `/repos/${github.repository}/issues?state=open&per_page=100`,
		});
	return issues.find(
		(issue) => issue.title === issueTitle && issue.pull_request === undefined,
	);
}

async function reportOutdatedTranslations({
	outdatedTranslations,
	openIssue,
}: {
	outdatedTranslations: OutdatedTranslation[];
	openIssue: Issue | undefined;
}): Promise<void> {
	const body = describeOutdatedTranslations(outdatedTranslations);
	if (openIssue === undefined) {
		await requestGitHub({
			method: "POST",
			path: `/repos/${github.repository}/issues`,
			body: { title: issueTitle, body },
		});
	} else {
		await requestGitHub({
			method: "PATCH",
			path: `/repos/${github.repository}/issues/${openIssue.number}`,
			body: { body },
		});
	}
}

async function closeIssue(issue: Issue): Promise<void> {
	await requestGitHub({
		method: "PATCH",
		path: `/repos/${github.repository}/issues/${issue.number}`,
		body: { state: "closed", state_reason: "completed" },
	});
}

function describeOutdatedTranslations(
	outdatedTranslations: OutdatedTranslation[],
): string {
	const sections = outdatedTranslations.map(
		({ name, currentReadmeBlob, readmeChanges }) => {
			const fence = "`".repeat(
				Math.max(3, longestBacktickRun(readmeChanges) + 1),
			);
			return [
				`## ${name}`,
				"",
				`- Translation: \`${translationsDirectory}/${name}.md\``,
				`- \`translatedFrom\` once it follows again: \`${currentReadmeBlob}\``,
				"",
				`${fence}diff`,
				readmeChanges.trimEnd(),
				fence,
			].join("\n");
		},
	);
	return [
		"The English READMEs below have changed since their Japanese translations were made.",
		`Once a translation follows its English README again, set its \`translatedFrom\` in \`${translationSourcesFile}\` to the value shown here.`,
		...sections,
	].join("\n\n");
}

function longestBacktickRun(text: string): number {
	return Math.max(0, ...(text.match(/`+/g) ?? []).map((run) => run.length));
}

async function requestGitHub({
	method = "GET",
	path,
	body,
}: {
	method?: string;
	path: string;
	body?: unknown;
}) {
	const response = await fetch(`${github.apiUrl}${path}`, {
		method,
		headers: {
			Accept: "application/vnd.github+json",
			Authorization: `Bearer ${github.token}`,
			"Content-Type": "application/json",
			"X-GitHub-Api-Version": "2022-11-28",
		},
		body: body === undefined ? undefined : JSON.stringify(body),
	});
	if (!response.ok) {
		throw new Error(
			`${method} ${path} failed with ${response.status}: ${await response.text()}`,
		);
	}
	return response.json();
}

function decodeBase64(content: string): string {
	return Buffer.from(content, "base64").toString("utf8");
}

function requireEnvironmentVariable(name: string): string {
	const value = process.env[name];
	if (value === undefined || value === "") {
		throw new Error(`${name} is not set`);
	}
	return value;
}
