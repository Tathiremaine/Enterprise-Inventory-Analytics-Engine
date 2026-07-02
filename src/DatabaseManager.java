import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager
{
    private static final String URL = "jdbc:mysql://localhost:3306/inventory_db";
    private static final String USER = "root";
    private static final String PASSWORD ="Hat909317!";

    //@return
    //@throws

    public static Connection getConnection() throws SQLException
    {
        try
        {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } 
        catch (ClassNotFoundException e)
            {
                throw new SQLException ("MySQL JDBC Driver not found in project lib folder.", e);
            }
    }

}