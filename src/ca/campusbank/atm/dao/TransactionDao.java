package ca.campusbank.atm.dao;
import ca.campusbank.atm.model.BankTransaction;
import java.sql.*;
import java.math.BigDecimal;
import java.util.*;
public final class TransactionDao {
 public void insert(Connection c,int id,String type,BigDecimal amount,BigDecimal after)throws SQLException{
  try(PreparedStatement p=c.prepareStatement("INSERT INTO transactions(account_id,transaction_type,amount,balance_after) VALUES(?,?,?,?)")){
   p.setInt(1,id);p.setString(2,type);p.setBigDecimal(3,amount);p.setBigDecimal(4,after);p.executeUpdate();
  }
 }
 public List<BankTransaction> findRecent(int id)throws SQLException{
  List<BankTransaction> rows=new ArrayList<>();
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT transaction_id,transaction_time,transaction_type,amount,balance_after FROM transactions WHERE account_id=? ORDER BY transaction_time DESC,transaction_id DESC")){
   p.setInt(1,id);try(ResultSet r=p.executeQuery()){
    while(r.next())rows.add(new BankTransaction(r.getLong(1),r.getString(3),r.getBigDecimal(4),r.getBigDecimal(5),r.getTimestamp(2).toLocalDateTime()));
   }
  }return rows;
 }
}
