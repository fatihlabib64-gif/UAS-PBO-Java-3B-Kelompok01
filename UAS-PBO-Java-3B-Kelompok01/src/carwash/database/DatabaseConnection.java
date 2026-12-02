package carwash.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String HOST = "localhost";
    // bisa diganti saat menjalankan: java -Dcarwash.db.port=3307 ...
    private static final int    PORT = Integer.getInteger("carwash.db.port", 3306);
    private static final String DB   = "db_carwash";
    private static final String URL  = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB
            + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = ""; // XAMPP default tanpa password

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        DriverManager.setLoginTimeout(5);
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static String getNamaDatabase() { return DB; }
}
