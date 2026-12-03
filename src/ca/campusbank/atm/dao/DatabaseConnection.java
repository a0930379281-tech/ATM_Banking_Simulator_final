package ca.campusbank.atm.dao;
import java.sql.*;
public final class DatabaseConnection {
 private DatabaseConnection(){}
 public static Connection getConnection() throws SQLException {
  String url=System.getenv().getOrDefault("ATM_DB_URL","jdbc:mysql://localhost:3306/campus_atm_db?useSSL=false&serverTimezone=UTC");
  return DriverManager.getConnection(url,System.getenv().getOrDefault("ATM_DB_USER","root"),System.getenv().getOrDefault("ATM_DB_PASSWORD",""));
 }
}
