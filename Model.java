package travel_diary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 画面で使用するデータクラスをまとめています。 */
class Travel {
    String id;
    String name;
    LocalDate startDate;
    LocalDate endDate;
    List<Schedule> schedules = new ArrayList<>();

    Travel(String id, String name, LocalDate startDate, LocalDate endDate) {
        this.id = id; this.name = name; this.startDate = startDate; this.endDate = endDate;
    }
}

class Schedule {
    String id;
    String title;
    LocalDateTime dateTime;
    String place;
    Diary diary = new Diary();

    Schedule(String id, String title, LocalDateTime dateTime, String place) {
        this.id = id; this.title = title; this.dateTime = dateTime; this.place = place;
    }
}

class Diary {
    String text = "";
    String imageFileName = "";
}
