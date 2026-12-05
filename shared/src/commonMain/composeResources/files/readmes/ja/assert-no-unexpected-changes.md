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
# ${checkout-latest-version} と ${this-action-latest-version} は、`v1` のような最新のバージョン番号に置き換えてください。
runs-on: ubuntu-latest # Linuxのランナーである必要があります。
steps:
  - uses: actions/checkout@${checkout-latest-version}
  - uses: yuyuyuyuyu-dev/assert-no-unexpected-changes@${this-action-latest-version}
    with:
      arrange: | # 省略可。`sh` で実行されます。ここでの変更はチェックされません。
        some-setup-commands
        for-example-install-the-dependencies
        build-the-thing
        or-anything-else
      act: | # `sh` で実行されます。ここでの変更がチェックされます。
        some-commands-to-verify
        for-example-run-tests
        ./the-built-executable
        or-anything-else
      allowlist: | # 省略可。変更されてもよい絶対パスを1行に1つずつ書きます。`*` は `/` にもマッチします。
        /this/path/alone
        /everything/below/this/*
      workdir: /path/to/workdir # 省略可。デフォルトは `/workdir` です。この下の変更はチェックされません。
      image: some-image:a-tag # 省略可。デフォルトはUbuntuです。コピーしたワークスペースを変更するため、rootで実行される必要があります。
```

## ライセンス

[MIT](https://github.com/yuyuyuyuyu-dev/assert-no-unexpected-changes/blob/main/LICENSE)
