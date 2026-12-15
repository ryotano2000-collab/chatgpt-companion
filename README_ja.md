# ChatGPT Companion (Android)

Galaxy / Android向けのフローティングアバター試作アプリです。

## 実装済み
- Androidの「他のアプリの上に重ねて表示」機能でアバターを表示
- ドラッグで画面内を移動
- タップで6種類の表情画像を切り替え
- アプリから表示・非表示を操作
- 常駐通知を表示

## 重要な制限
- ChatGPT公式アプリの内部に組み込むものではなく、独立したAndroidアプリです。
- ChatGPTの会話内容を読み取る機能や、会話に応じた自動表情変更はありません。
- Androidの設定・省電力機能により、長時間の表示が停止されることがあります。
- このプロジェクトは試作版です。実機テストは未実施です。

## APKを自動生成する方法（PCにAndroid Studioがなくても可）
1. GitHubにログインし、新しい空のリポジトリを作成します。
2. このZIPを展開し、中身をすべてリポジトリのルートにアップロードして `main` ブランチにコミットします。
3. GitHubリポジトリの **Actions** タブを開きます。
4. **Build Android APK** を選び、**Run workflow** を押します。
5. ビルド完了後、実行結果の **Artifacts** にある `ChatGPT-Companion-debug` をダウンロードします。
6. ZIPを展開し、中の `app-debug.apk` をGalaxyに転送してインストールします。

ワークフローは push 時にも自動実行されます。APKはGitHub Actionsの実行結果から取得できます。

## Galaxyへのインストール
1. GalaxyでAPKを開きます。
2. 求められた場合は、ファイルを開いたアプリに「不明なアプリのインストール」を許可します。
3. インストール後、ChatGPT Companionを起動します。
4. 「オーバーレイ権限を設定」を押し、Android設定で「他のアプリの上に重ねて表示」を許可します。
5. アプリに戻り「アバターを表示」を押します。

## 操作
- ドラッグ：位置移動
- タップ：表情切り替え
- Companionアプリの「アバターを非表示」：終了

## ビルド構成
- Kotlin
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- compileSdk 35 / targetSdk 35 / minSdk 26
