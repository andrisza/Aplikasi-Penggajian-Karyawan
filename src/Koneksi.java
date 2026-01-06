import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Koneksi {
    private static Connection mysqlconfig;
    
    public static Connection configDB() throws SQLException {
        try {
            String url = "jdbc:mysql://localhost:3306/db_penggajian"; // url database
            String user = "root"; // user database
            String pass = ""; // password database
            
            DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
            mysqlconfig = DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Koneksi Gagal: " + e.getMessage());
        }
        return mysqlconfig;
    }

    // --- TAMBAHKAN BAGIAN INI UNTUK TESTING ---
    public static void main(String[] args) {
        try {
            Connection c = configDB();
            if (c != null) {
                JOptionPane.showMessageDialog(null, "Tes Koneksi Berhasil!");
            }
        } catch (SQLException e) {
            // Error sudah ditangani di atas
        }
    }
    // -------------------------------------------
}