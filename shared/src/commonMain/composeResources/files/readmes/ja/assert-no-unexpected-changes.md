# assert-no-unexpected-changes

デスクトップアプリやCLIツールなど、どんなものでも予期しない変更を加えないことを確かめるアクションです。

**目次**

- [なぜ作ったのか](#なぜ作ったのか)
- [できること](#できること)
- [使い方](#使い方)
- [ライセンス](#ライセンス)

## なぜ作ったのか

このGitHub Actionは、AIが書いたコードを中身の見えないものとして扱ったまま、そのコードが「おかしなこと」をしないことを確かめるために作りました。

デスクトップアプリを作ったことをSNSに投稿しようとしたとき、ある考えが頭をよぎって手が止まりました。AIが作ったと言えば、自分のマシンに何かおかしなことをされるのではと心配する人がいるだろう、と。そこで「おかしなこと」とは実際には何なのかを考えてみて、最初に思い浮かんだのが、知らないうちにファイルを消されたり書き換えられたりすることでした。それを検出してくれるものは見当たらず、ないなら作ってしまえばいいので、このアクションを書きました。

## できること

このアクションは、2つのDockerコンテナを用意します。一方では `arrange` フェーズだけを、もう一方では `arrange` と `act` の両方のフェーズを実行します。より正確には、`image` をベースにして、ワークスペース（`GITHUB_WORKSPACE`）を `COPY` で `workdir` にコピーし、`arrange` フェーズを実行するDockerfileを書いて、そこからイメージをビルドします。そのイメージから2つのコンテナを起動し、片方でだけ `act` フェーズを実行して、両方で `docker diff` を実行します。そして、2つのコンテナの差分を `allowlist` と照らし合わせて、違反を検出します。違反があると、ステップは次のようなエラーで失敗します:

```text
Error: 2 change(s) outside the allowlist
A /unexpected
D /expected
```

`A` は作成、`C` は変更、`D` は削除を表します。

## 使い方

```yaml
# Please replace ${checkout-latest-version} and ${this-action-latest-version} with the latest version numbers, such as `v1`.
runs-on: ubuntu-latest # Must be a Linux runner.
steps:
  - uses: actions/checkout@${checkout-latest-version}
  - uses: yuyuyuyuyu-dev/assert-no-unexpected-changes@${this-action-latest-version}
    with:
      arrange: | # Optional. Run in `sh`. Its changes are not checked.
        some-setup-commands
        for-example-install-the-dependencies
        build-the-thing
        or-anything-else
      act: | # Run in `sh`. Its changes are checked.
        some-commands-to-verify
        for-example-run-tests
        ./the-built-executable
        or-anything-else
      allowlist: | # Optional. Absolute paths that may change, one per line. `*` also matches `/`.
        /this/path/alone
        /everything/below/this/*
      workdir: /path/to/workdir # Optional. Defaults to `/workdir`. Changes under it are not checked.
      image: some-image:a-tag # Optional. Defaults to Ubuntu. Must run as root to change the copied workspace.
```

## ライセンス

[MIT](https://github.com/yuyuyuyuyu-dev/assert-no-unexpected-changes/blob/main/LICENSE)
