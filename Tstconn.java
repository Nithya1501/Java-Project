import java.sql.*;
public class Tstconn {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://127.0.0.1:3306/grading_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "root";
        String pass = "1234";
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connected to: " + c.getMetaData().getURL());
            System.out.println("Product: " + c.getMetaData().getDatabaseProductName());
        }
    }
}