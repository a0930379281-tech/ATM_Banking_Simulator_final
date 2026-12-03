package ca.campusbank.atm.dao;
import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.service.PinHasher;
import java.sql.*;
import java.math.BigDecimal;
public final class AccountDao {
 private Account map(ResultSet r)throws SQLException{return new Account(r.getInt("account_id"),r.getString("account_number"),r.getString("customer_name"),r.getBigDecimal("balance"));}
 public Account findByCredentials(String number,String pin)throws SQLException{
  String sql="SELECT account_id,account_number,customer_name,balance FROM accounts WHERE account_number=? AND pin_hash=?";
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
   p.setString(1,number);p.setString(2,PinHasher.sha256(pin));try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}
  }
 }
 public Account findById(int id)throws SQLException{
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT account_id,account_number,customer_name,balance FROM accounts WHERE account_id=?")){
   p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}
  }
 }
 public BigDecimal lockedBalance(Connection c,int id)throws SQLException{
  try(PreparedStatement p=c.prepareStatement("SELECT balance FROM accounts WHERE account_id=? FOR UPDATE")){
   p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())throw new IllegalArgumentException("Account not found.");return r.getBigDecimal(1);}
  }
 }
 public void updateBalance(Connection c,int id,BigDecimal balance)throws SQLException{
  try(PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=? WHERE account_id=?")){
   p.setBigDecimal(1,balance);p.setInt(2,id);if(p.executeUpdate()!=1)throw new SQLException("Account update failed");
  }
 }
}
