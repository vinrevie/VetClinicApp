import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AppointmentFormPanel extends JPanel {

    private DatabaseConnector connector;
    private VetClinicApp mainApp;

    private JComboBox<ComboItem> clientCombo;
    private JComboBox<ComboItem> animalCombo;
    private JComboBox<ComboItem> doctorCombo;
    private JComboBox<ComboItem> serviceCombo;

    private JTextField dateField;
    private JTextField timeField;
    private JTextArea commentArea;

    public AppointmentFormPanel(DatabaseConnector connector, VetClinicApp mainApp) {
        this.connector = connector;
        this.mainApp = mainApp;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(244, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initUI();
        loadComboData();
    }

    private void initUI() {
        JLabel title = new JLabel("Создание записи на приём");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        clientCombo = new JComboBox<ComboItem>();
        animalCombo = new JComboBox<ComboItem>();
        doctorCombo = new JComboBox<ComboItem>();
        serviceCombo = new JComboBox<ComboItem>();

        dateField = new JTextField("2026-05-25");
        timeField = new JTextField("12:00");
        commentArea = new JTextArea(4, 30);

        addRow(form, gbc, 0, "Клиент:", clientCombo);
        addRow(form, gbc, 1, "Животное:", animalCombo);
        addRow(form, gbc, 2, "Врач:", doctorCombo);
        addRow(form, gbc, 3, "Услуга:", serviceCombo);
        addRow(form, gbc, 4, "Дата:", dateField);
        addRow(form, gbc, 5, "Время:", timeField);
        addRow(form, gbc, 6, "Комментарий:", new JScrollPane(commentArea));

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        JButton reloadButton = new JButton("Обновить списки");
        JButton createButton = new JButton("Создать запись");

        createButton.setBackground(new Color(68, 125, 170));
        createButton.setForeground(Color.WHITE);

        reloadButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                loadComboData();
            }
        });

        createButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                createAppointment();
            }
        });

        buttons.add(reloadButton);
        buttons.add(createButton);

        add(buttons, BorderLayout.SOUTH);
    }

    private void loadComboData() {
        try {
            fillCombo(clientCombo, connector.loadComboData("clients"));
            fillCombo(animalCombo, connector.loadComboData("animals"));
            fillCombo(doctorCombo, connector.loadComboData("doctors"));
            fillCombo(serviceCombo, connector.loadComboData("services"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка загрузки списков:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void fillCombo(JComboBox<ComboItem> combo, List<String[]> data) {
        combo.removeAllItems();

        for (int i = 0; i < data.size(); i++) {
            String[] row = data.get(i);
            int id = Integer.parseInt(row[0]);
            String name = row[1];

            combo.addItem(new ComboItem(id, name));
        }
    }

    private void createAppointment() {
        try {
            ComboItem client = (ComboItem) clientCombo.getSelectedItem();
            ComboItem animal = (ComboItem) animalCombo.getSelectedItem();
            ComboItem doctor = (ComboItem) doctorCombo.getSelectedItem();
            ComboItem service = (ComboItem) serviceCombo.getSelectedItem();

            if (client == null || animal == null || doctor == null || service == null) {
                JOptionPane.showMessageDialog(this, "Заполните все поля.");
                return;
            }

            connector.createAppointment(
                    client.getId(),
                    animal.getId(),
                    doctor.getId(),
                    service.getId(),
                    dateField.getText().trim(),
                    timeField.getText().trim(),
                    commentArea.getText().trim()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Запись успешно создана!",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE
            );

            mainApp.loadAllTables();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка создания записи:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private static class ComboItem {
        private int id;
        private String name;

        public ComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String toString() {
            return name;
        }
    }
}