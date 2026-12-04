# @yuyuyuyuyu-dev/html2pdf

`@yuyuyuyuyu-dev/html2pdf` は、Chromiumを使ってHTMLをPDFに変換します。

## 必要なもの

Node.js、Chromium

**例**

```bash
pkg install -y x11-repo
pkg install -y nodejs chromium
```

## 使い方

```bash
npx @yuyuyuyuyu-dev/html2pdf --chromium-path {Chromium path} --src {Source HTML file path} --dest {Destination PDF path}
```

**例**

```bash
npx @yuyuyuyuyu-dev/html2pdf --chromium-path "$(type -p chromium-browser)" --src ~/storage/downloads/index.html --dest ~/storage/downloads/output.pdf
```

## ライセンス

MIT License
