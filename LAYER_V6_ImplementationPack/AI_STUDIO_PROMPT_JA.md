# LAYER 6.0 — 実装パック / Google AI Studio
対象: ユーザー提供の layer (4).zip の実プロジェクト。main ブランチに公開しているのは差分コード・実装ツール・仕様のみ。Firebase設定、署名鍵、個人データ、元ZIPは公開しない。既存のLAYER V4素材はZIPから再利用し、3Dポスター・WebP・GLB・ベクターの原本を保持する。
## 0. 最初に実行
1. このディレクトリの全ファイルを取得。現在の Android ソースをバックアップ。
2. python3 apply_v6.py /path/to/extracted/LAYER を実行する。アンカーが合わなければ差分を読み、同等の変更を手動統合し、既存の機能を削除しない。
3. ライセンスを確認した Noto Sans CJK JP Bold の OTF/TTC をローカルに準備。python -m pip install fonttools、python build_labels.py APP_ROOT FONT_PATH [TTC_INDEX]。生成されるのはパス化されたAndroid vector XMLであり、フォント本体の配布は不要。ハッシュを保存。既存の文言・読み上げ・翻訳・拡大文字は維持。
4. 変更をコンパイル・検証し、不足している次項の受入条件を実コードに追加。パックの適用だけを完了扱いにしない。

## 1. 今回のZIPの実測・確認
- MapScreen.kt の SpatialEngine.clusterItems() と ClusterSticker が縮小時の紫色個数円を描画している。MapLibreのクラスタ設定だけでは直らない。
- MainActivity.kt の LayerBottomNavBar が80dpの5項目常設バー。SharedTransitionLayout はあるが、共有要素の対応するmodifierは見つからない。ルート遷移は Layer5Motion.enter/exit を呼び出す。
- Layer5Motion.kt が0バイト。複数画面が同ファイルの Layer5Motion/Layer5VisiblePoster/Layer5BurstOverlay/Layer5Burst/stampAsset/layer5StampPalette 等を参照。エクスポート状態ではコンパイル可能性を確認できない。実端末上のAPKがこのZIPと同一ビルドとは限らない。
- 2Dロゴ原本512×512、ワードマーク1180×240、3Dポスター384×384、アニメーションは144px/フレームの24コマアトラス。ロゴの粗さは単純拡大で解消しない。原本の幾何形状を再構成したベクターと独立レイヤーの動きを採用。
- app/build.gradle.kts: minSdk=24, targetSdk=37, compileSdk=37, MapLibre 11.8.0、Compose BOM 2026.06.01。minSdk 24 未満は確実に不可。Android 7以上での失敗原因は対象APKと端末の情報が必要。APKにはアクセスできていない。
- Firestoreの現在のスタンプコード9種と既存送受信実装をそのまま用いる。友達・通知はV5の対策を引き継ぎ、実在Authの管理者検証を別途実施。

## 2. Bump を参照する範囲
公開資料で確認できるのは地図起点の友人・場所、地図からの会話、スタンプや写真・動画・GIF、相互同意の位置共有、近接時のBuzz、Ghost Modeなど。公開画面と公式動画を機能ごとに観察し、観察日時・画面・端末OS・操作・開始状態・終了状態・公開URLを比較表に記録する。公式UIの非公開実装や素材・ロゴ・商標を抽出せず、LAYER独自資産で同等の操作思想、情報密度、動きの質を実現。1px単位で同一、未観察の全仕様を再現したと主張しない。
## 3. 画面構造
地図が唯一の常設ホーム。固定下部タブは完全撤去。検索・自分・通知は地図上に浮かせる。左下に展開式のフローティングメニュー、右下に独立DROP。友達、トーク、コレクションへ既存機能のまま到達できる。各画面は地図を破棄せず、下から展開するパネル/独立画面。地図へ戻る明示的操作・Android Back・スワイプを提供。トーク本文では戻るボタンが既存入力欄に重ならない。ナビゲーションバーの古い80dpのパディングを消し、Safe Area/IMEを一度だけ適用。友達カード・クロスヘア・検索候補・アトリビューションと浮遊ボタンの重なりを実機確認する。余白・文字・アイコンが小さすぎないこと。アニメーション中の背後画面操作を遮断。画面外や重い機能は遅延ロード。

## 4. クラスタリング
縮尺2～20で個数円・集約アイコン・自動省略なし。各オブジェクトの実在座標を投影。混雑時はスクリーン上のみ決定的な配置オフセットを使い、元座標に細いリーダー線。アクセス半径・位置・距離計算を変えない。極端な密度では有限の画面で同時非重複表示が物理的に不可能なため、タップ時に重なる個別アイテム一覧と検索から全件選択できる補助機能を追加し、地図上のアイコンは数値バッジに置換しない。パックのspreadLayer6Pinsを使用し、ビューポート外だけ除外。大量データの測定・改善、投影中の位置のちらつき抑制、友達アイコンも個別表示、同意済みのプロフィールに限定。

