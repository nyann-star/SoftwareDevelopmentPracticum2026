package travel_diary;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/** テキストファイルと画像フォルダへの保存・読込を担当します。 */
class DataStore {
    // ユーザーのホームフォルダに専用データフォルダを作成します。
    private final Path root = Path.of(System.getProperty("user.home"), "TravelPhotoDiaryData");
    private final Path dataFile = root.resolve("data.txt");
    private final Path imageDir = root.resolve("images");

    DataStore() {
        try { Files.createDirectories(imageDir); }
        catch (IOException e) { throw new IllegalStateException("保存フォルダを作成できません。", e); }
    }

    /** 区切り文字や改行を安全に保存するため、文字列をBase64化します。 */
    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    /** 全データをUTF-8のテキストファイルへ保存します。 */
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

    /** 保存済みデータを読み込みます。壊れた一行は読み飛ばし、ほかのデータを守ります。 */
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

    /** 選択された画像をアプリ専用フォルダへコピーし、新しいファイル名を返します。 */
    String copyImage(Path source) throws IOException {
        String original = source.getFileName().toString();
        String extension = original.contains(".") ? original.substring(original.lastIndexOf('.')) : ".img";
        String newName = UUID.randomUUID() + extension;
        Files.copy(source, imageDir.resolve(newName), StandardCopyOption.REPLACE_EXISTING);
        return newName;
    }

    Path imagePath(String fileName) { return imageDir.resolve(fileName); }
}
