
package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author MITUSER-1
 */
public class DatabaseConnection {
   private String username="root";
   private String password="";
   private String database="pos";
   
      
    public Connection getConnection() throws ClassNotFoundException{ 
        Connection con = null;
        String url = "jdbc:mysql://localhost:3306/pos";
        Class.forName("com.mysql.cj.jdbc.Driver");
        System.out.println("load driver.....");
        try {
       con = DriverManager.getConnection(url, username, password);
         System.out.println("database connected");
        } catch (SQLException ex) {
            System.out.println("not connected");
        }
        return con;
    }

    public static Connection connect() throws ClassNotFoundException {
        return new DatabaseConnection().getConnection();
    }

}
