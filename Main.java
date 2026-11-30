package travel_diary;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** アプリケーションの開始地点となるクラスです。 */
public class Main {
    public static void main(String[] args) {
        // Swingの画面処理はイベントディスパッチスレッド上で開始します。
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception e) { System.err.println("外観設定を適用できませんでした: " + e.getMessage()); }
            new AppFrame().setVisible(true);
        });
    }
}
