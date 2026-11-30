package Final;

public class Withdrawal extends Transaction {
	  public Withdrawal(int transactionId, int goalId,
              double amount, String date) {

		  super(transactionId, goalId, amount, date);
}

	  @Override
	  public double getSignedAmount() {
		  return -amount;
}

	  @Override
	  public String getType() {
		  return "WITHDRAWAL";
}

}
