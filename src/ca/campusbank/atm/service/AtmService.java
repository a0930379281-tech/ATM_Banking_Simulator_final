package ca.campusbank.atm.service;
import ca.campusbank.atm.dao.*;
import ca.campusbank.atm.model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
public final class AtmService {
 private final AccountDao accounts=new AccountDao();
 private final TransactionDao transactions=new TransactionDao();
 public Account login(String number,String pin)throws SQLException{
  if(number==null||number.isBlank()||pin==null||pin.isBlank())throw new IllegalArgumentException("Enter account number and PIN.");
  Account a=accounts.findByCredentials(number.trim(),pin);
  if(a==null)throw new IllegalArgumentException("Invalid account number or PIN.");return a;
 }
 public Account getAccount(int id)throws SQLException{return accounts.findById(id);}
 public BigDecimal balance(int id)throws SQLException{Account a=getAccount(id);if(a==null)throw new IllegalArgumentException("Account not found.");return a.getBalance();}
 public List<BankTransaction> history(int id)throws SQLException{return transactions.findRecent(id);}
 public Account deposit(int id,BigDecimal amount)throws SQLException{return process(id,amount,"DEPOSIT");}
 public Account withdraw(int id,BigDecimal amount)throws SQLException{return process(id,amount,"WITHDRAWAL");}
 public BigDecimal change(int id,BigDecimal amount,boolean withdrawal)throws SQLException{return process(id,amount,withdrawal?"WITHDRAWAL":"DEPOSIT").getBalance();}
 public static BigDecimal parseAmount(String value){try{BigDecimal a=new BigDecimal(value.trim());validate(a);return a.setScale(2);}catch(Exception e){throw new IllegalArgumentException("Enter a positive amount with at most two decimal places.");}}
 private static void validate(BigDecimal amount){if(amount==null||amount.signum()<=0||amount.scale()>2||amount.compareTo(new BigDecimal("9999999999.99"))>0)throw new IllegalArgumentException("Invalid amount.");}
 private Account process(int id,BigDecimal amount,String type)throws SQLException{
  validate(amount);
  try(Connection c=DatabaseConnection.getConnection()){
   c.setAutoCommit(false);
   try{
    BigDecimal before=accounts.lockedBalance(c,id);
    if(type.equals("WITHDRAWAL")&&before.compareTo(amount)<0)throw new IllegalArgumentException("Insufficient funds.");
    BigDecimal after=type.equals("WITHDRAWAL")?before.subtract(amount):before.add(amount);
    if(after.compareTo(new BigDecimal("9999999999.99"))>0)throw new IllegalArgumentException("Account balance limit exceeded.");
    accounts.updateBalance(c,id,after);
    transactions.insert(c,id,type,amount,after);
    c.commit();
    Account a=accounts.findById(id);if(a==null)throw new SQLException("Account disappeared after update");return new Account(a.getAccountId(),a.getAccountNumber(),a.getCustomerName(),after);
   }catch(SQLException|RuntimeException e){try{c.rollback();}catch(SQLException re){e.addSuppressed(re);}throw e;}
   finally{c.setAutoCommit(true);}
  }
 }
}
