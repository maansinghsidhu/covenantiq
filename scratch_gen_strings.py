import os

base = r'd:\App Factory\apps\covenantiq'

locales = {
    'it': {
        'strings': {
            'app_name': 'CovenantIQ',
            'app_subtitle': 'Registro Civico CC&amp;R HOA',
            'widget_label': 'Scadenza CovenantIQ',
            'widget_description': 'Traccia le finestre di correzione delle violazioni HOA e le scadenze di approvazione ARC.',
            'widget_loading_subtitle': 'Caricamento scadenza correzione...',
            'widget_no_active_case': 'Tutto regolare — nessuna finestra attiva',
            'widget_days_left_format': '%1$d giorni rimanenti',
            'widget_overdue_format': '%1$d giorni di ritardo',
            'tile_label': 'Ricerca Rapida CC&amp;R',
            'shortcut_search_short': 'Cerca CC&amp;R',
            'shortcut_search_long': 'Cerca statuti HOA indicizzati offline',
            'shortcut_compliance_short': 'Cronologia Correzione',
            'shortcut_compliance_long': 'Controlla finestra violazione e checklist ARC',
            'shortcut_ai_short': 'Verifica Multe',
            'shortcut_ai_long': 'Analizza avviso di multa HOA con intelligenza artificiale',
            'nav_rule_deck': 'Regolamento',
            'nav_compliance': 'Conformità',
            'nav_ai_binder': 'IA e Raccoglitore',
            'cd_settings': 'Apri impostazioni e sincronizzazione cloud',
            'cd_clear_search': 'Cancella ricerca regole',
            'cd_bookmark_rule': 'Attiva/disattiva segnalibro regola',
            'cd_close_sheet': 'Chiudi pannello',
            'cd_property_switcher': 'Cambia raccoglitore proprietà HOA',
            'cd_pro_badge': 'Funzione Pro',
            'cd_checklist_toggle': 'Attiva/disattiva punto di conformità',
            'search_placeholder': 'Cerca CC&amp;R, parcheggio, solare, STR, §4.2...',
            'filter_all': 'Tutte le Regole',
            'filter_parking': 'Parcheggio',
            'filter_pets': 'Animali',
            'filter_rentals': 'Affitti/STR',
            'filter_solar_ev': 'Solare ed EV',
            'filter_arc': 'ARC e Colori',
            'filter_fines': 'Multe e Utenze',
            'filter_bookmarked_only': 'Segnalati',
            'rule_count_format': '%1$d sezioni indicizzate',
            'empty_rules_title': 'Nessuna sezione corrispondente',
            'empty_rules_body': 'Prova parole chiave come parcheggio, solare, locazione, recinzione o importa il PDF CC&amp;R HOA.',
            'action_reset_filters': 'Reimposta Filtri',
            'action_import_ccr': 'Importa PDF CC&amp;R',
            'action_export_markdown': 'Esporta Estratti (.md)',
            'action_log_violation': 'Traccia Violazione / ARC',
            'action_save_note': 'Salva Nota Proprietario',
            'note_input_label': 'Nota Proprietario in Linguaggio Semplice',
            'note_input_hint': 'es., Confermato con il consiglio il 12 ott che i pass ospiti durano 72h',
            'rule_detail_statutory_tag': 'Controllo Sovrapposizione Statutaria',
            'compliance_header': 'Cronologia Correzione Violazioni e ARC',
            'compliance_new_case': 'Nuovo Avviso / ARC',
            'compliance_scrub_hint': 'Trascina o tocca la cronologia per ispezionare le multe giornaliere',
            'compliance_day_format': 'Giorno D+%1$d',
            'compliance_accrued_fine_format': 'Multa Maturata: $%1$d',
            'compliance_status_in_cure': 'Entro la Finestra di Correzione Statutaria',
            'compliance_status_hearing': 'Udienza Fissata — Correggi Ora',
            'compliance_status_escalating': 'Penale in Accumulo Giornaliero',
            'compliance_status_arc_deemed': 'Idoneo per Approvazione Automatica ARC',
            'compliance_checklist_title': 'Checklist di Conformità e Contesa',
            'compliance_checklist_progress_format': '%1$d di %2$d passaggi completati',
            'compliance_export_csv': 'Esporta Registro (.csv)',
            'compliance_export_pdf': 'Esporta PDF ARC/Contesa (Pro)',
            'new_case_title': 'Aggiungi Violazione o Pratica ARC',
            'case_title_label': 'Titolo Pratica',
            'case_section_label': 'Sezione CC&amp;R Citata',
            'case_type_violation': 'Finestra di Correzione Violazione',
            'case_type_arc': 'Scadenza Approvazione Automatica ARC',
            'case_cure_days_label': 'Finestra di Correzione / Revisione (Giorni)',
            'case_daily_fine_label': 'Multa Giornaliera Dopo la Scadenza ($)',
            'case_save_action': 'Crea Pratica',
            'action_cancel': 'Annulla',
            'action_delete_case': 'Elimina Pratica',
            'ai_examiner_title': 'Esaminatore Avvisi di Multa IA',
            'ai_examiner_subtitle': 'Inquadra o carica l\'avviso HOA per verificare le sezioni citate',
            'ai_notice_input_label': 'Testo o Foto dell\'Avviso HOA',
            'ai_notice_placeholder': 'Incolla il testo dell\'avviso o carica la foto...',
            'ai_btn_snap_photo': 'Scatta Foto Avviso',
            'ai_btn_pick_image': 'Carica Immagine',
            'ai_btn_load_sample': 'Carica Esempio',
            'ai_btn_analyze': 'Esamina con IA (Gemini Flash)',
            'ai_analyzing': 'Analisi sezioni CC&amp;R in corso...',
            'ai_result_summary': 'Riepilogo Analisi',
            'ai_result_citations': 'Citazioni CC&amp;R Verificate',
            'ai_result_letter': 'Bozza Lettera di Risposta al Consiglio',
            'ai_btn_copy_letter': 'Copia Bozza Lettera',
            'ai_badge_live_gemini': 'Gemini 2.5 Flash Attivo',
            'ai_badge_offline_preview': 'Anteprima Regole Locali Offline',
            'binder_tools_title': 'Strumenti Raccoglitore e Proprietà',
            'compare_properties_title': 'Confronta Proprietà HOA',
            'add_property_label': 'Aggiungi Proprietà / Indirizzo',
            'settings_title': 'Impostazioni e Sincronizzazione',
            'settings_tier_free': 'Versione Gratuita (Raccoglitore Locale Base)',
            'settings_tier_pro': 'CovenantIQ Pro Attivo',
            'settings_upgrade_cta': 'Passa a Pro per Sincronizzazione Cloud e IA',
            'settings_dynamic_color': 'Colore Dinamico Material You',
            'settings_dynamic_color_sub': 'Tinta l\'interfaccia con i colori del sistema',
            'settings_cloud_sync_title': 'Sincronizzazione Cloud Famiglia',
            'settings_cloud_sync_sub': 'Sincronizza i raccoglitori su tutti i dispositivi con Google',
            'settings_sign_in_google': 'Accedi con Google',
            'settings_sign_out': 'Esci',
            'settings_sync_now': 'Sincronizza Ora',
            'settings_pro_preview_toggle': 'Simula Anteprima Pro',
            'settings_pro_preview_sub': 'Testa le funzioni Pro prima di sbloccarle',
            'paywall_title': 'Sblocca CovenantIQ Pro',
            'paywall_subtitle': 'Ottieni l\'esaminatore di multe IA Gemini Flash, pacchetti PDF ARC e sincronizzazione cloud.',
            'paywall_monthly': 'Mensile — $1.99 / mese',
            'paywall_yearly': 'Annuale — $14.99 / anno (Risparmia 37%)',
            'paywall_lifetime': 'A Vita — $39.99 (Accesso Definitivo)',
            'paywall_restore': 'Ripristina Acquisti',
            'paywall_billing_offline': 'Google Play Billing non disponibile in modalità offline',
            'feedback_note_saved': 'Nota del proprietario salvata con successo',
            'feedback_exported_file': 'Esportazione completata: %1$s',
            'feedback_import_success': 'CC&amp;R importato e indicizzato con successo',
            'feedback_import_error': 'Impossibile leggere il file PDF CC&amp;R',
            'feedback_copied': 'Copiato negli appunti',
            'feedback_sync_complete': 'Sincronizzazione cloud completata',
            'feedback_sync_local_only': 'Modalità locale attiva — nessun account collegato'
        },
        'fastlane': {
            'title': 'CovenantIQ: Regole HOA & IA',
            'short_description': 'Cerca regolamenti HOA offline, calcola finestre di multa e analizza avvisi con IA.',
            'full_description': '''CovenantIQ è il compagno definitivo per i proprietari di immobili in comunità amministrate da HOA (Homeowners Association). Gestisci le tue regole CC&amp;R, monitora le scadenze di correzione delle violazioni e difenditi dalle multe ingiuste con l'intelligenza artificiale.

FUNZIONALITÀ PRINCIPALI
• Ricerca Testuale CC&amp;R Offline: Motore di ricerca full-text SQLite FTS4 per statuti, regolamenti e linee guida ARC senza bisogno di connessione internet.
• Cronologia Interattiva di Correzione e Sanzioni: Monitora giorno per giorno i termini di correzione statutaria, le date delle udienze del consiglio e i countdown ARC di 45 giorni.
• Checklist di Conformità e Prove: Tieni traccia di foto con timestamp, campioni di vernice e ricevute raccomandate con esportazione in CSV e Markdown.
• Segnalibri e Note del Proprietario: Salva le sezioni chiave con note in linguaggio semplice e avvia la ricerca immediata tramite Widget Home Screen o Tile Rapido.

COVENANTIQ PRO
• Esaminatore Avvisi di Multa Multimodale (Gemini 2.5 Flash): Inquadra o carica un avviso di violazione per verificare le sezioni citate e generare una bozza di risposta formale.
• Pacchetto PDF ARC e Prove di Contesa: Esporta un dossier PDF strutturato per le riunioni del consiglio.
• Sincronizzazione Cloud e Multi-Proprietà: Confronta le regole di più proprietà e sincronizza i raccoglitori su tutti i tuoi dispositivi.

GARANZIA DI PRIVACY
I tuoi documenti rimangono sul tuo dispositivo per impostazione predefinita. Zero pubblicità e zero traccianti.''',
            'changelog': 'Prima release 1.0.0 di CovenantIQ: ricerca offline FTS4 CC&amp;R, cronologia interattiva di correzione delle violazioni, checklist ARC, widget Glance, tile rapido, abbonamenti Pro e esaminatore multe Gemini 2.5 Flash.'
        }
    },
    'ja': {
        'strings': {
            'app_name': 'CovenantIQ',
            'app_subtitle': 'HOA CC&amp;R 規約・コンプライアンス手帳',
            'widget_label': 'CovenantIQ 期限トラッカー',
            'widget_description': 'HOAの違反是正期間およびARC建築承認の期限を追跡します。',
            'widget_loading_subtitle': '是正期限を読み込み中...',
            'widget_no_active_case': 'すべて正常 — アクティブな期限はありません',
            'widget_days_left_format': '残り %1$d 日',
            'widget_overdue_format': '是正期限から %1$d 日経過',
            'tile_label': 'クイック CC&amp;R 検索',
            'shortcut_search_short': 'CC&amp;R を検索',
            'shortcut_search_long': 'オフラインでインデックスされたHOA規約を検索',
            'shortcut_compliance_short': '是正タイムライン',
            'shortcut_compliance_long': '違反是正期間とARCチェックリストを確認',
            'shortcut_ai_short': '罰金チェック',
            'shortcut_ai_long': 'AIでHOAの罰金通知をクロスチェック',
            'nav_rule_deck': '規約一覧',
            'nav_compliance': 'コンプライアンス',
            'nav_ai_binder': 'AI &amp; バインダー',
            'cd_settings': '設定とクラウド同期を開く',
            'cd_clear_search': '規約検索をクリア',
            'cd_bookmark_rule': '規約のブックマークを切り替え',
            'cd_close_sheet': 'パネルを閉じる',
            'cd_property_switcher': 'HOA物件バインダーを切り替え',
            'cd_pro_badge': 'Pro 機能',
            'cd_checklist_toggle': 'コンプライアンス項目を切り替え',
            'search_placeholder': 'CC&amp;R、駐車、太陽光、民泊、§4.2 を検索...',
            'filter_all': 'すべての規約',
            'filter_parking': '駐車',
            'filter_pets': 'ペット',
            'filter_rentals': '賃貸/民泊',
            'filter_solar_ev': '太陽光・EV',
            'filter_arc': 'ARC・塗装',
            'filter_fines': '罰金・聴聞会',
            'filter_bookmarked_only': 'ブックマーク',
            'rule_count_format': '%1$d 件のインデックス済み条項',
            'empty_rules_title': '一致する条項がありません',
            'empty_rules_body': '駐車、太陽光、賃貸、フェンスなどのキーワードで検索するか、HOA CC&amp;R PDFをインポートしてください。',
            'action_reset_filters': 'フィルターをリセット',
            'action_import_ccr': 'CC&amp;R PDFをインポート',
            'action_export_markdown': '抜粋をエクスポート (.md)',
            'action_log_violation': '違反 / ARC を記録',
            'action_save_note': '所有者メモを保存',
            'note_input_label': '分かりやすい所有者メモ',
            'note_input_hint': '例: ゲストパスの有効期限が72時間であると10月12日に理事会で確認済み',
            'rule_detail_statutory_tag': '法定優先チェック',
            'compliance_header': '違反是正 &amp; ARC タイムライン',
            'compliance_new_case': '新規通知 / ARC',
            'compliance_scrub_hint': 'タイムラインをドラッグまたはタップして日々の罰金累積を確認',
            'compliance_day_format': 'D+%1$d 日目',
            'compliance_accrued_fine_format': '累積罰金: $%1$d',
            'compliance_status_in_cure': '法定是正期間内',
            'compliance_status_hearing': '聴聞会予定 — 今すぐ是正',
            'compliance_status_escalating': 'ペナルティが毎日加算中',
            'compliance_status_arc_deemed': 'ARC自動承認の対象',
            'compliance_checklist_title': 'コンプライアンス &amp; 異議申し立てチェックリスト',
            'compliance_checklist_progress_format': '%2$d ステップ中 %1$d 完了',
            'compliance_export_csv': 'ログをエクスポート (.csv)',
            'compliance_export_pdf': 'ARC/異議PDFをエクスポート (Pro)',
            'new_case_title': '違反またはARC申請の追加',
            'case_title_label': '件名・タイトル',
            'case_section_label': '引用された CC&amp;R 条項',
            'case_type_violation': '違反是正期間',
            'case_type_arc': 'ARCみなし承認カウントダウン',
            'case_cure_days_label': '是正 / 審査期間 (日)',
            'case_daily_fine_label': '期間経過後の日額罰金 ($)',
            'case_save_action': '案件を作成',
            'action_cancel': 'キャンセル',
            'action_delete_case': '案件を削除',
            'ai_examiner_title': 'AI 罰金通知エクスアミナー',
            'ai_examiner_subtitle': 'HOA通知を撮影またはアップロードして引用条項を検証',
            'ai_notice_input_label': 'HOA通知のテキストまたは写真',
            'ai_notice_placeholder': '通知のテキストを貼り付けるか、写真を読み込んでください...',
            'ai_btn_snap_photo': '通知を撮影',
            'ai_btn_pick_image': '画像を選択',
            'ai_btn_load_sample': 'サンプルを読込',
            'ai_btn_analyze': 'AIで分析 (Gemini Flash)',
            'ai_analyzing': 'CC&amp;R条項を分析中...',
            'ai_result_summary': '分析サマリー',
            'ai_result_citations': '検証された CC&amp;R 引用',
            'ai_result_letter': '理事会への回答レター案',
            'ai_btn_copy_letter': 'レター案をコピー',
            'ai_badge_live_gemini': 'Gemini 2.5 Flash 有効',
            'ai_badge_offline_preview': 'オフラインローカル規約プレビュー',
            'binder_tools_title': 'バインダー &amp; 物件ツール',
            'compare_properties_title': 'HOA物件の比較',
            'add_property_label': '物件 / 住所を追加',
            'settings_title': '設定 &amp; クラウド同期',
            'settings_tier_free': '無料版 (基本ローカルバインダー)',
            'settings_tier_pro': 'CovenantIQ Pro 有効',
            'settings_upgrade_cta': 'クラウド同期とAI機能のためにProにアップグレード',
            'settings_dynamic_color': 'Material You ダイナミックカラー',
            'settings_dynamic_color_sub': 'システムカラーに合わせてUIを装飾',
            'settings_cloud_sync_title': 'ファミリークラウド同期',
            'settings_cloud_sync_sub': 'Googleアカウントで全端末のバインダーを同期',
            'settings_sign_in_google': 'Googleでサインイン',
            'settings_sign_out': 'サインアウト',
            'settings_sync_now': '今すぐ同期',
            'settings_pro_preview_toggle': 'Proプレビューをシミュレート',
            'settings_pro_preview_sub': 'Pro機能を事前にテスト',
            'paywall_title': 'CovenantIQ Pro のロック解除',
            'paywall_subtitle': 'Gemini Flash AI罰金エクスアミナー、ARC PDFパケット、クラウド同期を利用可能に。',
            'paywall_monthly': '月額 — $1.99 / 月',
            'paywall_yearly': '年額 — $14.99 / 年 (37%お得)',
            'paywall_lifetime': '買い切り — $39.99 (永続アクセス)',
            'paywall_restore': '購入を復元',
            'paywall_billing_offline': 'オフラインモードではGoogle Play Billingを利用できません',
            'feedback_note_saved': '所有者メモを保存しました',
            'feedback_exported_file': 'エクスポート完了: %1$s',
            'feedback_import_success': 'CC&amp;Rのインポートとインデックス作成が完了しました',
            'feedback_import_error': 'CC&amp;R PDFファイルを読み込めませんでした',
            'feedback_copied': 'クリップボードにコピーしました',
            'feedback_sync_complete': 'クラウド同期が完了しました',
            'feedback_sync_local_only': 'ローカルモード — アカウント未接続'
        },
        'fastlane': {
            'title': 'CovenantIQ: HOA規約 & AI監査',
            'short_description': 'オフラインでHOA規約を検索し、罰金期間やAI通知分析を行うアプリ。',
            'full_description': '''CovenantIQは、HOA（住宅所有者組合）コミュニティに暮らすオーナーのための決定版コンプライアンス・手帳アプリです。CC&amp;R規約の管理、違反是正期限の追跡、不当な罰金に対するAIクロスチェックを提供します。

主な機能
• オフライン全文CC&amp;R検索: SQLite FTS4による高速検索で、インターネット接続なしで規約やARCガイドラインを確認できます。
• インタラクティブな是正タイムライン: 法定の是正期間、理事会聴聞会、45日間のARC自動承認カウントダウンを日単位で追跡。
• コンプライアンス & 証拠チェックリスト: タイムスタンプ付き写真、色見本、配達証明の控えを管理し、CSVやMarkdownでエクスポート。
• ブックマーク & 所有者メモ: 重要な条項を分かりやすいメモと共に保存し、Glanceウィジェットやクイック設定から即座にアクセス。

COVENANTIQ PRO
• マルチモーダル罰金通知エクスアミナー (Gemini 2.5 Flash): 違反通知の写真を撮影して引用条項を検証し、理事会への回答文を自動作成。
• ARC & 異議申し立てPDFパケット: 組織的なPDF資料をエクスポート。
• 複数物件の比較 & クラウド同期: 複数のHOA規約を比較し、Googleアカウントで複数端末間で同期。

プライバシー第一
ドキュメントや是正スケジュールはデフォルトで端末内に保存されます。広告やトラッカーはありません。''',
            'changelog': 'CovenantIQ 初回リリース 1.0.0: オフラインFTS4 CC&amp;R検索、インタラクティブ是正タイムライン、ARCチェックリスト、Glanceウィジェット、クイック設定タイル、Pro版決済、Gemini 2.5 Flash罰金エクスアミナー。'
        }
    },
    'ko': {
        'strings': {
            'app_name': 'CovenantIQ',
            'app_subtitle': '시민 HOA CC&amp;R 규약 폴리오',
            'widget_label': 'CovenantIQ 마감일',
            'widget_description': 'HOA 위반 시정 기한 및 ARC 건축 승인 카운트다운을 추적합니다.',
            'widget_loading_subtitle': '시정 마감일 로딩 중...',
            'widget_no_active_case': '모두 정상 — 활성 시정 기한 없음',
            'widget_days_left_format': '남은 기간: %1$d일',
            'widget_overdue_format': '시정 기한 %1$d일 초과',
            'tile_label': '빠른 CC&amp;R 검색',
            'shortcut_search_short': 'CC&amp;R 검색',
            'shortcut_search_long': '오프라인 인덱싱된 HOA 규약 검색',
            'shortcut_compliance_short': '시정 타임라인',
            'shortcut_compliance_long': '위반 시정 기간 및 ARC 체크리스트 확인',
            'shortcut_ai_short': '벌금 검증',
            'shortcut_ai_long': 'AI로 HOA 벌금 통지서 교차 검증',
            'nav_rule_deck': '규약 목록',
            'nav_compliance': '준수 관리',
            'nav_ai_binder': 'AI &amp; 바인더',
            'cd_settings': '설정 및 클라우드 동기화 열기',
            'cd_clear_search': '규약 검색 지우기',
            'cd_bookmark_rule': '규약 북마크 토글',
            'cd_close_sheet': '패널 닫기',
            'cd_property_switcher': 'HOA 속성 바인더 전환',
            'cd_pro_badge': 'Pro 기능',
            'cd_checklist_toggle': '준수 항목 토글',
            'search_placeholder': 'CC&amp;R, 주차, 태양광, 단기임대, §4.2 검색...',
            'filter_all': '모든 규약',
            'filter_parking': '주차',
            'filter_pets': '반려동물',
            'filter_rentals': '임대/단기숙박',
            'filter_solar_ev': '태양광 및 EV',
            'filter_arc': 'ARC 및 도색',
            'filter_fines': '벌금 및 청문회',
            'filter_bookmarked_only': '북마크됨',
            'rule_count_format': '인덱싱된 섹션 %1$d개',
            'empty_rules_title': '일치하는 규약 섹션이 없습니다',
            'empty_rules_body': '주차, 태양광, 임대, 울타리 등의 키워드로 검색하거나 HOA CC&amp;R PDF를 임포트하세요.',
            'action_reset_filters': '필터 초기화',
            'action_import_ccr': 'CC&amp;R PDF 임포트',
            'action_export_markdown': '발췌문 내보내기 (.md)',
            'action_log_violation': '위반 / ARC 추적',
            'action_save_note': '소유자 메모 저장',
            'note_input_label': '알기 쉬운 소유자 메모',
            'note_input_hint': '예: 게스트 패스는 72시간 유효함을 10월 12일 이사회에서 확인',
            'rule_detail_statutory_tag': '상위 법령 우선 검토',
            'compliance_header': '위반 시정 및 ARC 타임라인',
            'compliance_new_case': '새 공지 / ARC',
            'compliance_scrub_hint': '타임라인을 드래그하거나 터치하여 일별 벌금 누적 확인',
            'compliance_day_format': 'D+%1$d일',
            'compliance_accrued_fine_format': '누적 벌금: $%1$d',
            'compliance_status_in_cure': '법정 시정 기간 내',
            'compliance_status_hearing': '청문회 예정 — 즉시 시정 필요',
            'compliance_status_escalating': '벌금이 매일 누적 중',
            'compliance_status_arc_deemed': 'ARC 자동 승인 대상',
            'compliance_checklist_title': '준수 및 이의 제기 체크리스트',
            'compliance_checklist_progress_format': '총 %2$d단계 중 %1$d단계 완료',
            'compliance_export_csv': '기록 내보내기 (.csv)',
            'compliance_export_pdf': 'ARC/이의 PDF 내보내기 (Pro)',
            'new_case_title': '위반 또는 ARC 신청 추가',
            'case_title_label': '사건 제목',
            'case_section_label': '인용된 CC&amp;R 섹션',
            'case_type_violation': '위반 시정 기간',
            'case_type_arc': 'ARC 간주 승인 카운트다운',
            'case_cure_days_label': '시정 / 검토 기간 (일)',
            'case_daily_fine_label': '기한 경과 후 일일 벌금 ($)',
            'case_save_action': '사건 생성',
            'action_cancel': '취소',
            'action_delete_case': '사건 삭제',
            'ai_examiner_title': 'AI 벌금 통지서 심사관',
            'ai_examiner_subtitle': 'HOA 통지서를 촬영 또는 업로드하여 인용 섹션을 검증하세요',
            'ai_notice_input_label': 'HOA 통지서 텍스트 또는 사진',
            'ai_notice_placeholder': '통지서 텍스트를 붙여넣거나 사진을 업로드하세요...',
            'ai_btn_snap_photo': '통지서 촬영',
            'ai_btn_pick_image': '이미지 선택',
            'ai_btn_load_sample': '샘플 불러오기',
            'ai_btn_analyze': 'AI 분석 (Gemini Flash)',
            'ai_analyzing': 'CC&amp;R 섹션 분석 중...',
            'ai_result_summary': '분석 요약',
            'ai_result_citations': '검증된 CC&amp;R 인용',
            'ai_result_letter': '이사회 답변 초안',
            'ai_btn_copy_letter': '초안 복사',
            'ai_badge_live_gemini': 'Gemini 2.5 Flash 활성',
            'ai_badge_offline_preview': '오프라인 로컬 규칙 미리보기',
            'binder_tools_title': '바인더 및 속성 도구',
            'compare_properties_title': 'HOA 속성 비교',
            'add_property_label': '속성 / 주소 추가',
            'settings_title': '설정 및 클라우드 동기화',
            'settings_tier_free': '무료 버전 (기본 로컬 바인더)',
            'settings_tier_pro': 'CovenantIQ Pro 활성화됨',
            'settings_upgrade_cta': '클라우드 동기화 및 AI를 위해 Pro로 업그레이드',
            'settings_dynamic_color': 'Material You 다이나믹 컬러',
            'settings_dynamic_color_sub': '시스템 색상으로 UI 테마 적용',
            'settings_cloud_sync_title': '패밀리 클라우드 동기화',
            'settings_cloud_sync_sub': 'Google 계정으로 모든 기기 간 바인더 동기화',
            'settings_sign_in_google': 'Google로 로그인',
            'settings_sign_out': '로그아웃',
            'settings_sync_now': '지금 동기화',
            'settings_pro_preview_toggle': 'Pro 미리보기 시뮬레이션',
            'settings_pro_preview_sub': 'Pro 기능을 미리 테스트',
            'paywall_title': 'CovenantIQ Pro 잠금 해제',
            'paywall_subtitle': 'Gemini Flash AI 벌금 심사관, ARC PDF 패킷 및 클라우드 동기화를 이용하세요.',
            'paywall_monthly': '월간 — $1.99 / 월',
            'paywall_yearly': '연간 — $14.99 / 연 (37% 할인)',
            'paywall_lifetime': '평생 소장 — $39.99 (영구 액세스)',
            'paywall_restore': '구매 복원',
            'paywall_billing_offline': '오프라인 모드에서는 Google Play Billing을 사용할 수 없습니다',
            'feedback_note_saved': '소유자 메모가 저장되었습니다',
            'feedback_exported_file': '내보내기 완료: %1$s',
            'feedback_import_success': 'CC&amp;R 임포트 및 인덱싱 완료',
            'feedback_import_error': 'CC&amp;R PDF 파일을 읽을 수 없습니다',
            'feedback_copied': '클립보드에 복사되었습니다',
            'feedback_sync_complete': '클라우드 동기화 완료',
            'feedback_sync_local_only': '로컬 모드 — 계정 미연결'
        },
        'fastlane': {
            'title': 'CovenantIQ: HOA 규약 & AI 심사',
            'short_description': '오프라인 HOA 규약 검색, 벌금 시정 기간 추적, AI 통지서 분석 앱.',
            'full_description': '''CovenantIQ는 주택 소유자 연합(HOA) 커뮤니티 거주자를 위한 필수 컴플라이언스 폴리오 앱입니다. CC&amp;R 규약 관리, 위반 시정 마감일 추적, 부당한 벌금에 대한 AI 교차 검증을 제공합니다.

주요 기능
• 오프라인 전체 텍스트 CC&amp;R 검색: SQLite FTS4 기반 검색으로 인터넷 없이도 규약 및 ARC 가이드라인을 즉시 검색합니다.
• 인터랙티브 시정 타임라인: 법정 시정 기한, 이사회 청문회일, 45일 ARC 자동 승인 카운트다운을 일자별로 추적합니다.
• 컴플라이언스 & 증거 체크리스트: 타임스탬프 사진, 페인트 샘플, 내용증명 수령증을 관리하고 CSV 및 Markdown으로 내보냅니다.
• 북마크 & 소유자 메모: 핵심 섹션을 알기 쉬운 메모와 함께 저장하고 홈 화면 위젯이나 퀵 설정에서 빠르게 실행하세요.

COVENANTIQ PRO
• 멀티모달 벌금 통지서 교차 검증기 (Gemini 2.5 Flash): 위반 통지서 사진을 촬영하여 인용된 조항을 검증하고 이사회 답변서 초안을 작성합니다.
• ARC & 이의 PDF 패킷: 체계적인 PDF 문서로 내보내기.
• 다중 속성 비교 & 클라우드 동기화: 여러 HOA 규약을 비교하고 Google 계정으로 기기 간 동기화.

프라이버시 보장
문서와 시정 일정은 기본적으로 기기 내에 안전하게 저장됩니다. 광고나 트래커가 없습니다.''',
            'changelog': 'CovenantIQ 1.0.0 최초 출시: 오프라인 FTS4 CC&amp;R 검색, 인터랙티브 위반 시정 타임라인, ARC 체크리스트, Glance 위젯, 퀵 설정 타일, Pro 결제, Gemini 2.5 Flash 벌금 심사관.'
        }
    },
    'zh-rCN': {
        'strings': {
            'app_name': 'CovenantIQ',
            'app_subtitle': '市民 HOA CC&amp;R 规约合集',
            'widget_label': 'CovenantIQ 期限追踪',
            'widget_description': '追踪 HOA 违规整改期限与 ARC 建筑审批倒计时。',
            'widget_loading_subtitle': '正在加载整改期限...',
            'widget_no_active_case': '一切正常 — 无活跃整改期',
            'widget_days_left_format': '剩余 %1$d 天',
            'widget_overdue_format': '已超期 %1$d 天',
            'tile_label': '快速 CC&amp;R 搜索',
            'shortcut_search_short': '搜索 CC&amp;R',
            'shortcut_search_long': '离线搜索已索引的 HOA 条例',
            'shortcut_compliance_short': '整改时间轴',
            'shortcut_compliance_long': '检查违规整改期与 ARC 检查清单',
            'shortcut_ai_short': '罚单审查',
            'shortcut_ai_long': '使用 AI 交叉审查 HOA 罚款通知',
            'nav_rule_deck': '规约库',
            'nav_compliance': '合规管理',
            'nav_ai_binder': 'AI 与档案袋',
            'cd_settings': '打开设置与云同步',
            'cd_clear_search': '清除规则搜索',
            'cd_bookmark_rule': '切换规则书签',
            'cd_close_sheet': '关闭面板',
            'cd_property_switcher': '切换 HOA 物业档案袋',
            'cd_pro_badge': 'Pro 功能',
            'cd_checklist_toggle': '切换合规步骤',
            'search_placeholder': '搜索 CC&amp;R、停车、太阳能、短租、§4.2...',
            'filter_all': '全部规则',
            'filter_parking': '停车',
            'filter_pets': '宠物',
            'filter_rentals': '租赁/短租',
            'filter_solar_ev': '太阳能与充电桩',
            'filter_arc': 'ARC与涂装',
            'filter_fines': '罚款与听证会',
            'filter_bookmarked_only': '已加书签',
            'rule_count_format': '已索引 %1$d 个条目',
            'empty_rules_title': '未找到匹配的规约条目',
            'empty_rules_body': '尝试使用“停车”、“太阳能”、“租赁”、“围栏”等关键词，或导入您的 HOA CC&amp;R PDF 文件。',
            'action_reset_filters': '重置筛选',
            'action_import_ccr': '导入 CC&amp;R PDF',
            'action_export_markdown': '导出摘录 (.md)',
            'action_log_violation': '追踪违规 / ARC',
            'action_save_note': '保存业主备注',
            'note_input_label': '通俗易懂的业主备注',
            'note_input_hint': '例如：10月12日与管委会确认访客通行证有效期为72小时',
            'rule_detail_statutory_tag': '上位法优先核查',
            'compliance_header': '违规整改与 ARC 时间轴',
            'compliance_new_case': '新通知 / ARC',
            'compliance_scrub_hint': '拖动或点击时间轴以检查每日罚款累积情况',
            'compliance_day_format': '第 D+%1$d 天',
            'compliance_accrued_fine_format': '累计罚款: $%1$d',
            'compliance_status_in_cure': '法定整改期内',
            'compliance_status_hearing': '听证会已安排 — 立即整改',
            'compliance_status_escalating': '罚款每日递增中',
            'compliance_status_arc_deemed': '符合 ARC 默认批准条件',
            'compliance_checklist_title': '合规与争议核对清单',
            'compliance_checklist_progress_format': '已完成 %1$d / %2$d 步',
            'compliance_export_csv': '导出记录 (.csv)',
            'compliance_export_pdf': '导出 ARC/争议 PDF (Pro)',
            'new_case_title': '添加违规或 ARC 申请',
            'case_title_label': '案件标题',
            'case_section_label': '引用的 CC&amp;R 条款',
            'case_type_violation': '违规整改窗口期',
            'case_type_arc': 'ARC 视为批准倒计时',
            'case_cure_days_label': '整改 / 审阅周期 (天)',
            'case_daily_fine_label': '逾期后日罚金 ($)',
            'case_save_action': '创建案件',
            'action_cancel': '取消',
            'action_delete_case': '删除案件',
            'ai_examiner_title': 'AI 罚单通知审查器',
            'ai_examiner_subtitle': '拍摄或上传 HOA 通知以核实引用的条款',
            'ai_notice_input_label': 'HOA 通知文本或照片',
            'ai_notice_placeholder': '粘贴通知文本或上传照片...',
            'ai_btn_snap_photo': '拍摄通知',
            'ai_btn_pick_image': '选择图片',
            'ai_btn_load_sample': '加载示例',
            'ai_btn_analyze': 'AI 分析 (Gemini Flash)',
            'ai_analyzing': '正在分析 CC&amp;R 条款...',
            'ai_result_summary': '分析摘要',
            'ai_result_citations': '已核实的 CC&amp;R 引用',
            'ai_result_letter': '管委会回复信草稿',
            'ai_btn_copy_letter': '复制草稿信',
            'ai_badge_live_gemini': 'Gemini 2.5 Flash 已启用',
            'ai_badge_offline_preview': '离线本地规则预览',
            'binder_tools_title': '档案袋与物业工具',
            'compare_properties_title': '对比 HOA 物业',
            'add_property_label': '添加物业 / 地址',
            'settings_title': '设置与云同步',
            'settings_tier_free': '免费版 (基础本地档案袋)',
            'settings_tier_pro': 'CovenantIQ Pro 已激活',
            'settings_upgrade_cta': '升级至 Pro 以解锁云同步与 AI 功能',
            'settings_dynamic_color': 'Material You 动态色彩',
            'settings_dynamic_color_sub': '使用系统色彩渲染界面',
            'settings_cloud_sync_title': '家庭云同步',
            'settings_cloud_sync_sub': '使用 Google 账号在所有设备间同步档案袋',
            'settings_sign_in_google': '使用 Google 登录',
            'settings_sign_out': '登出',
            'settings_sync_now': '立即同步',
            'settings_pro_preview_toggle': '模拟 Pro 预览',
            'settings_pro_preview_sub': '在解锁前测试 Pro 功能',
            'paywall_title': '解锁 CovenantIQ Pro',
            'paywall_subtitle': '获取 Gemini Flash AI 罚单审查器、ARC PDF 数据包及云同步功能。',
            'paywall_monthly': '按月 — $1.99 / 月',
            'paywall_yearly': '按年 — $14.99 / 年 (省 37%)',
            'paywall_lifetime': '永久买断 — $39.99 (终身访问)',
            'paywall_restore': '恢复购买',
            'paywall_billing_offline': '离线模式下不可用 Google Play 计费',
            'feedback_note_saved': '业主备注保存成功',
            'feedback_exported_file': '导出成功: %1$s',
            'feedback_import_success': 'CC&amp;R 导入并索引成功',
            'feedback_import_error': '无法读取 CC&amp;R PDF 文件',
            'feedback_copied': '已复制到剪贴板',
            'feedback_sync_complete': '云同步完成',
            'feedback_sync_local_only': '本地模式 — 未绑定账号'
        },
        'fastlane': {
            'title': 'CovenantIQ: HOA规约与AI审查',
            'short_description': '离线搜索 HOA 规约、计算罚款整改期并使用 AI 分析通知。',
            'full_description': '''CovenantIQ 是业主协会 (HOA) 社区业主的终极合规工具。帮您管理 CC&amp;R 规约、追踪违规整改期限，并通过人工智能抵御不公正罚款。

核心功能
• 离线全文本 CC&amp;R 搜索：基于 SQLite FTS4 的快速搜索，无需联网即可随时查阅规约和 ARC 指南。
• 互动式整改与罚款时间轴：逐日追踪法定整改期、管委会听证会日期及 45 天 ARC 自动批准倒计时。
• 合规与证据核对清单：追踪带时间戳的照片、色板检查及挂号信收据，并支持 CSV 与 Markdown 导出。
• 书签与业主备注：保存重点条目并添加通俗易懂的备注，通过桌面小组件或快捷设置随时查阅。

COVENANTIQ PRO
• 多模态罚款通知交叉审查器 (Gemini 2.5 Flash)：拍摄违规通知照片以核实引用条款，并自动生成管委会回复信草稿。
• ARC 与争议证据 PDF 数据包：导出结构化 PDF 档案。
• 多物业对比与云同步：对比多个 HOA 规则，通过 Google 账号在各设备间同步。

隐私承诺
默认情况下，您的文档和整改时间轴完全保存在本地设备上。零广告、零追踪器。''',
            'changelog': 'CovenantIQ 1.0.0 首发版本：离线 FTS4 CC&amp;R 搜索、互动违规整改时间轴、ARC 检查清单、Glance 小组件、快捷磁贴、Pro 订阅及 Gemini 2.5 Flash 罚单审查器。'
        }
    }
}

