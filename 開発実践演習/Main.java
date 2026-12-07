package travel_diary;　/** このクラスがtravel_diaryというグループに属することを宣言する */

import javax.swing.SwingUtilities; /** JavaのGUIライブラリの画面処理を、安全な専用スレッドで実行するための補助クラスを読み込む */
import javax.swing.UIManager; /** アプリの見た目をWindowsやMacなどのOS標準デザインに合わせるためのクラスを読み込む */

/** アプリケーションの開始地点となるクラス */
public class Main {
    public static void main(String[] args) {
        /** Swingの画面処理はイベントディスパッチスレッド上で開始する */
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } /**実行しているOSの標準的なボタンやウィンドウの見た目を適用しようと試みる */
            catch (Exception e) { System.err.println("外観設定を適用できませんでした: " + e.getMessage()); } /** エラーが起こってもアプリが強制終了しないよう、標準エラー出力にメッセージを表示して続行する */
            new AppFrame().setVisible(true); /** アプリのメイン画面であるAppFrameインスタンスを作成し、.setVisible(true)で画面上にウィンドウを表示する */
        });
    }
}
