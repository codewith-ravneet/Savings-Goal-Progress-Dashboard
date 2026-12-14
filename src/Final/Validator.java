package Final;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Validator {

    // Checks format AND that the date really exists (rejects 2026-02-30)
    public static boolean isValidDate(String s) {

        if (s == null || !s.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return false;
        }

        try {
            LocalDate.parse(s);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean isValidAmount(double amount) {
        return amount > 0 && amount <= 1000000000000.0;
    }

    // '|' and ',' are rejected so CSV / text files stay parseable
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty()
               && !name.contains("|") && !name.contains(",");
    }
}
