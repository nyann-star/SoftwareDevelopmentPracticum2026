package travel_diary; /** このクラスがtravel_diaryというグループに属することを宣言する */

import java.io.BufferedReader; /** テキストファイルを効率よく1行ずつ読み込むためのクラスを読み込む */
import java.io.BufferedWriter; /** テキストファイルを効率よく書き込むためのクラスを読み込む */
import java.io.IOException; /** ファイルの読み書き時に発生する入出力エラー(例外)を扱うクラスを読み込む */ 
import java.nio.charset.StandardCharsets; /** UTF-8などの標準文字コードを指定するためのクラスを読み込む */
import java.nio.file.Files; /** ファイルやフォルダの作成・コピー・読み書きを行う便利クラスを読み込む */
import java.nio.file.Path; /** パソコン内のファイルやフォルダの場所(パス)を表すクラスを読み込む */
import java.nio.file.StandardCopyOption; /** ファイルをコピーする際のオプションを指定するクラスを読み込む */
import java.time.LocalDate; /** 日付(年月日)を扱うためのクラスを読み込む */ 
import java.time.LocalDateTime; /** 日時(年月日＋時刻)を扱うためのクラスを読み込む */
import java.util.ArrayList; /** 要素を後から追加・削除できる可変長リストを読み込む */
import java.util.Base64; /** 改行や記号を含む文章を安全な英数字の文字列に変換するクラスを読み込む */
import java.util.List; /** リストを扱うためのインターフェースを読み込む */ 
import java.util.UUID; /** 重複しない固有のIDを生成するクラスを読み込む */ 

/** テキストファイルと画像フォルダへの保存・読込 */
class DataStore {
    /** ユーザーのホームフォルダに専用データフォルダを作成する */
    private final Path root = Path.of(System.getProperty("user.home"), "TravelPhotoDiaryData"); /** PCのユーザーホームフォルダ直下に「TravelPhotoDiaryData」フォルダの場所を定義する */ 
    private final Path dataFile = root.resolve("data.txt"); /** 専用データフォルダの中にある旅行・日記データ保存用ファイル「data.txt」の場所を定義する */
    private final Path imageDir = root.resolve("images"); /** 専用データフォルダの中にある画像保存用フォルダ「images」の場所を定義する */

    DataStore() {
        try { Files.createDirectories(imageDir); } /** 画像保存用フォルダ「images」が存在しなければ自動作成する */
        catch (IOException e) { throw new IllegalStateException("保存フォルダを作成できません。", e); } /** フォルダの作成に失敗した場合、実行時エラー(例外)を発生させて処理を止める */ 
    }

