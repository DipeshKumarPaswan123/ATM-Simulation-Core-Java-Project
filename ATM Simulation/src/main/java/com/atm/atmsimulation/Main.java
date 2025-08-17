package com.atm.atmsimulation;

/**
 * Description of the class or purpose.
 *
 * @author Dipesh
 * @date 8/17/2025
 */

        import java.util.List;
        import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        ATMService service = new ATMService();

        System.out.println("===== Welcome to Simple ATM =====");

        int attempts = 0;
        Account loggedIn = null;

        // --- Login loop (max 3 attempts) ---
        while (attempts < 3 && loggedIn == null) {
            System.out.print("Enter Account Number: ");
            String accNo = sc.nextLine().trim();

            System.out.print("Enter PIN: ");
            String pin = sc.nextLine().trim();

            loggedIn = service.authenticate(accNo, pin);
            if (loggedIn == null) {
                attempts++;
                System.out.println("Invalid account or PIN. Attempts: " + attempts + "/3");
            }
        }

        if (loggedIn == null) {
            System.out.println("Too many failed attempts. Exiting.");
            return;
        }

        System.out.println("\nLogin successful! Hello, " + loggedIn.getName() + " (A/C " + loggedIn.getAccountNumber() + ")");
        // --- Menu loop ---
        while (true) {
            System.out.println("\n----- ATM Menu -----");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Mini Statement (Last 5)");
            System.out.println("5. Logout / Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.printf("Your balance is: ₹%.2f%n", service.getBalance(loggedIn));
                    break;

                case "2":
                    System.out.print("Enter amount to deposit: ");
                    double dep = readAmount();
                    if (dep <= 0) {
                        System.out.println("Amount must be positive.");
                        break;
                    }
                    if (service.deposit(loggedIn, dep)) {
                        System.out.printf("Deposited ₹%.2f successfully. New balance: ₹%.2f%n", dep, loggedIn.getBalance());
                    } else {
                        System.out.println("Deposit failed.");
                    }
                    break;

                case "3":
                    System.out.print("Enter amount to withdraw: ");
                    double w = readAmount();
                    if (w <= 0) {
                        System.out.println("Amount must be positive.");
                        break;
                    }
                    if (w > service.getBalance(loggedIn)) {
                        System.out.println("Insufficient balance.");
                        break;
                    }
                    if (service.withdraw(loggedIn, w)) {
                        System.out.printf("Withdrawn ₹%.2f successfully. New balance: ₹%.2f%n", w, loggedIn.getBalance());
                    } else {
                        System.out.println("Withdrawal failed.");
                    }
                    break;

                case "4":
                    List<String> recent = service.miniStatement(loggedIn.getAccountNumber(), 5);
                    if (recent.isEmpty()) {
                        System.out.println("No transactions found.");
                    } else {
                        System.out.println("Last 5 transactions (accNo,type,amount,balanceAfter,timestamp):");
                        for (String line : recent) System.out.println(line);
                    }
                    break;

                case "5":
                    System.out.println("Thank you for using Simple ATM. Goodbye!");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static double readAmount() {
        try {
            String in = sc.nextLine().trim();
            return Double.parseDouble(in);
        } catch (Exception e) {
            return -1;
        }
    }
}
