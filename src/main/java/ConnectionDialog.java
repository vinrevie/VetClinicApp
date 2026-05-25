import javax.swing.*;
import java.awt.*;

public class ConnectionDialog extends JDialog {

    private JComboBox<String> dbTypeCombo;
    private JTextField hostField;
    private JTextField portField;
    private JTextField dbNameField;
    private JTextField schemaField;
    private JTextField userField;
    private JPasswordField passwordField;
    private JTextArea resultArea;

    private DbConfig config;

    public ConnectionDialog(Frame owner) {
        super(owner, "Подключение к базе данных", true);

        setSize(620, 520);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initUI();
        applyDefaults();
    }

    public DbConfig getConfig() {
        return config;
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(244, 247, 250));

        JLabel title = new JLabel("Настройка подключения к БД");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        mainPanel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 230)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        dbTypeCombo = new JComboBox<String>(new String[]{
                DbConfig.POSTGRESQL,
                DbConfig.RED_DB
        });

        hostField = new JTextField();
        portField = new JTextField();
        dbNameField = new JTextField();
        schemaField = new JTextField();
        userField = new JTextField();
        passwordField = new JPasswordField();

        dbTypeCombo.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                applyDefaults();
            }
        });

        addRow(form, gbc, 0, "Тип БД:", dbTypeCombo);
        addRow(form, gbc, 1, "Хост:", hostField);
        addRow(form, gbc, 2, "Порт:", portField);
        addRow(form, gbc, 3, "База данных:", dbNameField);
        addRow(form, gbc, 4, "Схема:", schemaField);
        addRow(form, gbc, 5, "Пользователь:", userField);
        addRow(form, gbc, 6, "Пароль:", passwordField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        JButton cancelButton = new JButton("Отмена");
        JButton connectButton = new JButton("Подключиться");

        connectButton.setBackground(new Color(68, 125, 170));
        connectButton.setForeground(Color.WHITE);
        connectButton.setFocusPainted(false);

        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                config = null;
                dispose();
            }
        });

        connectButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                connectAndInitialize();
            }
        });

        buttons.add(cancelButton);
        buttons.add(connectButton);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);

        mainPanel.add(form, BorderLayout.CENTER);

        resultArea = new JTextArea(7, 50);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        mainPanel.add(new JScrollPane(resultArea), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void applyDefaults() {
        String type = (String) dbTypeCombo.getSelectedItem();

        if (DbConfig.POSTGRESQL.equals(type)) {
            hostField.setText("3e24e-rw.db.pub.dbaas.postgrespro.ru");
            portField.setText("5432");
            dbNameField.setText("dbstud");
            schemaField.setText("savelieva_oa");
            userField.setText("savelieva_oa");
            schemaField.setEnabled(true);
        } else {
            hostField.setText("192.168.1.6");
            portField.setText("3050");
            dbNameField.setText("emp");
            schemaField.setText("");
            userField.setText("user113");
            schemaField.setEnabled(false);
        }

        passwordField.setText("");
        resultArea.setText("");
    }

    private DbConfig readConfig() {
        return new DbConfig(
                (String) dbTypeCombo.getSelectedItem(),
                hostField.getText().trim(),
                portField.getText().trim(),
                dbNameField.getText().trim(),
                schemaField.getText().trim(),
                userField.getText().trim(),
                new String(passwordField.getPassword())
        );
    }

    private void connectAndInitialize() {
        resultArea.setText("Подключение к базе данных...\n");

        try {
            DbConfig tempConfig = readConfig();
            DatabaseConnector connector = new DatabaseConnector(tempConfig);

            resultArea.append("URL: " + connector.buildJdbcUrl() + "\n");
            resultArea.append("Создание таблиц и тестовых данных...\n");

            connector.initializeDatabase();

            resultArea.append("\n✓ Подключение успешно.\n");
            resultArea.append("✓ Таблицы проверены/созданы.\n");
            resultArea.append("✓ Тестовые данные добавлены при необходимости.\n");

            config = tempConfig;

            JOptionPane.showMessageDialog(
                    this,
                    "Подключение выполнено успешно!",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

        } catch (Exception e) {
            resultArea.append("\n✗ Ошибка подключения:\n");
            resultArea.append(e.getMessage() + "\n");

            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось подключиться к базе данных:\n" + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }
}