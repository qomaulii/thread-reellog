
import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class App {

    public static void main(String[] args) {

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            System.out.println("================================");
            System.out.println("     REELLOG DATABASE TEST");
            System.out.println("================================");

            System.out.println("Koneksi database berhasil!");
            System.out.println("Database: " + connection.getCatalog());

        } catch (SQLException e) {
            System.out.println("Koneksi database gagal!");
            e.printStackTrace();
        }
    }
}
