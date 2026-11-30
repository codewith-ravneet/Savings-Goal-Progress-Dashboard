package Final;

public abstract class Transaction implements Displayable {
	 protected int transactionId;
	    protected int goalId;
	    protected double amount;
	    protected String date;

	    public Transaction(int transactionId, int goalId,
	                       double amount, String date) {

	        this.transactionId = transactionId;
	        this.goalId = goalId;
	        this.amount = amount;
	        this.date = date;
	    }

	    public int getGoalId() {
	        return goalId;
	    }

	    public double getAmount() {
	        return amount;
	    }

	    public String getDate() {
	        return date;
	    }

	    public int getTransactionId() {
	        return transactionId;
	    }

	    // Abstract methods

	    public abstract double getSignedAmount();

	    public abstract String getType();

	    @Override
	    public String getDetails() {
	        return transactionId + " | Goal ID: " + goalId +
	               " | " + getType() +
	               " | Rs. " + amount +
	               " | " + date;
	    }

	    public String toFileString() {
	        return transactionId + "|" + goalId + "|" +
	               getType() + "|" + amount + "|" + date;
	    }

}
