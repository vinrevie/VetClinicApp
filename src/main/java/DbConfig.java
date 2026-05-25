public class DbConfig {

    public static final String POSTGRESQL = "PostgreSQL";
    public static final String RED_DB = "Ред БД / Firebird";

    private String dbType;
    private String host;
    private String port;
    private String database;
    private String schema;
    private String username;
    private String password;

    public DbConfig(String dbType, String host, String port, String database,
                    String schema, String username, String password) {
        this.dbType = dbType;
        this.host = host;
        this.port = port;
        this.database = database;
        this.schema = schema;
        this.username = username;
        this.password = password;
    }

    public String getDbType() {
        return dbType;
    }

    public String getHost() {
        return host;
    }

    public String getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }

    public String getSchema() {
        return schema;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}