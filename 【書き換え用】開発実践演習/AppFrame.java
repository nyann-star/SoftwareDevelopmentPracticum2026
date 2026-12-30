package travel_diary;/*関連するクラスやインターフェースをまとめて管理し、名前空間を提供してクラス名の衝突を防ぐ仕組み */

import javax.swing.*;
/**JavaでGUI（グラフィカルユーザーインターフェース）を作成するためのSwingライブラリを読み込みます。

JFrame：ウィンドウ
JPanel：画面の領域
JButton：ボタン
JLabel：文字や画像の表示
JTextArea：複数行の文章入力
JFileChooser：ファイル選択画面*/
import javax.swing.border.EmptyBorder;/**画面の部品に余白を設定するための EmptyBorder クラスを読み込みます*/
import java.awt.*;
/**画面の配置、文字のフォント、色、画像などを扱うAWTライブラリを読み込みます。

今回のコードでは、主に次のクラスを使用しています。

BorderLayout：画面部品を上下左右中央に配置
GridLayout：部品を格子状に配置
Font：文字のフォント設定
Color：色の設定
Dimension：部品のサイズ設定
Image：画像の処理*/
import java.awt.event.WindowAdapter;  /**ウィンドウに対する操作を処理するためのクラスを読み込みます。*/
import java.awt.event.WindowEvent;  /**ウィンドウを閉じる、開くなどのイベント情報を扱うためのクラス*/
import java.io.File;  /**ファイルやフォルダを扱うための File クラスを読み込みます。今回のプログラムでは、ユーザーが選択した写真ファイルを取得するときに使用します。*/
import java.io.IOException;  /**ファイルの読み込みやコピーなどでエラーが発生した場合に使用する例外クラスです。*/
import java.time.LocalDate;  /**年月日を扱うためのクラスです。*/
import java.time.LocalDateTime;  /**年月日と時刻をまとめて管理するためのクラスです。*/
import java.time.format.DateTimeFormatter;  /**日付や時刻の表示形式を指定するためのクラスです。*/
import java.time.format.DateTimeParseException;  /**文字列を日付や時刻に変換するとき、形式が正しくない場合に発生する例外です。*/
import java.util.ArrayList;  /**複数のデータをまとめて管理するための ArrayList クラスを読み込みます。旅行予定を複数保存するときに使用*/
import java.util.Comparator;  /**データを並べ替えるときに使用するクラスです。例えば、旅行予定を日付順に並べることができます。*/
import java.util.List;  /**複数のデータをリストとして管理するためのインターフェース*/
import java.util.UUID;  /**重複しにくい識別番号を生成するためのクラスです。例えば、旅行予定ごとに固有のIDを設定する際に利用できます。*/

/** 【担当】清川 */
/** すべての画面と画面遷移を管理するメインウィンドウ */
/** Jframeを継承して、アプリ全体のウィンドウ枠を表すAppFrameクラスを定義する */
class AppFrame extends JFrame {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");    /** 年月日(yyy-MM-dd)の文字列変換や、文字列からの日付の読み取りを行う書式ルールを定義する */
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");    /** 上の行の日時版。年月日と時分を扱う書式ルールを定義する */
    private final CardLayout cards = new CardLayout();    /** 複数の画面をカードのように切り替えて表示するためのレイアウト管理部品を用意する */
    private final JPanel cardPanel = new JPanel(cards);    /** 実際に画面パーツを載せるパネル(JPanel)を作成し、CardLayoutで切り替えられるように設定する */
    private final DataStore store = new DataStore();    /** 旅行や日記などのデータを保存・読み込みするためのデータ管理部品を作成する */
    private List<Travel> travels = new ArrayList<>();    /** 登録された旅行データ(Travel)を順番に保持するリスト(ArrayList)を空の状態で用意する */
    private Travel selectedTravel;    /** ユーザーが現在選択している旅行データを一時的に記憶する変数を宣言する */
    private Schedule selectedSchedule;    /** ユーザーが現在選択しているスケジュールデータを一時的に記憶する変数を宣言する */
    private HomePanel homePanel;    /** ホーム画面(旅行一覧)を表すパネル部品を保持する変数を宣言する */
    private ScheduleListPanel scheduleListPanel;    /** 旅のしおり(スケジュール一覧)画面を表すパネル部品を保持する変数を宣言する */
    private DiaryPanel diaryPanel;    /** 写真日記画面を表すパネル部品を保持する変数を宣言する */

