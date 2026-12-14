package travel_diary; /** このクラスがtravel_diaryというグループに属することを宣言する */

import java.time.LocalDate; /** 日付(年月日)を扱うためのクラスを読み込む */
import java.time.LocalDateTime; /** 日付(年月日+時刻)を扱うためのクラスを読み込む */
import java.util.ArrayList; /** 要素を後から追加・削除できる可変長リストを読み込む */
import java.util.List; /** リストを扱うためのインタフェースを読み込む */

/** 画面で使用するデータクラスをまとめる */
class Travel {
    String id; /** 旅行を固有に識別するためのID */
    String name; /** 旅行のタイトル */
    LocalDate startDate; /** 旅行の開始日 */
    LocalDate endDate; /** 旅行の終了日 */
    List<Schedule> schedules = new ArrayList<>(); /** この旅行に含まれるスケジュール一覧を空のリストで初期化する */

    Travel(String id, String name, LocalDate startDate, LocalDate endDate) {
        this.id = id; this.name = name; this.startDate = startDate; this.endDate = endDate; /** 引数で受け取った各値を、このオブジェクト自身のフィールドに代入する */
    }
}

class Schedule {
    String id; /** スケジュールを固有に識別するためのID */
    String title; /** 予定の題名 */
    LocalDateTime dateTime; /** 予定の開始日時 */
    String place; /** 予定の場所 */
    Diary diary = new Diary(); /** この予定に紐づく写真日記のデータを空の状態で初期化する */

    Schedule(String id, String title, LocalDateTime dateTime, String place) {
        this.id = id; this.title = title; this.dateTime = dateTime; this.place = place; /** 引数で受け取った各値を、このオブジェクト自身のフィールドに代入する */
    }
}

class Diary {
    String text = ""; /** 日記の本文 */
    String imageFileName = ""; /** 保存された画像ファイルの名前 */
}
