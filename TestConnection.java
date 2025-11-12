import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        Connection con = null;

        try {
            // Load the Oracle JDBC Driver
            Class.forName("oracle.jdbc.driver.OracleDriver");

            // Connection URL
            String url = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
            String user = "manohar";
            String password = "manoahar123";


            // Connect to DB
            con = DriverManager.getConnection(url, user, password);

            System.out.println("Connection successful!");

            con.close();
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
