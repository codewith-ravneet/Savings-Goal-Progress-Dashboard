package Final;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StreamTokenizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * File handling + collections integration.
 * Every method uses try-with-resources so files are closed even on errors.
 */
public class FileHandler {

    // ---------- Character streams: export collection -> CSV ----------

    public static void exportGoalsCsv(List<SavingsGoal> goals, String path)
            throws IOException {

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {

            bw.write("goalId,goalName,targetAmount,deadline,monthlyContribution");
            bw.newLine();

            for (SavingsGoal g : goals) {
                bw.write(g.getGoalId() + "," + g.getGoalName() + ","
                    + g.getTargetAmount() + "," + g.getDeadline() + ","
                    + g.getMonthlyContribution());
                bw.newLine();
            }
        }
    }

    public static void exportTransactionsCsv(List<Transaction> list, String path)
            throws IOException {

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {

            bw.write("transactionId,goalId,type,amount,date");
            bw.newLine();

            for (Transaction t : list) {
                bw.write(t.getTransactionId() + "," + t.getGoalId() + ","
                    + t.getType() + "," + t.getAmount() + "," + t.getDate());
                bw.newLine();
            }
        }
    }

    // ---------- Character streams: CSV -> validated collection ----------

    public static List<SavingsGoal> importGoalsCsv(String path)
            throws IOException {

        List<SavingsGoal> goals = new ArrayList<>();
        int skipped = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {

            String line = br.readLine();            // header row

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] d = line.split(",", -1);

                if (d.length != 5) {
                    skipped++;
                    continue;
                }

                try {
                    String name = d[1].trim();
                    double target = Double.parseDouble(d[2].trim());
                    String deadline = d[3].trim();
                    double monthly = Double.parseDouble(d[4].trim());

                    if (!Validator.isValidName(name)
                        || !Validator.isValidAmount(target)
                        || !Validator.isValidAmount(monthly)
                        || !Validator.isValidDate(deadline)) {
                        skipped++;
                        continue;
                    }

                    // id 0 = "not yet assigned"; the database generates it
                    goals.add(new SavingsGoal(0, name, target, deadline, monthly));

                } catch (NumberFormatException e) {
                    skipped++;
                }
            }
        }

        System.out.println(skipped + " invalid row(s) skipped.");
        return goals;
    }

    // ---------- Byte streams: copy / backup any file ----------

    public static void copyFile(String src, String dest) throws IOException {

        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dest)) {

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    // ---------- StreamTokenizer: bulk deposits ----------
    // File format: pairs of numbers separated by spaces / new lines
    //     1 500
    //     2 1200.50
    // (goalId amount)  — deposits are dated today.

    public static List<Transaction> readBulkDeposits(String path)
            throws IOException {

        List<Transaction> deposits = new ArrayList<>();
        String today = LocalDate.now().toString();

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {

            StreamTokenizer st = new StreamTokenizer(br);

            while (st.nextToken() != StreamTokenizer.TT_EOF) {

                if (st.ttype != StreamTokenizer.TT_NUMBER) {
                    throw new IOException("Expected a goal ID at line " + st.lineno());
                }

                int goalId = (int) st.nval;

                if (st.nextToken() != StreamTokenizer.TT_NUMBER) {
                    throw new IOException("Expected an amount at line " + st.lineno());
                }

                deposits.add(new Deposit(0, goalId, st.nval, today));
            }
        }

        return deposits;
    }
}