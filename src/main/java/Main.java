import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ConnectionDialog dialog = new ConnectionDialog(null);
                dialog.setVisible(true);

                DbConfig config = dialog.getConfig();

                if (config == null) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Подключение не выполнено. Приложение будет закрыто.",
                            "Выход",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    System.exit(0);
                }

                DatabaseConnector connector = new DatabaseConnector(config);

                VetClinicApp app = new VetClinicApp(connector);
                app.setVisible(true);
            }
        });
    }
}