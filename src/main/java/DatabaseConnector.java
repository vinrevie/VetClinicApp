import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DatabaseConnector {

    private DbConfig config;

    public DatabaseConnector(DbConfig config) {
        this.config = config;
    }

    public String buildJdbcUrl() {
        if (DbConfig.POSTGRESQL.equals(config.getDbType())) {
            return "jdbc:postgresql://"
                    + config.getHost()
                    + ":"
                    + config.getPort()
                    + "/"
                    + config.getDatabase();
        }

        if (DbConfig.RED_DB.equals(config.getDbType())) {
            return "jdbc:firebirdsql://"
                    + config.getHost()
                    + ":"
                    + config.getPort()
                    + "/"
                    + config.getDatabase();
        }

        return "";
    }

    private String getDriverClassName() {
        if (DbConfig.POSTGRESQL.equals(config.getDbType())) {
            return "org.postgresql.Driver";
        }

        if (DbConfig.RED_DB.equals(config.getDbType())) {
            return "org.firebirdsql.jdbc.FBDriver";
        }

        return "";
    }

    public Connection getConnection() throws ClassNotFoundException, SQLException {
        Class.forName(getDriverClassName());

        String url = buildJdbcUrl();
        Connection connection;

        if (DbConfig.RED_DB.equals(config.getDbType())) {
            Properties props = new Properties();
            props.setProperty("user", config.getUsername());
            props.setProperty("password", config.getPassword());
            props.setProperty("encoding", "WIN1251");
            props.setProperty("charSet", "WIN1251");

            connection = DriverManager.getConnection(url, props);
        } else {
            connection = DriverManager.getConnection(
                    url,
                    config.getUsername(),
                    config.getPassword()
            );
        }

        if (DbConfig.POSTGRESQL.equals(config.getDbType())) {
            preparePostgresSchema(connection);
        }

        return connection;
    }

    private void preparePostgresSchema(Connection connection) throws SQLException {
        String schema = config.getSchema();

        if (schema == null || schema.trim().isEmpty()) {
            return;
        }

        schema = schema.trim();

        Statement st = connection.createStatement();

        
        st.execute("SET search_path TO " + schema);

        st.close();
    }

    public void initializeDatabase() throws Exception {
        Connection connection = getConnection();

        createTablesIfNeeded(connection);
        insertTestDataIfNeeded(connection);

        connection.close();
    }

    private boolean tableExists(Connection connection, String tableName) {
        try {
            Statement st = connection.createStatement();
            st.executeQuery("SELECT 1 FROM " + tableName + " WHERE 1 = 0");
            st.close();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private void createTablesIfNeeded(Connection connection) throws SQLException {
        if (!tableExists(connection, "clients")) {
            executeUpdate(connection,
                    "CREATE TABLE clients (" +
                            "client_id INTEGER PRIMARY KEY, " +
                            "full_name VARCHAR(150) NOT NULL, " +
                            "phone VARCHAR(30) NOT NULL, " +
                            "email VARCHAR(100))"
            );
        }

        if (!tableExists(connection, "specializations")) {
            executeUpdate(connection,
                    "CREATE TABLE specializations (" +
                            "specialization_id INTEGER PRIMARY KEY, " +
                            "name VARCHAR(100) NOT NULL)"
            );
        }

        if (!tableExists(connection, "doctors")) {
            executeUpdate(connection,
                    "CREATE TABLE doctors (" +
                            "doctor_id INTEGER PRIMARY KEY, " +
                            "full_name VARCHAR(150) NOT NULL, " +
                            "phone VARCHAR(30), " +
                            "specialization_id INTEGER NOT NULL, " +
                            "FOREIGN KEY (specialization_id) REFERENCES specializations(specialization_id))"
            );
        }

        if (!tableExists(connection, "animals")) {
            executeUpdate(connection,
                    "CREATE TABLE animals (" +
                            "animal_id INTEGER PRIMARY KEY, " +
                            "name VARCHAR(80) NOT NULL, " +
                            "species VARCHAR(50) NOT NULL, " +
                            "breed VARCHAR(80), " +
                            "age INTEGER, " +
                            "client_id INTEGER NOT NULL, " +
                            "FOREIGN KEY (client_id) REFERENCES clients(client_id))"
            );
        }

        if (!tableExists(connection, "services")) {
            executeUpdate(connection,
                    "CREATE TABLE services (" +
                            "service_id INTEGER PRIMARY KEY, " +
                            "name VARCHAR(120) NOT NULL, " +
                            "price NUMERIC(10,2) NOT NULL, " +
                            "duration_minutes INTEGER NOT NULL)"
            );
        }

        if (!tableExists(connection, "appointments")) {
            executeUpdate(connection,
                    "CREATE TABLE appointments (" +
                            "appointment_id INTEGER PRIMARY KEY, " +
                            "client_id INTEGER NOT NULL, " +
                            "animal_id INTEGER NOT NULL, " +
                            "doctor_id INTEGER NOT NULL, " +
                            "service_id INTEGER NOT NULL, " +
                            "appointment_date DATE NOT NULL, " +
                            "appointment_time TIME NOT NULL, " +
                            "comment_text VARCHAR(300), " +
                            "status VARCHAR(30) NOT NULL, " +
                            "FOREIGN KEY (client_id) REFERENCES clients(client_id), " +
                            "FOREIGN KEY (animal_id) REFERENCES animals(animal_id), " +
                            "FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id), " +
                            "FOREIGN KEY (service_id) REFERENCES services(service_id))"
            );
        }
    }

    private void insertTestDataIfNeeded(Connection connection) throws SQLException {
        if (countRows(connection, "clients") == 0) {
            executeUpdate(connection, "INSERT INTO clients VALUES (1, 'Иванова Анна Петровна', '+7 900 111-22-33', 'ivanova@mail.ru')");
            executeUpdate(connection, "INSERT INTO clients VALUES (2, 'Петров Сергей Иванович', '+7 901 222-33-44', 'petrov@mail.ru')");
            executeUpdate(connection, "INSERT INTO clients VALUES (3, 'Смирнова Ольга Андреевна', '+7 902 333-44-55', 'smirnova@mail.ru')");
            executeUpdate(connection, "INSERT INTO clients VALUES (4, 'Кузнецов Дмитрий Олегович', '+7 903 444-55-66', 'kuznetsov@mail.ru')");
            executeUpdate(connection, "INSERT INTO clients VALUES (5, 'Соколова Мария Игоревна', '+7 904 555-66-77', 'sokolova@mail.ru')");
        }

        if (countRows(connection, "specializations") == 0) {
            executeUpdate(connection, "INSERT INTO specializations VALUES (1, 'Терапевт')");
            executeUpdate(connection, "INSERT INTO specializations VALUES (2, 'Хирург')");
            executeUpdate(connection, "INSERT INTO specializations VALUES (3, 'Дерматолог')");
            executeUpdate(connection, "INSERT INTO specializations VALUES (4, 'Стоматолог')");
            executeUpdate(connection, "INSERT INTO specializations VALUES (5, 'Диагност')");
        }

        if (countRows(connection, "doctors") == 0) {
            executeUpdate(connection, "INSERT INTO doctors VALUES (1, 'Орлова Наталья Викторовна', '+7 911 100-10-10', 1)");
            executeUpdate(connection, "INSERT INTO doctors VALUES (2, 'Мельников Илья Сергеевич', '+7 911 200-20-20', 2)");
            executeUpdate(connection, "INSERT INTO doctors VALUES (3, 'Фёдорова Елена Павловна', '+7 911 300-30-30', 3)");
            executeUpdate(connection, "INSERT INTO doctors VALUES (4, 'Васильев Андрей Николаевич', '+7 911 400-40-40', 4)");
            executeUpdate(connection, "INSERT INTO doctors VALUES (5, 'Громова Ирина Алексеевна', '+7 911 500-50-50', 5)");
        }

        if (countRows(connection, "animals") == 0) {
            executeUpdate(connection, "INSERT INTO animals VALUES (1, 'Барсик', 'Кот', 'Британская', 4, 1)");
            executeUpdate(connection, "INSERT INTO animals VALUES (2, 'Рекс', 'Собака', 'Овчарка', 6, 2)");
            executeUpdate(connection, "INSERT INTO animals VALUES (3, 'Луна', 'Кошка', 'Сфинкс', 2, 3)");
            executeUpdate(connection, "INSERT INTO animals VALUES (4, 'Бим', 'Собака', 'Такса', 5, 4)");
            executeUpdate(connection, "INSERT INTO animals VALUES (5, 'Кеша', 'Попугай', 'Волнистый', 1, 5)");
        }

        if (countRows(connection, "services") == 0) {
            executeUpdate(connection, "INSERT INTO services VALUES (1, 'Первичный осмотр', 1200.00, 30)");
            executeUpdate(connection, "INSERT INTO services VALUES (2, 'Вакцинация', 1800.00, 20)");
            executeUpdate(connection, "INSERT INTO services VALUES (3, 'Хирургическая консультация', 2000.00, 40)");
            executeUpdate(connection, "INSERT INTO services VALUES (4, 'Диагностика', 2500.00, 45)");
            executeUpdate(connection, "INSERT INTO services VALUES (5, 'Лечение зубов', 3000.00, 60)");
        }

        if (countRows(connection, "appointments") == 0) {
            executeUpdate(connection, "INSERT INTO appointments VALUES (1, 1, 1, 1, 1, '2026-05-25', '10:00:00', 'Первичный осмотр кота', 'Создана')");
            executeUpdate(connection, "INSERT INTO appointments VALUES (2, 2, 2, 2, 3, '2026-05-25', '12:00:00', 'Консультация хирурга', 'Создана')");
            executeUpdate(connection, "INSERT INTO appointments VALUES (3, 3, 3, 3, 4, '2026-05-26', '09:30:00', 'Проверка кожи', 'Создана')");
            executeUpdate(connection, "INSERT INTO appointments VALUES (4, 4, 4, 4, 5, '2026-05-26', '14:00:00', 'Осмотр зубов', 'Создана')");
            executeUpdate(connection, "INSERT INTO appointments VALUES (5, 5, 5, 5, 2, '2026-05-27', '11:00:00', 'Плановая вакцинация', 'Создана')");
        }
    }

    private int countRows(Connection connection, String tableName) throws SQLException {
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tableName);

        int count = 0;

        if (rs.next()) {
            count = rs.getInt(1);
        }

        rs.close();
        st.close();

        return count;
    }

    private void executeUpdate(Connection connection, String sql) throws SQLException {
        Statement st = connection.createStatement();
        st.executeUpdate(sql);
        st.close();
    }

    public DefaultTableModel loadClientsTableModel() throws Exception {
        return loadTableModel(
                "SELECT client_id AS \"ID\", " +
                        "full_name AS \"ФИО\", " +
                        "phone AS \"Телефон\", " +
                        "email AS \"Email\" " +
                        "FROM clients ORDER BY client_id"
        );
    }

    public DefaultTableModel loadAnimalsTableModel() throws Exception {
        return loadTableModel(
                "SELECT a.animal_id AS \"ID\", " +
                        "a.name AS \"Кличка\", " +
                        "a.species AS \"Вид\", " +
                        "a.breed AS \"Порода\", " +
                        "a.age AS \"Возраст\", " +
                        "c.full_name AS \"Владелец\" " +
                        "FROM animals a " +
                        "JOIN clients c ON a.client_id = c.client_id " +
                        "ORDER BY a.animal_id"
        );
    }

    public DefaultTableModel loadDoctorsTableModel() throws Exception {
        return loadTableModel(
                "SELECT d.doctor_id AS \"ID\", " +
                        "d.full_name AS \"ФИО\", " +
                        "s.name AS \"Специализация\", " +
                        "d.phone AS \"Телефон\" " +
                        "FROM doctors d " +
                        "JOIN specializations s ON d.specialization_id = s.specialization_id " +
                        "ORDER BY d.doctor_id"
        );
    }

    public DefaultTableModel loadServicesTableModel() throws Exception {
        return loadTableModel(
                "SELECT service_id AS \"ID\", " +
                        "name AS \"Услуга\", " +
                        "price AS \"Стоимость\", " +
                        "duration_minutes AS \"Длительность, мин\" " +
                        "FROM services ORDER BY service_id"
        );
    }

    public DefaultTableModel loadAppointmentsTableModel() throws Exception {
        return loadTableModel(
                "SELECT ap.appointment_id AS \"ID\", " +
                        "c.full_name AS \"Клиент\", " +
                        "a.name AS \"Животное\", " +
                        "d.full_name AS \"Врач\", " +
                        "sv.name AS \"Услуга\", " +
                        "ap.appointment_date AS \"Дата\", " +
                        "ap.appointment_time AS \"Время\", " +
                        "ap.status AS \"Статус\" " +
                        "FROM appointments ap " +
                        "JOIN clients c ON ap.client_id = c.client_id " +
                        "JOIN animals a ON ap.animal_id = a.animal_id " +
                        "JOIN doctors d ON ap.doctor_id = d.doctor_id " +
                        "JOIN services sv ON ap.service_id = sv.service_id " +
                        "ORDER BY ap.appointment_id"
        );
    }

    private DefaultTableModel loadTableModel(String sql) throws Exception {
        Connection connection = getConnection();
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(sql);

        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        DefaultTableModel model = new DefaultTableModel();

        for (int i = 1; i <= columnCount; i++) {
            model.addColumn(metaData.getColumnLabel(i));
        }

        while (rs.next()) {
            Object[] row = new Object[columnCount];

            for (int i = 1; i <= columnCount; i++) {
                row[i - 1] = rs.getObject(i);
            }

            model.addRow(row);
        }

        rs.close();
        st.close();
        connection.close();

        return model;
    }

    public List<String[]> loadComboData(String tableName) throws Exception {
        List<String[]> list = new ArrayList<String[]>();

        String sql = "";

        if ("clients".equals(tableName)) {
            sql = "SELECT client_id, full_name FROM clients ORDER BY client_id";
        } else if ("animals".equals(tableName)) {
            sql = "SELECT animal_id, name FROM animals ORDER BY animal_id";
        } else if ("doctors".equals(tableName)) {
            sql = "SELECT doctor_id, full_name FROM doctors ORDER BY doctor_id";
        } else if ("services".equals(tableName)) {
            sql = "SELECT service_id, name FROM services ORDER BY service_id";
        }

        Connection connection = getConnection();
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            list.add(new String[]{
                    String.valueOf(rs.getInt(1)),
                    rs.getString(2)
            });
        }

        rs.close();
        st.close();
        connection.close();

        return list;
    }

    public void createAppointment(int clientId, int animalId, int doctorId, int serviceId,
                                  String date, String time, String comment) throws Exception {
        Connection connection = getConnection();

        int newId = getNextId(connection, "appointments", "appointment_id");

        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO appointments " +
                        "(appointment_id, client_id, animal_id, doctor_id, service_id, " +
                        "appointment_date, appointment_time, comment_text, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
        );

        ps.setInt(1, newId);
        ps.setInt(2, clientId);
        ps.setInt(3, animalId);
        ps.setInt(4, doctorId);
        ps.setInt(5, serviceId);
        ps.setDate(6, Date.valueOf(date));
        ps.setTime(7, Time.valueOf(time + ":00"));
        ps.setString(8, comment);
        ps.setString(9, "Создана");

        ps.executeUpdate();

        ps.close();
        connection.close();
    }

    private int getNextId(Connection connection, String tableName, String idColumn) throws SQLException {
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(
                "SELECT COALESCE(MAX(" + idColumn + "), 0) + 1 FROM " + tableName
        );

        int id = 1;

        if (rs.next()) {
            id = rs.getInt(1);
        }

        rs.close();
        st.close();

        return id;
    }
}