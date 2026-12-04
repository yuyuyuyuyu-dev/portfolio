# Uncompressed CD Ripper

[![CI](https://github.com/yuyuyuyuyu-dev/uncompressed-cd-ripper/actions/workflows/ci.yml/badge.svg)](https://github.com/yuyuyuyuyu-dev/uncompressed-cd-ripper/actions/workflows/ci.yml)

CDを無圧縮でリッピングするアプリです。メタデータの自動取得、セキュアリッピング（各トラックを複数回読み取って結果を比べ、リッピングしたデータを検証すること）、AccurateRipにも対応しています。

現在対応しているフォーマットは `FLAC Uncompressed` だけです。

<p align="center">
	<img width="800" alt="ドライブにディスクが入っていて、アルバム名とアーティスト名の欄が空で、トラックとその長さが並んでいるアプリの画面" src="https://github.com/user-attachments/assets/440ea6ff-fc2c-4894-9fed-997438989f2b" />
</p>

## インストール

[最新のリリース](https://github.com/yuyuyuyuyu-dev/uncompressed-cd-ripper/releases/latest)から、お使いのコンピューターに合ったファイルをダウンロードしてください。

| OS                         | ファイル        |
| -------------------------- | --------------- |
| Apple siliconを搭載したMac | `.dmg`          |
| x64のWindows               | `x64-setup.exe` |
| x86_64のLinux              | `.AppImage`     |

同じリリースには、`latest.json`、`.app.tar.gz`、いくつかの `.sig` ファイルも含まれています。これらはアプリが自分自身を更新するために使うものなので、無視してかまいません。

### macOS

このアプリは署名されていますが、有料のAppleデベロッパアカウントによる署名ではないため、初回はmacOSが開くのを拒否します。**システム設定** を開いて **プライバシーとセキュリティ** に移動し、このアプリについてのメッセージを見つけて、**このまま開く** を選んでください。macOSがこれを尋ねるのは一度だけです。

### WindowsとLinux

この2つのバージョンは、一度も試したことがありません。ビルドツールで作れるので用意していますが、私はこれらを動かせるWindowsやLinuxのマシンを持っていません。

ほかのインストーラーと同じようにファイルを開いてください。どちらも有料の証明書で署名されていないため、先にコンピューターから警告が出ることがあります。

### アップデート

アプリは起動するたびに新しいリリースがないかを確認し、インストールするかどうかを尋ねます。そのため、インストーラーをダウンロードするのは一度だけで済みます。

## ライセンス

[GNU General Public License v3.0 or later](https://github.com/yuyuyuyuyu-dev/uncompressed-cd-ripper/blob/main/LICENSE)

```text
Copyright (C) 2026  yu

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```
