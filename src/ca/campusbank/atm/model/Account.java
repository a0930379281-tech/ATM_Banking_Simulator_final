package ca.campusbank.atm.model;
import java.math.BigDecimal;
public final class Account {
 private final int accountId; private final String accountNumber, customerName; private final BigDecimal balance;
 public Account(int id,String number,String name,BigDecimal balance){
  if(id<=0||number==null||number.isBlank()||name==null||name.isBlank()||balance==null||balance.signum()<0)throw new IllegalArgumentException("Invalid account data");
  this.accountId=id;this.accountNumber=number;this.customerName=name;this.balance=balance;
 }
 public int getAccountId(){return accountId;} public String getAccountNumber(){return accountNumber;}
 public String getCustomerName(){return customerName;} public BigDecimal getBalance(){return balance;}
}