    /** 区切り文字や改行を安全に保存するため、文字列をBase64化する */
    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8)); /** 文字列をUTF-8のバイト配列に変換してからBase64文字列にエンコードする */
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8); /** Base64文字列を元のバイト配列にデコードし、UTF-8の文字列として復元する */
    }

    /** 全データをUTF-8のテキストファイルへ保存する */
    void save(List<Travel> travels) throws IOException {
        Files.createDirectories(root); /** 保存先である「TravelPhotoDiaryData」フォルダが存在しない場合に備えて作成する */
        try (BufferedWriter writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
            writer.write("# TravelPhotoDiaryData v1"); writer.newLine(); /** 1行目にデータファイルの識別用ヘッダー文字を書き込み、改行する */
            for (Travel travel : travels) {
                writer.write(String.join("\t", "TRAVEL", travel.id, encode(travel.name),
                        travel.startDate.toString(), travel.endDate.toString()));  /** 行頭に「TRAVEL」と付け、旅行ID・旅行名・開始日・終了日をタブ(\t)区切りで1行に書き込む */
                writer.newLine(); /** 旅行データの行を書き終えたので改行する */
                for (Schedule schedule : travel.schedules) {
                    writer.write(String.join("\t", "SCHEDULE", travel.id, schedule.id,
                            encode(schedule.title), schedule.dateTime.toString(), encode(schedule.place),
                            encode(schedule.diary.text), encode(schedule.diary.imageFileName)));  /** 行頭に「SCHEDULE」と付け、旅行ID・予定ID・題名・日時・場所・日記本文・画像ファイル名をタブ区切りで1行に書き込む */
                    writer.newLine(); /** スケジュールデータの行を書き終えたので改行する */ 
                }
            }
        }
    }

    /** 保存済みデータを読み込む。壊れた一行は読み飛ばし、ほかのデータを守る。 */
    List<Travel> load() throws IOException {
        List<Travel> travels = new ArrayList<>(); /** 読み込んだ旅行データを格納するための空リストを作成する */ 
        if (!Files.exists(dataFile)) return travels; /** data.txt がまだ存在しない場合（初回起動時など）は空のリストのまま返す */ 
        try (BufferedReader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;  /** ファイルから1行ずつ読み込んだ文字列を一時保存する変数 */
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue; /** 空行、または「#」で始まるコメント・ヘッダー行であれば処理をスキップして次の行へ進む */ 
                String[] p = line.split("\t", -1); /** 1行の文字列をタブ文字(\t)で分割して配列に格納 */
                try {
                    if (p[0].equals("TRAVEL") && p.length >= 5) {
                        travels.add(new Travel(p[1], decode(p[2]), LocalDate.parse(p[3]), LocalDate.parse(p[4])));  /** ID・旅行名・開始日・終了日からTravelオブジェクトを作りリストに追加する */
                    } else if (p[0].equals("SCHEDULE") && p.length >= 8) {
                        Travel owner = travels.stream().filter(t -> t.id.equals(p[1])).findFirst().orElse(null); /** スケジュールが持つ旅行ID(p[1])と一致する親のTravelオブジェクトをリストから検索する */
                        if (owner != null) {
                            Schedule s = new Schedule(p[2], decode(p[3]), LocalDateTime.parse(p[4]), decode(p[5]));  /** 予定ID・題名・日時・場所を復元してScheduleオブジェクトを作成する */ 
                            s.diary.text = decode(p[6]); /** 6番目の項目(Base64)を復元し、日記の本文にセットする */
                            s.diary.imageFileName = decode(p[7]); /** 7番目の項目(Base64)を復元し、日記の画像ファイル名にセットする */ 
                            owner.schedules.add(s); /** 復元したスケジュールと日記データを、親である旅行データのスケジュール一覧に追加する */ 
                        }
                    }
                } catch (RuntimeException ignored) {
                    System.err.println("読込を省略した行: " + line); /** どの行の読み込みをスキップしたかをエラーログに出力する */ 
                }
            }
        }
        return travels; /** 読み込みが完了したすべての旅行リストをアプリの呼び出し元へ返す */ 
    }

    /** 選択された画像をアプリ専用フォルダへコピーし、新しいファイル名を返す */
    String copyImage(Path source) throws IOException {
        String original = source.getFileName().toString(); /** 元の画像パスからファイル名部分だけを文字列として取り出す */ 
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.')) : ".img"; /** 元のファイル名に拡張子があればそれを抽出し、なければ仮の拡張子「.img」を設定する */ 
        String newName = UUID.randomUUID() + extension; /** 他の画像と名前が重複しないよう、ランダムな固有ID(UUID)に拡張子をつけた新しいファイル名を作る */
        Files.copy(source, imageDir.resolve(newName), StandardCopyOption.REPLACE_EXISTING); /** 元の画像ファイルを専用フォルダ「images」内の新しいファイル名へコピーする */ 
        return newName; /** 保存した新しい画像ファイル名を呼び出し元へ返す */
    }

    Path imagePath(String fileName) { return imageDir.resolve(fileName); } /** 保存済みの画像ファイル名から、専用フォルダ「images」内のフルパスを組み立てて返す */ 
}
