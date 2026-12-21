# LAYER 4.0 — Original design and motion kit

対象：添付 layer (2).zip の Android/Kotlin/Jetpack Compose/MapLibre Native 11.8.0 プロジェクト。

## 使い方
1. ZIPを展開し、現在のLAYERのプロジェクトをバックアップする。
2. `AI_STUDIO_PROMPT.md` をAI Studioに入力し、`android_overlay/app` の中身を既存 `app` に相対パスを維持して統合するよう指示する。プロジェクト全体の代替ZIPではない。
3. `android_overlay` のKotlin差し替えファイルとリソースを統合する。認証・データ・署名・権限などに関わる変更は行わない。最新コードとの差分を確認する。
4. `Layer4MotionOverlay` のイベント接続、画面構造の刷新、各ボタンの状態遷移は指示書に従って実装し、ビルド・実機検証する。
5. Android側には必要な assets/res/Kotlin のみをコピーし、preview/source/docs はアプリに入れない。旧JPEGは参照がゼロになったことを確認してから削除する。

## 内容
- `android_overlay/`: Android向け素材＋差し替えコード。既存52種類のLayerIconNameすべてと追加26種類をカバー。
- `source/svg/`: 78種類×通常/選択、カラー/黒/白のマーク・ワードマークの元データ。
- `source/models/`: 30種類の独自GLBメッシュ・PBR材質・アニメーション。
- `source/generator/`: 素材生成用のPythonコード。再生成には numpy, pillow, cairosvg, trimesh, shapely, vtk（EGL対応）が必要。OSのフォントパス等は調整が必要な場合がある。
- `preview/`: アニメーションWebP、一覧画像。HTMLはローカルで閲覧できる。
- `docs/icon_map.json`, `docs/3d_manifest.json`: 全アセット対応表。
- `docs/UPSTREAM.md`, `docs/fetch_upstream.sh`: 公開API資料と公開サンプルソースの取得スクリプト。
- `docs/QA.md`: 実施済み検証と未実施事項。

## 注意事項
素材の背景は透過。プレビューの白/紺色は確認用背景であり、素材そのものには含まれない。ロゴ・ワードマークは文字輪郭を独自パス化しているためフォントファイルを含まない。OSのGoogle公式ロゴ、地図の必要な帰属表示は自前に変更しない。既存のアプリ名とロゴの商標調査は未実施。

実際のAndroidアプリビルド/実機テストは未実施。Kotlinアダプターは現在のソースを基準に設計した差し替え候補であり、統合後にコンパイラと端末で検証すること。Bumpのソースや非公開APIは含まれない。Bumpと同じ実装であるという意味ではなく、公開画面で観察できる演出を独自素材・公開APIで再構成する。
