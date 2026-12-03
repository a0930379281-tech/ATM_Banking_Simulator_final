package ca.campusbank.atm.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public final class BankTransaction {
 private final long transactionId; private final String transactionType; private final BigDecimal amount,balanceAfter; private final LocalDateTime transactionTime;
 public BankTransaction(long id,String type,BigDecimal amount,BigDecimal balance,LocalDateTime time){
  if(id<=0||type==null||type.isBlank()||amount==null||amount.signum()<=0||balance==null||balance.signum()<0||time==null)throw new IllegalArgumentException("Invalid transaction");
  this.transactionId=id;this.transactionType=type;this.amount=amount;this.balanceAfter=balance;this.transactionTime=time;
 }
 public long getTransactionId(){return transactionId;}public String getTransactionType(){return transactionType;}
 public BigDecimal getAmount(){return amount;}public BigDecimal getBalanceAfter(){return balanceAfter;}
 public LocalDateTime getTransactionTime(){return transactionTime;}
}
