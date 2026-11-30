# update-compose-multiplatform

Compose Multiplatformプロジェクトのバージョンカタログを、Compose Multiplatformに合わせる必要のあるライブラリやJSとWasmのロックファイルと一緒に、最新に保つ再利用可能なワークフローです。

## 目次

- [なぜ作ったのか](#なぜ作ったのか)
- [できること](#できること)
- [使い方](#使い方)
- [ライセンス](#ライセンス)

## なぜ作ったのか

自作のCompose MultiplatformアプリをDependabotやRenovateで保守していたところ、それらがこうしたプロジェクトには合わないことを知りました。Compose Multiplatformの周辺ライブラリは、最新バージョンへ上げるのではなく、Compose Multiplatform本体に合わせて選ぶ必要があります。新しいKotlinはJSのロックファイルを更新するまでビルドを壊し、npmを使うプロジェクトでは新しいCompose MultiplatformもJSとWasmのロックファイルについて同じことをします。ロックファイルの更新が必要なのはKotlinとCompose Multiplatformだけですが、DependabotもRenovateもロックファイルを更新しないので、Kotlinもこのワークフローに任せる必要があります。いくつものライブラリをそれらのツールから外してもらう代わりに、このワークフローがバージョンカタログ全体を引き受けます。

## できること

実行のたびに、デフォルトブランチの `gradle/libs.versions.toml` を読み、次のことを行います:

- Compose Multiplatformを[CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md)にある最新の安定版へ、CHANGELOGがそれと組み合わせているライブラリをそのリリースに載っているバージョンへ上げます。
- それ以外のすべてのライブラリとプラグインを、Maven Central、GoogleのMavenリポジトリ、またはGradle Plugin Portalにある最新バージョンへ上げます。
- 安定版は安定版のまま保ちます。プレリリースは、同じバージョンのより新しいプレリリースか、安定版へ上げます。
- どの依存関係を更新したかにかかわらず、プロジェクトにあるロックファイルを更新します: `kotlin-js-store/yarn.lock`、`kotlin-js-store/wasm/yarn.lock`、`kotlin-js-store/package-lock.json`、`kotlin-js-store/wasm/package-lock.json`。
- 変更を含むプルリクエストを作成します。自動マージを有効にした場合は、自動でマージしてよい更新を、自動マージを有効にした2つ目のプルリクエストに分けます。

## 使い方

### 前提条件

- リポジトリのコンテンツとプルリクエストへの読み取り・書き込み権限を持ち、そのリポジトリにインストールされたGitHub App。ワークフローはこのアプリとしてプルリクエストを作成します。
- リポジトリの変数として保存した、アプリのクライアントID
- リポジトリのシークレットとして保存した、アプリの秘密鍵

例えばRenovateのプルリクエストで自動マージを有効にするためのアプリなど、既にそのようなアプリがあれば、ここでも使えます。これらを用意するには、GitHubのドキュメントの[Authenticating with a GitHub App](https://docs.github.com/en/apps/creating-github-apps/authenticating-with-a-github-app/making-authenticated-api-requests-with-a-github-app-in-a-github-actions-workflow#authenticating-with-a-github-app)に従ってください。

ワークフローは、ロックファイルを更新するために、リポジトリを読み取ることしかできないジョブでプロジェクトの `./gradlew` を実行します。アプリのトークンを持つジョブはプロジェクトのビルドを一切実行せず、最初のジョブからはバージョンカタログとロックファイル以外を受け取りません。

このワークフローと競合するプルリクエストを作らせないよう、DependabotやRenovateにバージョンカタログを更新させないようにしてください。

### インストール

次のファイルを `.github/workflows/update-compose-multiplatform.yml` としてリポジトリに追加してください:

```yaml
name: Update Compose Multiplatform
on:
  schedule:
    - cron: "31 7 * * *"
  workflow_dispatch:
permissions: {}
jobs:
  update-compose-multiplatform:
    permissions:
      contents: read
    uses: yuyuyuyuyu-dev/update-compose-multiplatform/.github/workflows/update-compose-multiplatform.yml@<version>
    with:
      app-client-id: ${{ vars.<PULL_REQUEST_APP_CLIENT_ID> }}
    secrets:
      app-private-key: ${{ secrets.<PULL_REQUEST_APP_PRIVATE_KEY> }}
```

ファイル内の次の部分を置き換えてください:

- `<version>` を、使用するこのワークフローのバージョン（`v1` など）に置き換えます。
- `<PULL_REQUEST_APP_CLIENT_ID>` と `<PULL_REQUEST_APP_PRIVATE_KEY>` を、自分の変数とシークレットの名前に置き換えます。

`contents: read` 権限により、ロックファイルを更新するジョブがリポジトリをチェックアウトできます。

このファイルは毎日UTC 7:31にワークフローを実行します。別の時刻に実行するには、[GitHub Actionsのドキュメント](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows#schedule)でスケジュールの書き方を参照してください。

### オプション

自動マージを有効にする、リポジトリのルートにないプロジェクトを更新する、または別のJDKでGradleを実行するには、ファイルの `with` の下に入力を追加します。すべてのオプションを有効にすると、その部分は次のようになります:

```yaml
with:
  app-client-id: ${{ vars.<PULL_REQUEST_APP_CLIENT_ID> }}
  auto-merge: squash
  auto-merge-update-types: minor,patch
  project-directory-to-update: example
  jdk-distribution: temurin
  jdk-version: "17"
```

### 入力

| 名前                          | デフォルト | 説明                                                                                                                                                                                                      |
| ----------------------------- | ---------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `app-client-id`               |            | 必須。プルリクエストを作成するGitHub AppのクライアントID。                                                                                                                                                |
| `auto-merge`                  | `disable`  | 自動マージを有効にする際のマージ方法。`squash`、`merge`、`rebase` のいずれかです。`disable` の場合は自動マージを有効にせず、すべての更新を1つのプルリクエストにまとめます。                               |
| `auto-merge-update-types`     |            | 自動マージを有効にする更新の種類。`major`、`minor`、`patch` をカンマ区切りで指定します。`auto-merge` が `disable` でない場合は必須です。                                                                  |
| `project-directory-to-update` | `.`        | 最新に保つCompose Multiplatformプロジェクトのディレクトリ。リポジトリのルートからの相対パスで指定します。プロジェクトがルートにない場合に設定します。                                                     |
| `jdk-distribution`            | `zulu`     | Gradleを実行するJDKのディストリビューション。[actions/setup-java](https://github.com/actions/setup-java)での名前で指定します。デフォルトはCompose Multiplatformのプロジェクトウィザードに合わせています。 |
| `jdk-version`                 | `21`       | Gradleを実行するJDKのバージョン。ワークフロー自身のGradleビルドもこのJDKで実行するため、17以降である必要があります。                                                                                      |

### シークレット

| 名前              | 説明                                               |
| ----------------- | -------------------------------------------------- |
| `app-private-key` | 必須。プルリクエストを作成するGitHub Appの秘密鍵。 |

## ライセンス

[MIT](LICENSE)
