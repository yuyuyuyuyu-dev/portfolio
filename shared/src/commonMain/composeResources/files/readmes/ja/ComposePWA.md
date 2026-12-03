# ComposePWA

[![Publish](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/publish.yml/badge.svg)](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/publish.yml)
[![CI](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/ci.yml/badge.svg)](https://github.com/yuyuyuyuyu-dev/ComposePWA/actions/workflows/ci.yml)
<a href="https://jetc.dev/issues/273.html"><img src="https://img.shields.io/badge/As_Seen_In-jetc.dev_Newsletter_Issue_%23273-blue?logo=Jetpack+Compose&amp;logoColor=white" alt="As Seen In - jetc.dev Newsletter Issue #273"></a>

Compose Multiplatform製のWebアプリを、プログレッシブウェブアプリ（PWA）としてビルドするGradleプラグインです。

## 目次

- [なぜ作ったのか](#なぜ作ったのか)
- [できること](#できること)
- [使い方](#使い方)
- [依存関係と謝辞](#依存関係と謝辞)
- [コントリビュート](#コントリビュート)
- [ライセンス](#ライセンス)

## なぜ作ったのか

初めて作ったCompose Multiplatform製WebアプリをPWAにしたとき、ビルドのたびに `workbox` コマンドを実行したくなかったので、それを自動化するGradleタスクを書きました。しかし2つ目のアプリを作ったとき、新しいWebアプリを作るたびにそのタスクをコピー＆ペーストして、それぞれを別々にメンテナンスするのは避けたいと思いました。そこで、このプラグインを作りました。

## できること

`wasmJsBrowserDistribution` タスクか `jsBrowserDistribution` タスクを実行すると、WebアプリをPWAにするのに必要なことを、このプラグインがすべて行います。ビルドの前には、必要なのに足りないリソースファイルと設定ファイルを自動で作り、`index.html` に必要なタグを追加します。ビルドの後には、サービスワーカーを作ります。リソースファイルは `manifest.json`、`registerServiceWorker.js`、`icons/*` で、`index.html` と同じ場所に作られます。設定ファイルは `workbox-config-for-wasm.js` か `workbox-config-for-js.js` で、プロジェクトのディレクトリ直下に作られます。設定ファイルは、そのまま `workbox-cli generateSW` コマンドに渡されます。サービスワーカーはビルドのたびに作り直す必要があるため、ビルドの出力先ディレクトリに直接生成されます。

## 使い方

### 必要なもの

- Node.js（作者は [Volta](https://volta.sh/) を使ってNode.jsをインストールしています）

### インストール

gradle/libs.versions.toml

```toml
[versions]
composePwa = "x.x.x" # Please replace with the latest version.

[plugins]
composePwa = { id = "dev.yuyuyuyuyu.composepwa", version.ref = "composePwa" }
```

webApp/build.gradle.kts

```kotlin
plugins {
    alias(libs.plugins.composePwa)
}
```

### 実行方法

プラグインを適用して、いつもどおり `wasmJsBrowserDistribution` タスクか `jsBrowserDistribution` タスクを実行するだけです。

```bash
./gradlew :webApp:wasmJsBrowserDistribution
```

または

```bash
./gradlew :webApp:jsBrowserDistribution
```

PWAは `webApp/build/dist/wasmJs/productionExecutable` か `webApp/build/dist/js/productionExecutable` に生成されます。

### カスタマイズ方法

次のファイルを編集すると、PWAをカスタマイズできます:

- `workbox-config-for-wasm.js` / `workbox-config-for-js.js`
- `manifest.json`（デフォルトでは `index.html` と同じ場所）
- `icons/*`（デフォルトでは `index.html` と同じ場所）

### ヒント

#### GitHub Pagesにデプロイする

PWAをGitHub PagesにデプロイするGitHub Actionsワークフローのサンプルは、こちらにあります:

[.github/workflows/deploy-to-github-pages-as-pwa.yml](https://github.com/yuyuyuyuyu-dev/ComposePWA/blob/main/.github/workflows/deploy-to-github-pages-as-pwa.yml)

実際に動いている例は、こちらで確認できます:

<https://compose-pwa-example.yuyuyuyuyu.dev>

#### 独自のアイコン

自分のアイコンからPWA用のアイコンを生成したい場合は、次のように [ngx-pwa-icons](https://github.com/pverhaert/ngx-pwa-icons) を使えます。

```bash
npx ngx-pwa-icons
```

## 依存関係と謝辞

このプラグインは、次のオープンソースプロジェクトに依存しています。<br />
これらのプロジェクトに感謝します！

- [Jsoup](https://jsoup.org/)（MIT License）- HTMLファイルの書き換えに使っています。
- [Node Gradle Plugin](https://github.com/node-gradle/gradle-node-plugin)（Apache License 2.0）- `npx` コマンドの呼び出しに使っています。
- [Workbox](https://developer.chrome.com/docs/workbox) / `workbox-cli`（MIT License）- `npx` 経由で、PWAのサービスワーカーの生成に使っています。

## コントリビュート

- **バグ報告とバグ修正のPRは大歓迎です。**
- **新しい機能を考えている場合は、まずissueを立ててください。** コードを書く前に話し合いたいと思っています。「PWA化を手間なくする」という目標に合うかを確かめたいのと、このプロジェクトで何を扱うかをまだ考えている途中だからです。
- **新しい機能にはテストを付けてください。** 後で何かが壊れたとき、本来どう動くべきかを、私の記憶ではなくテストが示せるようにするためです。

プルリクエストを開く前に、自動修正ツールを実行して、CIのチェックが通ることを確認してください:

```bash
npm ci
npm run format
npm run lint
./gradlew ktlintFormat versionCatalogFormat
```

CIのチェックが実行する内容は、すべて [.github/workflows/ci.yml](https://github.com/yuyuyuyuyu-dev/ComposePWA/blob/main/.github/workflows/ci.yml) で確認できます。

## ライセンス

Apache License 2.0

```text
Copyright 2025 yu

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