    /** アプリ起動時に最初に実行される初期設定 */
    AppFrame() {
        super("たびにっき");    /** ウィンドウ上部のタイトルバーにアプリ名を表示する */
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);    /** 右上の「×」ボタンを押しても即座に閉じないように設定する */
        setExtendedState(JFrame.MAXIMIZED_BOTH);    /** アプリ起動時、フルスクリーンで表示する */
        setMinimumSize(new Dimension(720, 520));    /** ウィンドウを小さくできる最小サイズを「幅720px × 高さ520px」に制限する */
        setLocationRelativeTo(null);    /** ウィンドウをパソコン画面のちょうど中央に配置する */
        /** try { travels = store.load(); }  保存されている過去の旅行データを読み込む (読み込み失敗時はエラーメッセージを表示する) */
        /** catch (IOException e) { showError("保存データを読み込めませんでした。", e); } */
        /** ウィンドウの「×」ボタンが押されたときの動作を監視・定義する */
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (diaryPanel != null && diaryPanel.isChanged() && !diaryPanel.confirmLeave()) return;    /** 日記画面に未保存の変更がある場合、確認ダイアログで「キャンセル」等が選ばれたら終了を中止する */
                dispose();    /** 保存済み、または破棄してよい場合はウィンドウを閉じてメモリを解放する */
            }
        });
        showHome();    /** 初期画面として「ホーム画面（旅行一覧）」を作成し、切り替え用パネルにセットする */
        setContentPane(cardPanel);    /** 画面切り替え用のベースパネル（cardPanel）をウィンドウ全体の表示領域として設定する */
    }

    /** 指定されたタイトル見出し付きの共通パネル（画面の土台）を作成するメソッド */
    private JPanel page(String title) {
        JPanel p = new JPanel(new BorderLayout(10, 10));    /** 上下左右・中央に部品を配置でき、部品同士の間隔を縦横10px空けるパネルを作る */
        p.setBorder(new EmptyBorder(16, 16, 16, 16));    /** パネルの上下左右に16pxの余白 (内側の余白) を設ける */
        JLabel label = new JLabel(title);    /** 引数で受け取ったタイトル文字列を表示するラベル部品を作成する */
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));    /** 元のフォント種類を保ったまま、太字（BOLD）・文字サイズ22ptに変更する */
        p.add(label, BorderLayout.NORTH);    /** 作成したタイトルラベルをパネルの一番上 (NORTH) に配置する */
        return p;    /** 見出しと余白の設定が完了したパネルを呼び出し元に返す */
    }

    /** ボタンに表示する文字と、クリック時の処理をまとめて設定してボタンを作るメソッド */
    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);    /** 指定された文字列（text）を表示するボタン部品を作成する */
        b.addActionListener(e -> action.run());    /** ボタンがクリックされたときに、受け取った処理（action）を実行するよう登録する */
        return b;    /**  設定が完了したボタン部品を呼び出し元に返す */
    }

    /** 画面切り替え用の土台（cardPanel）の中身を入れ替えて、新しい画面を表示するメソッド */
    private void replace(String name, JPanel panel) {
        for (Component c : cardPanel.getComponents()) cardPanel.remove(c);    /** 土台パネルに現在載っている古い画面部品をすべて取り除く */
        cardPanel.add(panel, name);    /** 新しく表示する画面（panel）に識別用の名前（name）を付けて土台パネルに追加する */
        cards.show(cardPanel, name);    /** CardLayoutの機能で、指定した名前の画面を画面上に表示する */
        cardPanel.revalidate(); cardPanel.repaint();    /** 画面のレイアウト（配置・サイズ）を再計算し、見た目を最新の状態に再描画する */
    }

    /** ホーム画面（旅行一覧）を新しく作り直して画面に表示するメソッド */
    void showHome() { homePanel = new HomePanel(); replace("home", homePanel); }    /** ホーム画面を生成して変数に保持し、表示画面を"home"に切り替える */
    /** 選択された旅行の「旅のしおり（スケジュール一覧）」画面を表示するメソッド */
    void showSchedules(Travel travel) { selectedTravel = travel; scheduleListPanel = new ScheduleListPanel(); replace("schedules", scheduleListPanel); }    /** 選択された旅行を記憶し、そのしおり画面を生成して表示を切り替える */
    /** 選択されたスケジュールの「写真日記」画面を表示するメソッド */
    void showDiary(Schedule schedule) { selectedSchedule = schedule; diaryPanel = new DiaryPanel(); replace("diary", diaryPanel); }    /** 選択された予定を記憶し、その日記画面を生成して表示を切り替える */
    
    /** すべての旅行・スケジュール・日記データをファイルに保存するメソッド */
    private void saveAll() {
        try { store.save(travels); }    /** 旅行リスト全体（travels）をDataStore経由で外部ファイルに書き出して保存する */
        catch (IOException e) { showError("データを保存できませんでした。", e); }    /** 保存中にファイル書き込みエラー（IOException）が起きたらエラー画面を表示する */
    }

    /** エラーが発生した際に、ユーザーへ分かりやすく警告ダイアログを表示する共通メソッド */
    private void showError(String message, Exception e) {
        JOptionPane.showMessageDialog(this, message + "\n" + e.getMessage(), "エラー", JOptionPane.ERROR_MESSAGE);    /** 画面中央に「エラー」タイトルと赤色の警告アイコン付きダイアログを表示する */
    }

    /** W-010 ホーム画面（旅行一覧）全体を表すパネルクラスを定義する */
    private class HomePanel extends JPanel {
        HomePanel() {       /** ホーム画面が作られるときに、見出し・旅行リスト・新規作成ボタンを組み立てる初期処理 */
            setLayout(new BorderLayout(0, 0)); setBorder(new EmptyBorder(0,0,0,0));    /** 画面を上下左右・中央に配置するレイアウト（間隔10px）にし、外周に16pxの余白を設ける */
            setBackground(Color.decode("#FECC66"));
            JLabel title = new JLabel("旅行一覧"); title.setFont(new Font("HG丸ｺﾞｼｯｸM-PRO",Font.BOLD, 40));    /** 「旅行一覧」の見出しを太字・22ptで作成し、画面の一番上（NORTH）に配置する */
            
            JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT)); header.setPreferredSize(new Dimension(0,80)); header.add(title); add(header, BorderLayout.NORTH);
            header.setBackground(Color.decode("#E77032"));

            JPanel list = new JPanel(); list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));    /** 旅行項目を上から下へ縦一列（Y_AXIS）に並べるためのリスト用パネルを作成する */
            if (travels.isEmpty()) list.add(new JLabel("旅行がまだありません。右下の「＋ 新規旅行」から作成してください。"));    /** 登録済みの旅行が1件もない場合は、新規作成を案内するメッセージを表示する */
            travels.stream().sorted(Comparator.comparing(t -> t.startDate)).forEach(t -> {    /** 旅行リストを「開始日（startDate）が早い順」に並べ替え、1件ずつ順番に処理する */
                JButton row = new JButton("<html><b>" + html(t.name) + "</b><br>" + t.startDate + " ～ " + t.endDate + "</html>");    /** HTMLタグを使い、1行目に太字の「旅行名」、2行目に「開始日 ～ 終了日」を表示するボタンを作る */
                row.setHorizontalAlignment(SwingConstants.LEFT); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));    /** ボタン内の文字を左寄せにし、横幅は画面いっぱいに広げつつ高さを58pxに固定する */
                row.addActionListener(e -> showSchedules(t)); list.add(row); list.add(Box.createVerticalStrut(15));    /** クリック時にその旅行のしおり画面へ移動する処理を設定してリストに追加し、下に6pxの隙間を空ける */
            });
            /** add(new JScrollPane(list), BorderLayout.CENTER); 旅行が増えてもスクロールできるようにリストをスクロール枠で包み、画面の中央（CENTER）に配置する */
            JScrollPane scroll = new JScrollPane(list); scroll.setBorder(new EmptyBorder(0,150,0,150)); add(scroll, BorderLayout.CENTER);
            scroll.setBackground(Color.decode("#FECC66"));
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottom.add(button("＋ 新規作成", this::createTravel));    /** 右寄せのフッターパネルを作り、「＋ 新規旅行」ボタンを載せて画面の一番下（SOUTH）に配置する */
            bottom.setOpaque(false);

            JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT)); footer.setPreferredSize(new Dimension(0,80)); footer.add(bottom); add(footer, BorderLayout.SOUTH);
            footer.setBackground(Color.decode("#E77032"));
        }
        /**【担当】清川 ここまで */

        
        /**【担当】林 */
        /** W-011 入力ダイアログです。 */
        private void createTravel() {
            JTextField name = new JTextField(); /** 旅行名を入力するテキスト欄の作成 */
            JTextField start = new JTextField(LocalDate.now().format(DATE)); /** 開始日の入力欄 */
            JTextField end = new JTextField(LocalDate.now().format(DATE)); /** 終了日の入力欄 */
            JPanel form = form(new String[]{"旅行名", "開始日 (yyyy-MM-dd)", "終了日 (yyyy-MM-dd)"}, new JComponent[]{name,start,end}); /** 入力フォーム用のパネルを作成 */
            if (JOptionPane.showConfirmDialog(AppFrame.this, form, "新規旅行", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return; /** “OK”, “キャンセル”ボタン付きのダイアログを表示し、OK以外のボタンが押された場合処理を中断して抜ける */
            try {
                LocalDate s = LocalDate.parse(start.getText().trim(), DATE); /** 開始日を日付型に変換 */
                LocalDate en = LocalDate.parse(end.getText().trim(), DATE); /** 終了日を日付型に変換 */ 
                if (name.getText().isBlank()) throw new IllegalArgumentException("旅行名を入力してください。"); /** 旅行欄が空欄との場合、エラーメッセージを表示させる */
                if (en.isBefore(s)) throw new IllegalArgumentException("終了日は開始日以降にしてください。"); /** 終了日が開始日よりも前になっていた場合、例外を発生させる */
                travels.add(new Travel(UUID.randomUUID().toString(), name.getText().trim(), s, en)); /** Travelオブジェクトを作成し、旅行リストに追加する */
                saveAll(); showHome(); /** データをフォルダ等へ保存した後、ホーム画面へ遷移する */
            } catch (DateTimeParseException ex) { JOptionPane.showMessageDialog(AppFrame.this, "日付は yyyy-MM-dd 形式で入力してください。"); } /** 日付の形式が不正だった場合、警告ダイアログを表示する */ 
              catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(AppFrame.this, ex.getMessage()); } /** 旅行名の未入力や日付の前後逆転で発生させた例外をキャッチし、エラーメッセージをダイアログで表示する */
        }
    }

    /** W-020 旅のしおり画面です。 */
    private class ScheduleListPanel extends JPanel {
        ScheduleListPanel() {
            setBackground(Color.decode("#FECC66"));
            setLayout(new BorderLayout(0,0)); setBorder(new EmptyBorder(0,0,0,0)); /** 部品を上下左右・中央に配置する */
            JLabel title = new JLabel(selectedTravel.name + " － 旅のしおり"); title.setFont(new Font("HG丸ｺﾞｼｯｸM-PRO",Font.BOLD,40)); /** 見出しラベルを作成し、画面の上部に配置する */
            JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
            header.setPreferredSize(new Dimension(0,80)); header.add(title);
            add(header,BorderLayout.NORTH);
            header.setBackground(Color.decode("#E77032"));
            JPanel list = new JPanel(); list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS)); /** スケジュール項目を縦一列に並べるためのコンテナパネルを作成する */
            List<Schedule> sorted = new ArrayList<>(selectedTravel.schedules); /** 元のスケジュールリストを直接書き換えないように、新しいArrayListにコピーする */
            sorted.sort(Comparator.comparing(s -> s.dateTime)); /** コピーしたスケジュール一覧を、日時が早い順に並べ替える */
            LocalDate previous = null; /** ループ処理の中で「1つ前のスケジュールの日付」を記憶しておくための変数を初期化する */
            for (Schedule s : sorted) {
                if (!s.dateTime.toLocalDate().equals(previous)) {
                    JLabel day = new JLabel(s.dateTime.toLocalDate().toString()); day.setFont(day.getFont().deriveFont(Font.BOLD,17f)); /** 日付が変わったタイミングで見出しとなる日付ラベルを作成し、太字・17ptに設定 */
                    day.setBorder(new EmptyBorder(12,2,5,2)); list.add(day); previous = s.dateTime.toLocalDate(); /** 日付ラベルの上下に余白をつけてリストパネルに追加し、現在の日付に更新する */
                }
                JButton row = new JButton("<html><b>" + s.dateTime.toLocalTime() + "　" + html(s.title) + "</b><br>場所: " + html(s.place) + "　　＞</html>"); /** HTMLタグを使用して、1行目に「時刻と題名」、2行目に「場所」を表示するボタンを作成 */
                row.setHorizontalAlignment(SwingConstants.LEFT); row.setMaximumSize(new Dimension(Integer.MAX_VALUE,58)); /** ボタン内の文字を左寄せにし、横幅は画面いっぱいに広がりつつ高さが58pxになるように最大サイズを指定する */
                row.addActionListener(e -> showDiary(s)); list.add(row); list.add(Box.createVerticalStrut(5)); /** ボタンがクリックされたらその予定の写真日記画面を開くよう設定し、リストに追加した後下に5pxの隙間を入れる */
            }
            if (sorted.isEmpty()) list.add(new JLabel("スケジュールがありません。")); /**予定が1件も登録されていない場合、「スケジュールがありません。」というラベルを表示する */
            JScrollPane scroll = new JScrollPane(list); scroll.setBorder(new EmptyBorder(0,150,0,150)); add(scroll,BorderLayout.CENTER);/** 予定が増えてもスクロールできるようにリストで包み、画面の中央に配置する */
            scroll.setBackground(Color.decode("#FECC66"));
            JPanel bottom = new JPanel(new BorderLayout()); bottom.add(button("戻る", AppFrame.this::showHome), BorderLayout.WEST); /** 画面下部用のパネルを作り、左端にホーム画面へ戻る「戻る」ボタンを配置する */
            bottom.add(button("＋ スケジュール追加", this::createSchedule), BorderLayout.EAST); /** 右端に予定追加ダイアログを開く「+スケジュール追加」ボタンを配置し、その下部パネル全体を画面の下部に追加する */
            bottom.setOpaque(false);
            JPanel footer = new JPanel(new BorderLayout());
            footer.setPreferredSize(new Dimension(0,80)); footer.add(bottom,BorderLayout.CENTER);
            add(footer,BorderLayout.SOUTH);
            footer.setBackground(Color.decode("#E77032"));
        }

        /** W-021 新規スケジュール入力ダイアログです。 */
        private void createSchedule() {
            JTextField title = new JTextField(); /** スケジュールの「題名」を入力するテキスト欄を作成 */
            JTextField dateTime = new JTextField(selectedTravel.startDate + " 09:00"); /** 「日時」の入力欄を作成し、初期値として「旅行開始日の9:00」をセットする */
            JTextField place = new JTextField(); /** 「場所」を入力するテキスト欄を作成 */
            JPanel f = form(new String[]{"題名", "日時 (yyyy-MM-dd HH:mm)", "場所"}, new JComponent[]{title,dateTime,place}); /** 3つの項目名と入力欄をまとめてフォームパネルを作成 */
            if (JOptionPane.showConfirmDialog(AppFrame.this, f, "新規スケジュール", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return; /** 「新規スケジュール」ダイアログを表示し、OK以外が押された場合は処理を中断する */
            try {
                if (title.getText().isBlank()) throw new IllegalArgumentException("題名を入力してください。"); /** 題名が空欄の場合は例外を発生させる */
                LocalDateTime dt = LocalDateTime.parse(dateTime.getText().trim(), DATE_TIME); /** 入力された文字列から前後の空白を除き、日時+時刻型 */
                if (dt.toLocalDate().isBefore(selectedTravel.startDate) || dt.toLocalDate().isAfter(selectedTravel.endDate)) /** 入力された日時が、旅行開始日より前、または終了日より後になっていないか判定する */
                    throw new IllegalArgumentException("日時は旅行期間内にしてください。"); /** 旅行期間外の日時が入力されていた場合、例外を発生させる */
                selectedTravel.schedules.add(new Schedule(UUID.randomUUID().toString(), title.getText().trim(), dt, place.getText().trim())); /** ID・題名・日時・場所で新しいオブジェクトを作成し、選択中の旅行のスケジュールリストに追加 */
                saveAll(); showSchedules(selectedTravel); /** 変更内容を保存したあと、しおり画面を再描画して新しい予定を画面に反映させる */
            } catch (DateTimeParseException ex) { JOptionPane.showMessageDialog(AppFrame.this, "日時は yyyy-MM-dd HH:mm 形式で入力してください。"); } /** 日時のフォーマットが間違っていた場合、正しい書式を知らせるダイアログを表示 */
              catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(AppFrame.this, ex.getMessage()); } /** 題名未入力や旅行期間外のエラーのメッセージをダイアログで表示 */
        }
    }

    /** W-030 写真日記画面です。 */
    private class DiaryPanel extends JPanel {
        private final JLabel imageLabel = new JLabel("写真なし", SwingConstants.CENTER); /** 写真を表示する領域のラベルを作成 */
        private final JTextArea textArea = new JTextArea(); /** 日記の本文を入力・表示するためのテキストエリアを作成 */
        private String workingImage; /** 画面上で現在編集中の画像パスまたは画像データを保持する変数 */
        private final String originalText; /** 画像を開いた時点での「元のテキスト内容」を保持する変数 */
        private final String originalImage; /** 画像を開いた時点での「元の画像情報」を保持する変数 */
    /** 【担当】林 ここまで */
    
    /**【担当】森田*/
        DiaryPanel() {
            setLayout(new BorderLayout(0,0));  /**パネル全体のレイアウトをBorderLayout(10,10)で上下左右中央配置、縦横の余白を各10pxに設定*/
            setBorder(new EmptyBorder(0,0,0,0));  /**パネル外周に上下左右16pxの余白を設ける*/
            setBackground(Color.decode("#FECC66"));

            originalText = selectedSchedule.diary.text;  /*既存日記テキストを初期値として保存する*/
            originalImage = selectedSchedule.diary.imageFileName;  /**現在選択されているselectedScheduleから日記本文と写真ファイル名を取得*/ 
            workingImage = originalImage;  /**元の写真ファイル名を、編集中の写真ファイル名を管理する workingImage にコピー*/
            
            

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);  /** ヘッダーの濃いオレンジ色が透けるようにする */
            top.add(button("戻る", this::goBack), BorderLayout.WEST);  /**top.add()で画面上部の右側に戻るボタンを配置。this::gobackは「戻る」ボタンが押されたときにgoback()メソッドを実行するという意味。BorderLayout.WESTで左側に配置する*/
            JLabel title = new JLabel(selectedSchedule.title, SwingConstants.CENTER);  /**現在選択しているタイトルを中央に表示する*/
            title.setFont(new Font("HG丸ｺﾞｼｯｸM-PRO", Font.BOLD, 40));   /**タイトルの文字を太字、20ポイントに設定。
            /**title.getFont()：現在のフォントを取得*/
            /**deriveFont()：フォントの設定を変更*/
            /**Font.BOLD：太字*/
            /**20f：文字サイズ20ポイント*/
            top.add(title, BorderLayout.CENTER);  /**作成したタイトルラベルを、上部パネルの中央に配置*/
            top.add(button("保存", this::saveDiary), BorderLayout.EAST);  /**上部パネルの右側に「保存」ボタンを配置。ボタンが押されると、saveDiary() メソッドが実行されます。このメソッドでは、日記の本文と写真情報を保存。*/
            
            JPanel header = new JPanel(new BorderLayout());
            header.setPreferredSize(new Dimension(0, 60));
            header.setBackground(Color.decode("#E77032"));
            header.add(top, BorderLayout.CENTER);
            add(header, BorderLayout.NORTH);

            JPanel centerWrapper = new JPanel(new BorderLayout());
            centerWrapper.setOpaque(false);
            centerWrapper.setBorder(new EmptyBorder(0, 150, 0, 150));
            
            JPanel centerCard = new JPanel(new BorderLayout(16, 16));
            centerCard.setBackground(Color.WHITE);
            centerCard.setBorder(new EmptyBorder(20, 24, 20, 24));

              /**作成した上部パネルを、写真日記画面全体の上側に配置*/
            imageLabel.setPreferredSize(new Dimension(420,300));  /**写真を表示する imageLabel の希望サイズを設定*/
            /**横幅：420ピクセル、縦幅：300ピクセル*/
            imageLabel.setOpaque(true);
            imageLabel.setBackground(Color.decode("#EAEAEA"));  /** 画像のような薄いグレー */
            imageLabel.setForeground(Color.WHITE);
            imageLabel.setFont(new Font("HG丸ｺﾞｼｯｸM-PRO", Font.BOLD, 32));
            imageLabel.setBorder(null); /**写真表示エリアの周囲に灰色の枠線を付ける*/
            /**BorderFactory.createLineBorder()：枠線を作成,Color.GRAY：灰色を指定*/
            refreshImage();  /**写真表示を更新するための refreshImage() メソッドを実行。写真が登録されている場合は写真を表示。写真がない場合は「写真なし」と表示*/
              /**写真表示エリアと写真操作ボタンをまとめるためのパネルを作成します。BorderLayout(5,5) によって、部品間に縦横5ピクセルの間隔を設定*/
            
            JButton deleteBtn = button("×", this::removeImage);
            deleteBtn.setFont(new Font("HG丸ｺﾞｼｯｸM-PRO", Font.BOLD, 18));
            deleteBtn.setForeground(Color.GRAY);
            deleteBtn.setContentAreaFilled(false);
            deleteBtn.setBorderPainted(false);
            deleteBtn.setFocusPainted(false);

            JButton addBtn = button("＋", this::chooseImage);
            addBtn.setFont(new Font("HG丸ｺﾞｼｯｸM-PRO", Font.BOLD, 18));
            addBtn.setForeground(Color.GRAY);
            addBtn.setContentAreaFilled(false);
            addBtn.setBorderPainted(false);
            addBtn.setFocusPainted(false);
        
            JPanel photoTopRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            photoTopRow.setOpaque(false);
            photoTopRow.add(deleteBtn);

            JPanel photoBottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
            photoBottomRow.setOpaque(false);
            photoBottomRow.add(addBtn);

            JPanel photo = new JPanel(new BorderLayout());
            photo.setBackground(Color.decode("#EAEAEA"));
            photo.add(photoTopRow, BorderLayout.NORTH);
            photo.add(imageLabel, BorderLayout.CENTER);
            photo.add(photoBottomRow, BorderLayout.SOUTH);

            textArea.setText(originalText); /**日記の文章入力欄に、保存されている元の日記本文を表示*/
            textArea.setLineWrap(true);  /**文章が入力欄の横幅を超えた場合、自動的に折り返すように設定*/
            textArea.setWrapStyleWord(true);  /**文章を折り返すとき、可能な場合は単語の区切りを考慮して折り返すように設定*/
            textArea.setFont(new Font("HG丸ｺﾞｼｯｸM-PRO", Font.PLAIN, 14));  /**日記本文のフォントを設定*/
            /**Font.SANS_SERIF：ゴシック系のフォント,Font.PLAIN：通常の太さ,14：文字サイズ14ポイント*/
            textArea.setBorder(new EmptyBorder(8,8,8,8));  /**文章入力欄の上下左右に8ピクセルの余白を設定*/
            
            JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
            content.setOpaque(false);
            content.add(photo);
            content.add(new JScrollPane(textArea));  /** 通常のJScrollPaneでそのまま追加 */
            centerCard.add(content, BorderLayout.CENTER);

            centerWrapper.add(centerCard, BorderLayout.CENTER);
            add(centerWrapper, BorderLayout.CENTER);

            /**写真表示エリアと文章入力欄を左右に分割して表示するための JSplitPane を作成*/
            /**JSplitPane：画面を分割する部品,HORIZONTAL_SPLIT：左右に分割,photo：左側に写真を表示,new JScrollPane(textArea)：右側にスクロール可能な文章入力欄を表示*/
             /**画面サイズが変更されたとき、増減した幅を左右にどのような割合で配分するかを設定*/
            /**0.52 は、サイズ変更による増減分の約52％を左側に割り当てる。左側の初期幅を52％に設定する命令ではない*/
            
            
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
            footer.setPreferredSize(new Dimension(0, 60));
            footer.setBackground(Color.decode("#E77032"));
            footer.add(new JLabel(selectedSchedule.dateTime.format(DATE_TIME) + " 場所: " + selectedSchedule.place));
            add(footer, BorderLayout.SOUTH);
            /**写真日記画面の下部に、旅行予定の日時と場所を表示*/
            
            /**selectedSchedule.dateTime：旅行予定の日時*/
            /**.format(DATE_TIME)：指定された形式で日時を文字列に変換*/
            /**"　場所: "：場所という文字を追加*/
            /**selectedSchedule.place：旅行予定の場所*/
            /**new JLabel()：文字を表示するラベルを作成*/
            /**BorderLayout.SOUTH：画面下部に配置*/
        }

        boolean isChanged() /**日記の内容が変更されたかどうかを確認する isChanged() メソッドを定義*/
        { return !textArea.getText().equals(originalText) || !workingImage.equals(originalImage); }  /**日記本文または写真が変更されているかを判定。文章または写真のどちらかが変更されていたら、trueを返す*/
        /**textArea.getText()：現在、文章入力欄に入力されている文章を取得*/
        /**.equals(originalText)：現在の文章と編集前の文章が同じか比較する。同じ場合は true、異なる場合は false になる*/
        /**!がついているので判定結果が反転する*/
        /**!workingImage.equals(originalImage)：現在編集中の写真ファイル名と、元の写真ファイル名を比較する*/

        /** W-031 写真がある場合は変更確認を表示します。 */
        /**写真を選択するための chooseImage() メソッドを定義*/
        private void chooseImage() {
            if (!workingImage.isBlank() && JOptionPane.showConfirmDialog(AppFrame.this,
                    "現在の写真を新しい写真に変更しますか？", "写真変更確認", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            /**!workingImage.isBlank()：編集中の写真ファイル名が空白ではないことを確認する*/
            /**JOptionPane.showConfirmDialog：確認ダイアログを表示*/
            /**JOptionPane.YES_NO_OPTION によって、「はい」「いいえ」の選択肢を表示*/
            /**!= JOptionPane.YES_OPTION：「はい」以外が選択されたかどうかを判定する*/
            JFileChooser chooser = new JFileChooser();  /**写真ファイルを選択するためのファイル選択画面を作成*/
            /**JFileChooser を使用することでパソコン内のファイルを選択できるようにする*/
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("画像ファイル", "jpg", "jpeg", "png", "gif"));  /**ファイル選択画面に、画像ファイル用のフィルターを設定*/
            if (chooser.showOpenDialog(AppFrame.this) == JFileChooser.APPROVE_OPTION)
                /**ファイル選択画面を表示し、ユーザーがファイルを選択して「開く」を押したか確認*/
                /**showOpenDialog()：ファイル選択画面を表示,AppFrame.this：親ウィンドウを指定,APPROVE_OPTION：ユーザーが選択を確定したことを表す*/
            {
                File file = chooser.getSelectedFile();  /**ユーザーが選択したファイルを取得し、file という変数に保存*/
                try { workingImage = store.copyImage(file.toPath()); refreshImage(); } /**try は、例外処理に使用する構文*/
                /**選択した写真ファイルをアプリの保存先にコピーし、コピー後のファイル名を workingImage に保存*/
                /**file.toPath()：FileオブジェクトをPathに変換, store.copyImage()：写真ファイルをコピーする処理, workingImage：コピー後の写真ファイル名を保存*/
                /**refreshImage();：写真表示を更新*/
                catch (IOException e) { showError("画像をコピーできませんでした。", e); }  /**写真ファイルのコピー中に入出力エラーが発生した場合、そのエラーを受け取る*/
                /**e には発生したエラーの情報が入る*/
            }
            
        }

        /**写真を削除するための removeImage() メソッドを定義*/
        private void removeImage() { workingImage = ""; refreshImage(); }
        /**workingImage = "";：編集中の写真ファイル名を空文字列に変更。これによって日記に登録する写真がない状態になる*/
        /**この処理は写真の登録を解除するものであり、保存先にある画像ファイルそのものを削除する処理ではない*/

        /**写真表示を更新する refreshImage() メソッドを定義*/
        private void refreshImage() {
            /**表示する写真が存在するか確認。写真ファイル名が空白、または写真ファイルが存在しない場合に、if文の中を実行する*/
            if (workingImage.isBlank() || !java.nio.file.Files.exists(store.imagePath(workingImage))) 
            /**workingImage.isBlank()：写真ファイル名が空白かどうかを確認*/
            /**Files.exists(...)：指定された場所にファイルが存在するか確認*/
            /**store.imagePath(workingImage)：写真ファイルの保存先パスを取得する処理*/
            {
                imageLabel.setIcon(null);  /**写真表示用ラベルに設定されている画像を削除する*/
                imageLabel.setText("写真なし");  /**写真表示エリアに「写真なし」という文字を表示*/
                return;
            }
            /**保存されている写真ファイルを読み込み、ImageIcon オブジェクトを作成*/
            ImageIcon icon = new ImageIcon(store.imagePath(workingImage).toString());
            /**store.imagePath(workingImage)：写真ファイルの保存先を取得*/
            /**.toString()：ファイルパスを文字列に変換*/
            /**new ImageIcon()：画像を表示用のオブジェクトとして読み込む*/

            /**読み込んだ写真を、最大420×300ピクセルに収まるように拡大・縮小しscaledに保存する*/
            Image scaled = scale(icon.getImage(), 420, 300);
            /**icon.getImage()：読み込んだ画像を取得*/
            /**scale()：画像サイズを調整するメソッド,420：最大横幅・300：最大高さ*/

            
            imageLabel.setText("");  /**写真表示エリアに表示されている文字を消す*/
            imageLabel.setIcon(new ImageIcon(scaled));  /**サイズを調整した写真をImageIconに変換し、写真表示エリアに設定*/
        }

        /**画像のサイズを調整する scale() メソッドを定義*/
        private Image scale(Image image, int maxW, int maxH) 
        /**Image image：サイズを変更する画像*/
        /**int maxW・maxH：最大横幅・高さ*/
        {
            int w = image.getWidth(null), h = image.getHeight(null);  /**画像の元の横幅と高さを取得*/
            if (w <= 0 || h <= 0) return image;  /**画像の横幅または高さが0以下の場合、サイズ変更をせずに元画像を返す*/
            double ratio = Math.min((double)maxW / w, (double)maxH / h);  /**画像をどのくらい拡大・縮小するかを表す倍率を計算する*/
            /**Math.min()は2つの数値のうち小さい方を取得するメソッド*/
            return image.getScaledInstance(Math.max(1,(int)(w*ratio)), Math.max(1,(int)(h*ratio)), Image.SCALE_SMOOTH);
            /**計算した倍率を使って、画像のサイズを変更して返す*/
            /**Math.max(1, ...)：計算結果が1ピクセル未満にならないようにする*/
            /**Image.SCALE_SMOOTH：画像を滑らかに拡大・縮小するための指定*/
        }

        /**日記を保存するための saveDiary() メソッドを定義*/
        private void saveDiary() {
            selectedSchedule.diary.text = textArea.getText();  /**現在、文章入力欄に入力されている文章を取得し、選択中の旅行予定の日記本文に設定*/
            selectedSchedule.diary.imageFileName = workingImage;  /**現在編集中の写真ファイル名を、選択中の旅行予定の日記情報に設定*/
            saveAll();  /**アプリのデータを保存する saveAll() メソッドを実行*/
            JOptionPane.showMessageDialog(AppFrame.this, "写真日記を保存しました。");  /**保存完了のメッセージを表示*/
            showSchedules(selectedTravel);  /**現在選択している旅行の予定一覧画面を表示することで、日記の保存後に、予定一覧画面へ戻る*/
        }

        /** W-032 未保存変更がある場合の保存確認です。 */
        /**画面を離れるときに変更内容を保存するか確認する confirmLeave() メソッドを定義*/
        boolean confirmLeave() {
            /**変更内容を保存するかどうか確認するダイアログを表示*/
            /**選択肢は「はい」・「いいえ」・「キャンセル」の3つ*/
            int answer = JOptionPane.showConfirmDialog(AppFrame.this, "変更内容を保存しますか？", "変更内容保存確認",
                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            /**JOptionPane.QUESTION_MESSAGE で質問形式のダイアログであることを指定*/
            /**ユーザーの選択結果を answer に保存*/
            if (answer == JOptionPane.CANCEL_OPTION || answer == JOptionPane.CLOSED_OPTION) return false;
            /**ユーザーが「キャンセル」を選択した場合、またはダイアログを閉じた場合に false を返す*/
            /**CANCEL_OPTION：キャンセルが選択された*/
            /**CLOSED_OPTION：ダイアログが閉じられた*/
            /**return false：画面を離れる処理を中止する*/

            /**ユーザーが「はい」を選択した場合に保存処理を実行*/
            if (answer == JOptionPane.YES_OPTION) {
                selectedSchedule.diary.text = textArea.getText();  /**現在入力されている日記本文を取得して日記データに設定*/
                selectedSchedule.diary.imageFileName = workingImage;  /**現在編集中の写真ファイル名を、日記データに設定*/
                saveAll();  /**変更された日記データを保存*/
            }
            return true;  /**画面を離れてよいことを表す true を返す*/
        }

        /**「戻る」ボタンを押したときに実行する goBack() メソッドを定義*/
        private void goBack() { if (!isChanged() || confirmLeave()) showSchedules(selectedTravel); }
        /**!isChanged()：日記の内容が変更されていない場合に true になる*/
        /**confirmLeave()：日記に変更がある場合に、保存確認画面を表示する*/
        /**showSchedules(selectedTravel)：現在選択している旅行の予定一覧画面を表示する*/
        /**変更がない場合はそのまま戻り、変更がある場合は保存確認を行ってから戻る*/
    }

    /**入力フォームを作成する form() メソッドを定義。このメソッドは項目名と入力欄を横に並べたパネルを作成*/
    private JPanel form(String[] labels, JComponent[] fields) 
    /**String[] labels：項目名の配列*/
    /**JComponent[] fields：入力部品の配列*/
    {
        /**入力フォーム用のパネルを作成*/
        JPanel p = new JPanel(new GridLayout(labels.length, 2, 8, 8));  /**GridLayout は、部品を格子状に配置するレイアウト*/
        /**labels.length：行数*/
        /**2：列数*/
        /**8：横方向の間隔*/
        /**8：縦方向の間隔*/

        /**項目名の数だけ繰り返し処理する*/
        for (int i=0; i<labels.length; i++) 
        { p.add(new JLabel(labels[i])); p.add(fields[i]); }  /**項目名を表示するラベルを作成しフォームに追加。項目名に対応する入力部品をフォームに追加*/
        p.setPreferredSize(new Dimension(480, labels.length * 42));  /**入力フォーム全体の希望サイズを設定*/
        /**横幅：480ピクセル,高さ：項目数 × 42ピクセル*/
        return p;}  /**作成した入力フォームのパネルを返す/
    }

    /** HTML表示で記号がタグとして解釈されることを防ぎます。 */
    private String html(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
}
