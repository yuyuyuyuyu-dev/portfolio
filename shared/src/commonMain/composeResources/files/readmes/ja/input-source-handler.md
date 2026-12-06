# Input Source Handler

決まったキーボードショートカットで入力ソースを切り替える、macOS用のシンプルなユーティリティです。

- `Control + Shift + J` を `かな` キーに割り当てます。
- `Control + Shift + ;` を `英数` キーに割り当てます。

## インストール

```bash
# yuyuyuyuyu-devのHomebrew Tapを有効にする（初回のみ）
brew tap yuyuyuyuyu-dev/tap

# アプリをインストールする
brew install --cask input-source-handler
```

## 権限

このアプリは、キーボードイベントを横取りするために **アクセシビリティ** の権限を必要とします。

次の場所で、このアプリにアクセスを許可してください:

`システム設定` > `プライバシーとセキュリティ` > `アクセシビリティ`

## ライセンス

MIT License
