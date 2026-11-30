package Final;

public class SavingsGoal implements Displayable, Comparable<SavingsGoal> {
	 private int goalId;
	    private String goalName;
	    private double targetAmount;
	    private String deadline;
	    private double monthlyContribution;

	    public SavingsGoal(int goalId, String goalName,
	                       double targetAmount, String deadline,
	                       double monthlyContribution) {

	        this.goalId = goalId;
	        this.goalName = goalName;
	        this.targetAmount = targetAmount;
	        this.deadline = deadline;
	        this.monthlyContribution = monthlyContribution;
	    }

	    // Getters

	    public int getGoalId() {
	        return goalId;
	    }

	    public String getGoalName() {
	        return goalName;
	    }

	    public double getTargetAmount() {
	        return targetAmount;
	    }

	    public String getDeadline() {
	        return deadline;
	    }

	    public double getMonthlyContribution() {
	        return monthlyContribution;
	    }

	    // Interface implementation

	    @Override
	    public String getDetails() {
	        return "Goal: " + goalName +
	               " | Target: Rs. " + targetAmount +
	               " | Deadline: " + deadline;
	    }

	    // Comparable implementation

	    @Override
	    public int compareTo(SavingsGoal other) {
	        return Double.compare(this.targetAmount, other.targetAmount);
	    }

	    public String toFileString() {
	        return goalId + "|" + goalName + "|" +
	               targetAmount + "|" + deadline + "|" +
	               monthlyContribution;
	    }

}
