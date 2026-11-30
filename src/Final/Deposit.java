package Final;

public class Deposit extends Transaction { 
	
	 public Deposit(int transactionId, int goalId,
             double amount, String date) {
     super(transactionId, goalId, amount, date);
}

	 @Override
	 public double getSignedAmount() {
	 return amount;
}

	 @Override
	 public String getType() {
     return "DEPOSIT";
}

}
