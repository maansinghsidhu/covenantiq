# プライバシーポリシー — CovenantIQ

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (Maani Singh)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先:** support@northfieldsoftware.co.uk  

## 1. オフラインファーストアーキテクチャ
CovenantIQは、HOA CC&amp;Rドキュメント、規約ブックマーク、所有者メモ、違反是正タイムライン、コンプライアンスチェックリストを、Room SQLiteとDataStore Preferencesを使用してデバイス上にローカル保存します。コア機能にアカウントやインターネット接続は不要です。

## 2. オプションのクラウド同期 (CovenantIQ Pro)
設定でGoogle Credential Managerによるサインインを選択した場合、CovenantIQは分離されたFirebase Identity Platformテナント (covenantiq-n4y1j) とCloud Firestoreデータベース (covenantiq) を使用して、ユーザーID (/users/{uid}/...) のもとで複数端末間のプロパティバインダーを同期します。いつでもサインアウト可能です。

## 3. オプションのAI罰金通知エクスアミナー (CovenantIQ Pro)
オンライン時に**通知をクロスチェック**をタップすると、送信した違反通知のテキスト/画像と関連するCC&amp;R抜粋のみがFirebase AI Logic (gemini-2.5-flash) に送信され、コンプライアンス要約と理事会回答レター案が生成されます。オフライン時は、ネットワーク通信なしでローカルルールマッチングを実行します。

## 4. 決済とデータ保持
アプリ内サブスクリプションはGoogle Play Billingにより安全に処理されます。CovenantIQにはサードパーティの広告ネットワークやトラッカーは含まれません。クラウド同期されたレコードの削除をリクエストするには、support@northfieldsoftware.co.uk までご連絡ください。
