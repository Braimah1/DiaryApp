package db;

import java.sql.*;

public class ConnectDb {


    public void loadDriver(){

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch (ClassNotFoundException e){
            System.out.println("Driver class required to be loaded not found");
        }
    }


    public Connection connectToDb(String url, String username, String password){
        try {
           return DriverManager.getConnection(url, username, password);
        }catch (SQLException e){
            System.out.println("Your url, username or password to connect to the database is invalid");
        }
        throw new RuntimeException("Database connection failed");
    }



    public static PreparedStatement createStatement(Connection connect, String sql) {

        try {
            return connect.prepareStatement(sql);
        }catch (SQLException e){
            System.out.println("Failed to create statement, check your connect object for errors");
        }

        throw new RuntimeException("Database connection failed");


    }




    public void closeAllConnections(Connection connect, PreparedStatement statement){

        try {
            if(statement != null) {
                statement.close();
            }

            if(connect != null) {
                connect.close();
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}
