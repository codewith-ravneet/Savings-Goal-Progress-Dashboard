package Final;
import java.util.*;
import java.io.*;

public class SavingsDashboard {
	static Scanner sc = new Scanner(System.in);

    static ArrayList<SavingsGoal> goals = new ArrayList<>();
    static ArrayList<Transaction> transactions = new ArrayList<>();
    static HashMap<Integer, SavingsGoal> goalMap = new HashMap<>();

    static int nextGoalId = 1;
    static int nextTransactionId = 1;

    static final String GOAL_FILE = "goals.txt";
    static final String TRANSACTION_FILE = "transactions.txt";

    // =========================================
    // MAIN METHOD
    // =========================================

    public static void main(String[] args) {

        loadData();

        int choice;

        do {

            System.out.println("\n==================================");
            System.out.println(" SAVINGS GOAL PROGRESS DASHBOARD");
            System.out.println("==================================");

            System.out.println("1. Create New Savings Goal");
            System.out.println("2. View All Savings Goals");
            System.out.println("3. Record Deposit");
            System.out.println("4. Record Withdrawal");
            System.out.println("5. View Goal Progress");
            System.out.println("6. Compare Planned vs Actual");
            System.out.println("7. Monthly Contribution Summary");
            System.out.println("8. Overall Savings Report");
            System.out.println("9. View Transaction History");
            System.out.println("10. Sort Goals by Target Amount");
            System.out.println("11. Exit");

            choice = readInt("Enter your choice: ");

            try {

                switch (choice) {

                    case 1:
                        createGoal();
                        break;

                    case 2:
                        viewGoals();
                        break;

                    case 3:
                        recordTransaction(true);
                        break;

                    case 4:
                        recordTransaction(false);
                        break;

                    case 5:
                        viewProgress();
                        break;

                    case 6:
                        compareSavings();
                        break;

                    case 7:
                        monthlySummary();
                        break;

                    case 8:
                        overallReport();
                        break;

                    case 9:
                        transactionHistory();
                        break;

                    case 10:
                        sortGoals();
                        break;

                    case 11:
                        saveData();
                        System.out.println("Data saved successfully!");
                        System.out.println("Thank you!");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (InvalidAmountException |
                     InsufficientBalanceException e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != 11);

        sc.close();
    }

    // =========================================
    // CREATE GOAL
    // =========================================

    static void createGoal() {

        System.out.println("\n--- CREATE NEW GOAL ---");

        System.out.print("Enter goal name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty() || name.contains("|")) {
            System.out.println("Invalid goal name!");
            return;
        }

        double target = readDouble("Enter target amount: ");
        double monthly = readDouble("Enter monthly contribution: ");

        System.out.print("Enter deadline (YYYY-MM-DD): ");
        String deadline = sc.nextLine().trim();

        if (!deadline.matches("\\d{4}-\\d{2}-\\d{2}")) {
            System.out.println("Invalid date format!");
            return;
        }

        SavingsGoal goal = new SavingsGoal(
            nextGoalId++, name, target, deadline, monthly
        );

        goals.add(goal);
        goalMap.put(goal.getGoalId(), goal);

        saveData();

        System.out.println("Goal created successfully!");
        System.out.println("Your Goal ID: " + goal.getGoalId());
    }

    // =========================================
    // VIEW ALL GOALS
    // =========================================

    static void viewGoals() {

        System.out.println("\n--- ALL SAVINGS GOALS ---");

        if (goals.isEmpty()) {
            System.out.println("No goals available!");
            return;
        }

        Iterator<SavingsGoal> it = goals.iterator();

        while (it.hasNext()) {

            SavingsGoal g = it.next();

            System.out.println("\n" + g.getDetails());
            System.out.println(
                "Current Balance: Rs. " + getBalance(g.getGoalId())
            );
        }
    }

    // =========================================
    // DEPOSIT / WITHDRAWAL
    // =========================================

    static void recordTransaction(boolean isDeposit)
        throws InvalidAmountException,
               InsufficientBalanceException {

        System.out.println("\n--- TRANSACTION ENTRY ---");

        int id = readInt("Enter Goal ID: ");

        SavingsGoal goal = goalMap.get(id);

        if (goal == null) {
            System.out.println("Goal not found!");
            return;
        }

        double amount = readDouble("Enter amount: ");

        if (amount <= 0) {
            throw new InvalidAmountException(
                "Amount must be greater than zero."
            );
        }

        double balance = getBalance(id);

        if (!isDeposit && amount > balance) {
            throw new InsufficientBalanceException(
                "Withdrawal exceeds available balance!"
            );
        }

        System.out.print("Enter date (YYYY-MM-DD): ");
        String date = sc.nextLine().trim();

        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            System.out.println("Invalid date format!");
            return;
        }

        Transaction t;

        if (isDeposit) {
            t = new Deposit(nextTransactionId++, id, amount, date);
        } else {
            t = new Withdrawal(nextTransactionId++, id, amount, date);
        }

        transactions.add(t);

        saveData();

        System.out.println("Transaction successful!");
        System.out.println("Updated Balance: Rs. " + getBalance(id));
    }

    // =========================================
    // CALCULATE BALANCE
    // =========================================

    static double getBalance(int goalId) {

        return transactions.stream()
            .filter(t -> t.getGoalId() == goalId)
            .mapToDouble(t -> t.getSignedAmount())
            .sum();
    }

    // =========================================
    // VIEW GOAL PROGRESS
    // =========================================

    static void viewProgress() {

        System.out.println("\n--- GOAL PROGRESS ---");

        int id = readInt("Enter Goal ID: ");

        SavingsGoal g = goalMap.get(id);

        if (g == null) {
            System.out.println("Goal not found!");
            return;
        }

        double balance = getBalance(id);
        double percentage = (balance / g.getTargetAmount()) * 100;
        double remaining = Math.max(0, g.getTargetAmount() - balance);

        StringBuilder report = new StringBuilder();

        report.append("\nGoal Name: ").append(g.getGoalName());
        report.append("\nTarget Amount: Rs. ").append(g.getTargetAmount());
        report.append("\nCurrent Balance: Rs. ").append(balance);
        report.append("\nCompletion: ")
              .append(String.format("%.2f", percentage))
              .append("%");
        report.append("\nRemaining: Rs. ").append(remaining);
        report.append("\nDeadline: ").append(g.getDeadline());

        if (balance >= g.getTargetAmount()) {
            report.append("\nStatus: GOAL COMPLETED");
        } else {
            report.append("\nStatus: IN PROGRESS");
        }

        System.out.println(report);
    }

    // =========================================
    // PLANNED VS ACTUAL SAVINGS
    // =========================================

    static void compareSavings() {

        System.out.println("\n--- SAVINGS COMPARISON ---");

        if (goals.isEmpty()) {
            System.out.println("No goals available!");
            return;
        }

        for (SavingsGoal g : goals) {

            int months = readInt(
                "\nEnter elapsed months for " + g.getGoalName() + ": "
            );

            if (months < 0) {
                System.out.println("Invalid months!");
                continue;
            }

            double planned = g.getMonthlyContribution() * months;

            double actual = transactions.stream()
                .filter(t -> t.getGoalId() == g.getGoalId())
                .filter(t -> t instanceof Deposit)
                .mapToDouble(t -> t.getAmount())
                .sum();

            double difference = actual - planned;

            System.out.println("\nGoal: " + g.getGoalName());
            System.out.println("Planned: Rs. " + planned);
            System.out.println("Actual: Rs. " + actual);
            System.out.println("Difference: Rs. " + difference);

            if (difference > 0) {
                System.out.println("Status: AHEAD OF SCHEDULE");
            } else if (difference < 0) {
                System.out.println("Status: BEHIND SCHEDULE");
            } else {
                System.out.println("Status: ON TRACK");
            }
        }
    }

    // =========================================
    // MONTHLY CONTRIBUTION SUMMARY
    // =========================================
  
    static void monthlySummary() {

        System.out.println("\n--- MONTHLY SUMMARY ---");

        System.out.print("Enter month (YYYY-MM): ");
        String month = sc.nextLine().trim();

        if (!month.matches("\\d{4}-\\d{2}")) {
            System.out.println("Invalid month format!");
            return;
        }

        double deposits = transactions.stream()
            .filter(t -> t instanceof Deposit)
            .filter(t -> t.getDate().startsWith(month))
            .mapToDouble(t -> t.getAmount())
            .sum();

        double withdrawals = transactions.stream()
            .filter(t -> t instanceof Withdrawal)
            .filter(t -> t.getDate().startsWith(month))
            .mapToDouble(t -> t.getAmount())
            .sum();

        System.out.println("Month: " + month);
        System.out.println("Total Deposits: Rs. " + deposits);
        System.out.println("Total Withdrawals: Rs. " + withdrawals);
        System.out.println("Net Savings: Rs. " + (deposits - withdrawals));
    }

    // =========================================
    // OVERALL REPORT
    // =========================================

    static void overallReport() {

        System.out.println("\n--- OVERALL SAVINGS REPORT ---");

        double totalDeposits = transactions.stream()
            .filter(t -> t instanceof Deposit)
            .mapToDouble(t -> t.getAmount())
            .sum();

        double totalWithdrawals = transactions.stream()
            .filter(t -> t instanceof Withdrawal)
            .mapToDouble(t -> t.getAmount())
            .sum();

        System.out.println("Total Goals: " + goals.size());
        System.out.println("Total Deposits: Rs. " + totalDeposits);
        System.out.println("Total Withdrawals: Rs. " + totalWithdrawals);
        System.out.println("Overall Savings: Rs. " +
                           (totalDeposits - totalWithdrawals));

        // Lambda expression

        System.out.println("\n--- GOAL-WISE BALANCE ---");

        goals.forEach(g ->
            System.out.println(
                g.getGoalName() + " : Rs. " + getBalance(g.getGoalId())
            )
        );
    }

    // =========================================
    // TRANSACTION HISTORY
    // =========================================

    static void transactionHistory() {

        System.out.println("\n--- TRANSACTION HISTORY ---");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found!");
            return;
        }

        transactions.forEach(t -> System.out.println(t.getDetails()));
    }

    // =========================================
    // SORT GOALS
    // =========================================

    static void sortGoals() {

        Collections.sort(goals);

        System.out.println("\n--- GOALS SORTED BY TARGET ---");

        goals.forEach(g -> System.out.println(g.getDetails()));
    }

    // =========================================
    // GENERIC METHOD
    // =========================================

    static <T> void displayItems(ArrayList<T> items) {

        for (T item : items) {
            System.out.println(item);
        }
    }

    // =========================================
    // INPUT METHODS
    // =========================================

    static int readInt(String message) {

        while (true) {

            System.out.print(message);

            try {
                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Enter a valid integer!");
            }
        }
    }

    static double readDouble(String message) {

        while (true) {

            System.out.print(message);

            try {

                double value = Double.parseDouble(sc.nextLine().trim());

                if (value > 0 && value <= 1000000000000.0) {
                    return value;
                }

                System.out.println("Enter a valid positive amount!");

            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number!");
            }
        }
    }

    // =========================================
    // SAVE DATA USING FILE WRITER
    // =========================================

    static void saveData() {

        try (FileWriter fw = new FileWriter(GOAL_FILE)) {

            for (SavingsGoal g : goals) {
                fw.write(g.toFileString() + "\n");
            }

        } catch (IOException e) {
            System.out.println("Goal file error: " + e.getMessage());
        }

        try (FileWriter fw = new FileWriter(TRANSACTION_FILE)) {

            for (Transaction t : transactions) {
                fw.write(t.toFileString() + "\n");
            }

        } catch (IOException e) {
            System.out.println(
                "Transaction file error: " + e.getMessage()
            );
        }
    }

    // =========================================
    // LOAD DATA USING FILE READER
    // =========================================

    static void loadData() {

        try (BufferedReader br =
                 new BufferedReader(new FileReader(GOAL_FILE))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length != 5) {
                    continue;
                }

                try {

                    SavingsGoal g = new SavingsGoal(
                        Integer.parseInt(data[0]),
                        data[1],
                        Double.parseDouble(data[2]),
                        data[3],
                        Double.parseDouble(data[4])
                    );

                    if (g.getGoalId() > 0 &&
                        !g.getGoalName().isEmpty() &&
                        g.getTargetAmount() > 0 &&
                        g.getMonthlyContribution() > 0 &&
                        g.getDeadline().matches("\\d{4}-\\d{2}-\\d{2}") &&
                        !goalMap.containsKey(g.getGoalId())) {

                        goals.add(g);
                        goalMap.put(g.getGoalId(), g);

                        nextGoalId = Math.max(
                            nextGoalId, g.getGoalId() + 1
                        );
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Invalid goal record skipped.");
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("No previous goal records found.");

        } catch (IOException e) {
            System.out.println("Error loading goals.");
        }

        try (BufferedReader br =
                 new BufferedReader(new FileReader(TRANSACTION_FILE))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length != 5) {
                    continue;
                }

                try {

                    int tid = Integer.parseInt(data[0]);
                    int gid = Integer.parseInt(data[1]);
                    double amount = Double.parseDouble(data[3]);

                    if (tid <= 0 || !goalMap.containsKey(gid) ||
                        amount <= 0 ||
                        amount > 1000000000000.0 ||
                        !data[4].matches("\\d{4}-\\d{2}-\\d{2}")) {
                        continue;
                    }

                    Transaction t;

                    if (data[2].equals("DEPOSIT")) {
                        t = new Deposit(tid, gid, amount, data[4]);

                    } else if (data[2].equals("WITHDRAWAL")) {
                        t = new Withdrawal(tid, gid, amount, data[4]);

                    } else {
                        continue;
                    }

                    transactions.add(t);

                    nextTransactionId = Math.max(
                        nextTransactionId, tid + 1
                    );

                } catch (NumberFormatException e) {
                    System.out.println("Invalid transaction record skipped.");
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("No previous transactions found.");

        } catch (IOException e) {
            System.out.println("Error loading transactions.");
        }

        // Validate loaded withdrawal history

        HashMap<Integer, Double> balances = new HashMap<>();

        Iterator<Transaction> it = transactions.iterator();

        while (it.hasNext()) {

            Transaction t = it.next();

            double oldBalance = balances.getOrDefault(t.getGoalId(), 0.0);

            if (t.getSignedAmount() < 0 &&
                -t.getSignedAmount() > oldBalance) {

                it.remove();

            } else {

                balances.put(
                    t.getGoalId(),
                    oldBalance + t.getSignedAmount()
                );
            }
        }

        System.out.println("Previous records loaded!");
    }

    

        

}