## 5. モーション
BOM管理の androidx.compose.animation:animation を明示導入。既存0バイトファイルを補完。spring 0.66/520（押下）、0.82/300（引き出し）、0.86/330（パネル）を初期値とし、視覚を調整。地図→パネルは下から0.86画面高＋縮小解除、戻りは逆方向。単なるフェード禁止。共通の Motion API から Animatable、AnimatedContent、updateTransition、SharedTransitionLayout、sharedBounds/sharedElement、graphicsLayer、Canvas、MapLibre Camera API を呼ぶ。SharedTransitionLayoutだけ宣言して完了にしない。通知ベル→通知、友達アバター→プロフィール/チャット、地図アイテム→詳細、DROP→配置先、詳細→コレクションに同一ID/実測boundsの共有要素を結ぶ。MapViewはGLネイティブ面なのでCompose共有要素を直接適用せず、カメラと投影オーバーレイを連動。戻る・割り込み・連打・ジェスチャーキャンセルを検証する。
既存DropSheet/ObjectDetailSheetを部分展開可能にする。実機でpeek/half/full、指追従、速度によるスナップ、ネストスクロール、キーボード、スクリーンリーダー、閉じるアニメーションを検証。標準ModalBottomSheetの動きだけで不足する場合はバージョンに合うAnchoredDraggableを用いて段階的に置き換える。アプリのReduced Motionとシステム設定に従う。既存送受信と確定後の飛行演出を維持し、ハードコードされた飛行アンカーを実測に置換。最大80粒子、1イベント20入力、確定イベントのみ、履歴再生なし、停止・ミュート・ブロックを維持。Canvas描画とライフサイクルでフレームループを停止。

## 6. デザイン
LAYER独自の3D素材を大きく、地図上のボタンは透過グラデーション＋微細ハイライト＋柔らかな影。ライトとダーク両方に対応。パックはCompose Brushで半透明の疑似ガラスを作る。実際の背景屈折/ぼかしは未実装であり、Android 12+の対応方式を実機で検討しGL地図に対して成立しない場合は半透明フォールバック。Android 7以降でクラッシュさせない。常時全画面blur、全ピンの3Dループ、重いランタイムシェーダーは避ける。ロゴはベクターパス、独立レイヤーの浮遊アニメ、適応型アイコンの静的ベクター。OSのランチャーアイコン自体が恒常的にアニメーションするとは主張しない。ワードマークはオリジナルの字体を保つ。3DアイコンのWebPは原本、フレームの透過余白は全24コマのunion boundsで描画（現在はposter cropの流用なのでフレーム端切れに注意）、大表示に高解像度GLB/再レンダリングを検討し、元素材を上書きしない。API/ABI要件を満たす端末だけでGLBを描画し、他端末は従来素材にフォールバック。
固定文言は labels.json に従いベクターパス化。コレクションのカテゴリ、タイトル、設定、アクション等の固定ラベルを適用。未変換の固定項目を全画面監査し、適切なアイコン・文字アートに置換。ユーザー名、投稿内容、入力、日付、金額、説明、安全・同意情報はTextで保持。図柄に意味が伝わるcontentDescription、TalkBack、拡大文字、多言語フォールバック必須。SVG文字を画像に見せかけるだけの対応は禁止。

## 7. 互換性
compileSdk/targetSdkとminSdkは別。まず現行minSdk 24で、単体ユニバーサルAPKを署名・出力し、diagnose_apk.pyでzip CRC、min/target、ABI、証明書を確認。MapLibreなどすべての.soがarm64-v8a/armeabi-v7aに揃うか確認。存在しないABIをabiFiltersで宣言して解決したことにしない。分割APKならセットをインストールするかuniversal APKを生成。Android 6(API23)対応は依存関係のマージ済みmanifest/min SDK、APIガード、Google Sign-In、MapLibreの最低要件を確認し、必要なら互換バージョンを選び実機テスト後にのみminSdkを23に下げる。tools:overrideLibraryで強制しない。API21/22は別途調査。署名とapplicationIdを維持しversionCodeを単調増加、APK破損/不足/署名相違/端末ABI/OS/ストレージ/管理端末制限をadbの実エラーで識別。アンインストールによるデータ消失は勝手に行わない。16KBページも確認。SDKの新旧で見た目を無理に同一にしない。
## 8. 最終ゲート
- compileDebugKotlin、lintDebug、testDebugUnitTest、assembleDebug、正規署名release APK、merged manifest・ABI・署名検査。既存Gradle wrapper jar/実行ファイルがZIPにない場合はプロジェクトの正式なGradleバージョンから復元。
- Android API 24/26/28/30/32/34/36以上、可能なら23、32-bit/64-bit、320dp画面、縦横、IME、TalkBack、fontScale 1.5、Reduced Motion。実際に失敗した端末でadb install -r。端末の具体的エラーを報告。
- 地図ズーム・同座標4件・極端な密度・画面回転・地図戻り、友達申請、2実端末の連打送受信、Googleログイン、Supabase、Firewall/Firestore rulesテスト、キャッシュ/ブロック/同意の確認。架空ユーザー、ダミー通信を本番表示しない。
- 実機で60Hz/120Hzのフレームタイム、jank、メモリ、電池を測定し性能調整。成功/失敗/未検証を区別し、全画面動画、変更差分、元資産のSHA-256、APK検査結果、残作業を報告。公開リポジトリに秘密情報を入れない。

## 参考文献（公式公開資料）
- Bump / amo Android: https://play.google.com/store/apps/details?id=co.amo.android.location
- Bump / amo iOS: https://get.amo.co/en/bump
- MapLibre native Android GeoJsonOptions.withCluster: https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.style.sources/-geo-json-options/with-cluster.html
- MapLibre style specification: https://maplibre.org/maplibre-style-spec/layers/
- Compose shared elements: https://developer.android.com/develop/ui/compose/animation/shared-elements
- Compose gradients: https://developer.android.com/develop/ui/compose/graphics/draw/brush
- Compose bottom sheets: https://developer.android.com/develop/ui/compose/components/bottom-sheets
- Android min SDK: https://developer.android.com/guide/topics/manifest/uses-sdk-element
- APK analyzer: https://developer.android.com/tools/apkanalyzer
- APK splits: https://developer.android.com/build/configure-apk-splits
- 16KB: https://developer.android.com/guide/practices/page-sizes
