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
    private final Path imageDir = root.resolve("images");

    DataStore() {
        try { Files.createDirectories(imageDir); }
        catch (IOException e) { throw new IllegalStateException("保存フォルダを作成できません。", e); }
    }

    /** 区切り文字や改行を安全に保存するため、文字列をBase64化する */
    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    /** 全データをUTF-8のテキストファイルへ保存する */
    void save(List<Travel> travels) throws IOException {
        Files.createDirectories(root);
        try (BufferedWriter writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
            writer.write("# TravelPhotoDiaryData v1"); writer.newLine();
            for (Travel travel : travels) {
                writer.write(String.join("\t", "TRAVEL", travel.id, encode(travel.name),
                        travel.startDate.toString(), travel.endDate.toString()));
                writer.newLine();
                for (Schedule schedule : travel.schedules) {
                    writer.write(String.join("\t", "SCHEDULE", travel.id, schedule.id,
                            encode(schedule.title), schedule.dateTime.toString(), encode(schedule.place),
                            encode(schedule.diary.text), encode(schedule.diary.imageFileName)));
                    writer.newLine();
                }
            }
        }
    }

    /** 保存済みデータを読み込む。壊れた一行は読み飛ばし、ほかのデータを守る。 */
    List<Travel> load() throws IOException {
        List<Travel> travels = new ArrayList<>();
        if (!Files.exists(dataFile)) return travels;
        try (BufferedReader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.split("\t", -1);
                try {
                    if (p[0].equals("TRAVEL") && p.length >= 5) {
                        travels.add(new Travel(p[1], decode(p[2]), LocalDate.parse(p[3]), LocalDate.parse(p[4])));
                    } else if (p[0].equals("SCHEDULE") && p.length >= 8) {
                        Travel owner = travels.stream().filter(t -> t.id.equals(p[1])).findFirst().orElse(null);
                        if (owner != null) {
                            Schedule s = new Schedule(p[2], decode(p[3]), LocalDateTime.parse(p[4]), decode(p[5]));
                            s.diary.text = decode(p[6]);
                            s.diary.imageFileName = decode(p[7]);
                            owner.schedules.add(s);
                        }
                    }
                } catch (RuntimeException ignored) {
                    System.err.println("読込を省略した行: " + line);
                }
            }
        }
        return travels;
    }

    /** 選択された画像をアプリ専用フォルダへコピーし、新しいファイル名を返す */
    String copyImage(Path source) throws IOException {
        String original = source.getFileName().toString();
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.')) : ".img";
        String newName = UUID.randomUUID() + extension;
        Files.copy(source, imageDir.resolve(newName), StandardCopyOption.REPLACE_EXISTING);
        return newName;
    }

    Path imagePath(String fileName) { return imageDir.resolve(fileName); }
}
