# CovenantIQ — オフラインHOA CC&amp;R規約検索 & コンプライアンス手帳

100ページに及ぶHOA CC&amp;R、規約、建築ガイドラインをオフラインで数秒以内に検索し、法定の違反是正期間やARC自動承認カウント다운を計算し、マルチモーダルGemini 2.5 FlashでHOAの罰金通知をクロスチェックします。

## 主な機能
- **オフライン全文CC&amp;R検索:** 駐車、ペット、賃貸、太陽光・EV、ARC、罰金に関する SQLite FTS4 索引付き検索（ログイン不要・広告なし）。
- **インタラクティブな是正タイムライン:** Compose Canvasによる日々のペナルティ累積、是正期限、ARC自動承認マイルストーンのトラッキング。
- **コンプライアンス & 証拠チェックリスト:** タイムスタンプ付き写真や配達証明の管理、CSV/PDFエクスポート。
- **ネイティブAndroidスーパーパワー:** Glanceホーム画面ウィジェット、クイック設定タイル、アプショートカット。
- **CovenantIQ Pro (Google Play Billing):** Gemini 2.5 Flashマルチモーダル罰金通知エクスアミナー、ARC PDFパケット、マルチプロパティ比較、Cloud Firestore同期。

## ソースからのビルド
`ash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
`

## プライバシー & オープンソース
コア検索、タイムライン計算、ブックマークはデバイス上で100%オフライン動作します。[PRIVACY_POLICY.ja.md](PRIVACY_POLICY.ja.md) を参照してください。
