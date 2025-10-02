package org.example;

import org.example.models.DailyAccrual;
import org.example.models.InterestData;
import org.example.models.Loan;
import org.example.repository.MemorySystem;
import org.example.services.LoanCalculatorService;
import org.example.services.LoanService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static final LoanService loanService = new LoanService(
            new MemorySystem(),
            new LoanCalculatorService()
    );
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        System.out.println("=== Loan Interest Calculator ===");

        while (true) {
            showMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> createNewLoan();
                    case "2" -> viewHistoricLoans();
                    case "3" -> updateExistingLoan();
                    case "4" -> viewCalculationDetails();
                    case "5" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

            System.out.println();
        }
    }

    private static void showMenu() {
        System.out.println("\nChoose an option:");
        System.out.println("1. Create new loan calculation");
        System.out.println("2. View historic loans");
        System.out.println("3. Update existing loan");
        System.out.println("4. View calculation details");
        System.out.println("5. Exit");
        System.out.print("Your choice: ");
    }

    private static void createNewLoan() {
        System.out.println("\n--- Create New Loan ---");

        LocalDate startDate = readDate("Start date (yyyy-MM-dd): ");
        LocalDate endDate = readDate("End date (yyyy-MM-dd): ");
        BigDecimal amount = readBigDecimal("Loan amount: ");
        String currency = readString("Currency: ");
        BigDecimal baseRate = readBigDecimal("Base interest rate (%): ");
        BigDecimal margin = readBigDecimal("Margin (%): ");

        InterestData result = loanService.createLoanAndCalculate(startDate, endDate, amount, currency, baseRate, margin);

        System.out.println("\nLoan created successfully!");
        System.out.println("Loan ID: " + result.loanId());
        printCalculationSummary(result);
    }

    private static void viewHistoricLoans() {
        System.out.println("\n--- Historic Loans ---");
        List<Loan> loans = loanService.getAllLoans();

        if (loans.isEmpty()) {
            System.out.println("No loans found.");
            return;
        }

        for (Loan loan : loans) {
            System.out.println(loan);
        }
    }

    private static void updateExistingLoan() {
        System.out.println("\n--- Update Existing Loan ---");

        String loanIdStr = readString("Loan ID: ");
        UUID loanId;
        try {
            loanId = UUID.fromString(loanIdStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid UUID format.");
            return;
        }

        Optional<Loan> existingLoan = loanService.getLoan(loanId);
        if (existingLoan.isEmpty()) {
            System.out.println("Loan not found.");
            return;
        }

        Loan loan = existingLoan.get();
        System.out.println("Current loan: " + loan);
        System.out.println("Enter new values (press Enter to keep current value):");

        LocalDate newStart = readOptionalDate("New start date (yyyy-MM-dd): ", loan.startDate());
        LocalDate newEnd = readOptionalDate("New end date (yyyy-MM-dd): ", loan.endDate());
        BigDecimal newAmount = readOptionalBigDecimal("New loan amount: ", loan.amount());
        BigDecimal newBaseRate = readOptionalBigDecimal("New base rate (%): ", loan.baseInterestRatePercent());
        BigDecimal newMargin = readOptionalBigDecimal("New margin (%): ", loan.marginPercent());

        Optional<InterestData> result = loanService.updateLoanAndRecalculate(loanId, newStart, newEnd, newAmount, newBaseRate, newMargin);

        if (result.isPresent()) {
            System.out.println("\nLoan updated successfully!");
            printCalculationSummary(result.get());
        } else {
            System.out.println("Failed to update loan.");
        }
    }

    private static void viewCalculationDetails() {
        System.out.println("\n--- View Calculation Details ---");

        String loanIdStr = readString("Loan ID: ");
        UUID loanId;
        try {
            loanId = UUID.fromString(loanIdStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid UUID format.");
            return;
        }

        Optional<InterestData> result = loanService.getCalculationResult(loanId);
        if (result.isEmpty()) {
            System.out.println("Calculation not found.");
            return;
        }

        printDetailedCalculation(result.get());
    }

    private static void printCalculationSummary(InterestData data) {
        System.out.printf("Total Interest (Base): %s\n", data.totalInterestBase());
        System.out.printf("Total Interest (with Margin): %s\n", data.totalInterestAccrued());
        System.out.printf("Number of days: %d\n", data.dailyAccruals().size());
    }

    private static void printDetailedCalculation(InterestData data) {
        System.out.println("\n--- Daily Accrual Breakdown ---");
        System.out.printf("%-12s | %-12s | %-15s | %-15s\n", "Date", "Days Elapsed", "Base Interest", "Total Interest");
        System.out.println("-------------+-------------+-----------------+-----------------");

        for (DailyAccrual accrual : data.dailyAccruals()) {
            System.out.printf("%-12s | %-12d | %-15s | %-15s\n",
                    accrual.accrualDate(),
                    accrual.daysElapsed(),
                    accrual.dailyInterestBase(),
                    accrual.dailyInterestAccrued());
        }

        System.out.println("-------------+-------------+-----------------+-----------------");
        System.out.printf("%-12s | %-12s | %-15s | %-15s\n", "TOTAL", "", data.totalInterestBase(), data.totalInterestAccrued());
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            }
        }
    }

    private static LocalDate readOptionalDate(String prompt, LocalDate defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(input, dateFormatter);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Using current value.");
            return defaultValue;
        }
    }

    private static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please try again.");
            }
        }
    }

    private static BigDecimal readOptionalBigDecimal(String prompt, BigDecimal defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Using current value.");
            return defaultValue;
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}