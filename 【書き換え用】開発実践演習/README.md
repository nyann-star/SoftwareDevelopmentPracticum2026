# 旅行写真日記アプリ

設計書に基づく、Java Swing製のローカル完結型デスクトップアプリです。外部ライブラリ、サーバー、データベースは使用しません。

## 必要環境
- JDK 17以上
- Windows / macOS / Linux

## コンパイルと起動
プロジェクトフォルダ `TravelPhotoDiaryApp` で次を実行してください。

### Windows PowerShell
```powershell
javac -encoding UTF-8 -d out src/travel_diary/*.java
java -cp out travel_diary.Main
```

### macOS / Linux
```bash
mkdir -p out
javac -encoding UTF-8 -d out src/travel_diary/*.java
java -cp out travel_diary.Main
```

## 操作
1. ホーム右下の「＋ 新規旅行」で旅行名と期間を登録します。
2. 旅行を選び、「＋ スケジュール追加」で予定を登録します。
3. 予定を選び、写真と文章を追加して保存します。
4. 写真日記を未保存のまま戻ると、保存確認が表示されます。

## 保存場所
ユーザーのホームフォルダ直下の `TravelPhotoDiaryData` に保存します。
- `data.txt`: 旅行、予定、日記文章、画像ファイル名
- `images/`: アプリに取り込んだ画像のコピー

## ファイル構成
- `Main.java`: 起動処理
- `Model.java`: Travel、Schedule、Diary
- `DataStore.java`: テキスト・画像保存
- `AppFrame.java`: 全画面と画面遷移
- `補足仕様.md`: 設計書から補足した事項
