import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VetClinicApp extends JFrame {

    private DatabaseConnector connector;

    private JTable clientsTable;
    private JTable animalsTable;
    private JTable doctorsTable;
    private JTable servicesTable;
    private JTable appointmentsTable;

    public VetClinicApp(DatabaseConnector connector) {
        this.connector = connector;

        setTitle("Ветеринарная клиника");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
        loadAllTables();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 14));

        clientsTable = new JTable();
        animalsTable = new JTable();
        doctorsTable = new JTable();
        servicesTable = new JTable();
        appointmentsTable = new JTable();

        tabs.addTab("Клиенты", createTablePanel("Клиенты", clientsTable));
        tabs.addTab("Животные", createTablePanel("Животные", animalsTable));
        tabs.addTab("Врачи", createTablePanel("Врачи", doctorsTable));
        tabs.addTab("Услуги", createTablePanel("Услуги", servicesTable));
        tabs.addTab("Записи", createTablePanel("Записи на приём", appointmentsTable));
        tabs.addTab("Создать запись", new AppointmentFormPanel(connector, this));

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(68, 125, 170));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JLabel title = new JLabel("Ветеринарная клиника");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Данные загружаются из базы данных");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(230, 240, 250));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);

        panel.add(text, BorderLayout.WEST);

        JButton refreshButton = new JButton("Обновить все таблицы");
        refreshButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadAllTables();
            }
        });

        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTablePanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(244, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.BOLD, 22));

        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(label, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    public void loadAllTables() {
        try {
            clientsTable.setModel(connector.loadClientsTableModel());
            animalsTable.setModel(connector.loadAnimalsTableModel());
            doctorsTable.setModel(connector.loadDoctorsTableModel());
            servicesTable.setModel(connector.loadServicesTableModel());
            appointmentsTable.setModel(connector.loadAppointmentsTableModel());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка загрузки данных:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}