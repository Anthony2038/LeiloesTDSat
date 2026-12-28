
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Adm
 */
public class conectaDAO {

    public java.sql.Connection connectDB() throws java.sql.SQLException {
        return java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost/uc11?user=root&password=");
    }
}