for loc, data in locales.items():
    if loc == 'zh-rCN':
        res_dir = os.path.join(base, 'app/src/main/res/values-zh-rCN')
    else:
        res_dir = os.path.join(base, f'app/src/main/res/values-{loc}')
    os.makedirs(res_dir, exist_ok=True)
    
    xml_lines = ['<?xml version="1.0" encoding="utf-8"?>', '<resources>']
    for k, v in data['strings'].items():
        if k == 'settings_tier_free':
            xml_lines.append(f'    <string name="{k}" formatted="false">{v}</string>')
        else:
            xml_lines.append(f'    <string name="{k}">{v}</string>')
    xml_lines.append('</resources>')
    
    xml_path = os.path.join(res_dir, 'strings.xml')
    with open(xml_path, 'w', encoding='utf-8') as f:
        f.write('\n'.join(xml_lines))
    print(f'Wrote {xml_path}')

fastlane_dirs = {
    'it': 'it-IT',
    'ja': 'ja-JP',
    'ko': 'ko-KR',
    'zh-rCN': 'zh-CN'
}

for loc, sub in fastlane_dirs.items():
    meta = locales[loc]['fastlane']
    m_dir = os.path.join(base, 'fastlane', 'metadata', 'android', sub)
    os.makedirs(m_dir, exist_ok=True)
    os.makedirs(os.path.join(m_dir, 'changelogs'), exist_ok=True)
    
    with open(os.path.join(m_dir, 'title.txt'), 'w', encoding='utf-8') as f:
        f.write(meta['title'])
    with open(os.path.join(m_dir, 'short_description.txt'), 'w', encoding='utf-8') as f:
        f.write(meta['short_description'])
    with open(os.path.join(m_dir, 'full_description.txt'), 'w', encoding='utf-8') as f:
        f.write(meta['full_description'])
    with open(os.path.join(m_dir, 'changelogs', '10000.txt'), 'w', encoding='utf-8') as f:
        f.write(meta['changelog'])
    print(f'Wrote fastlane for {sub}')

print('All strings and fastlane written successfully.')
