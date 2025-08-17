package com.atm.atmsimulation;

/**
 * Description of the class or purpose.
 *
 * @author Dipesh
 * @date 8/17/2025
 */

        import java.io.*;
        import java.nio.file.*;
        import java.time.LocalDateTime;
        import java.time.format.DateTimeFormatter;
        import java.util.*;

public class ATMService {

    private static final Path DATA_DIR = Paths.get("data");
    private static final Path ACCOUNTS_FILE = DATA_DIR.resolve("accounts.txt");
    private static final Path TXN_FILE = DATA_DIR.resolve("transactions.txt");

    private final Map<String, Account> accounts = new HashMap<>();

    public ATMService() {
        ensureDataFiles();
        loadAccounts();
    }


    public Account authenticate(String accountNumber, String pin) {
        Account acc = accounts.get(accountNumber);
        if (acc != null && acc.getPin().equals(pin)) {
            return acc;
        }
        return null;
    }

    public double getBalance(Account acc) {
        return acc.getBalance();
    }

    public boolean deposit(Account acc, double amount) {
        if (amount <= 0) return false;
        acc.setBalance(acc.getBalance() + amount);
        saveAccounts();
        recordTransaction(acc.getAccountNumber(), "DEPOSIT", amount, acc.getBalance());
        return true;
    }

    public boolean withdraw(Account acc, double amount) {
        if (amount <= 0) return false;
        if (amount > acc.getBalance()) return false;
        acc.setBalance(acc.getBalance() - amount);
        saveAccounts();
        recordTransaction(acc.getAccountNumber(), "WITHDRAW", amount, acc.getBalance());
        return true;
    }

    public List<String> miniStatement(String accountNumber, int lastN) {
        List<String> lines = new ArrayList<>();
        if (!Files.exists(TXN_FILE)) return lines;

        try (BufferedReader br = Files.newBufferedReader(TXN_FILE)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length >= 5 && p[0].trim().equals(accountNumber)) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading transactions.");
        }

        // Return last N entries
        int from = Math.max(0, lines.size() - lastN);
        return lines.subList(from, lines.size());
    }


    private void ensureDataFiles() {
        try {
            if (!Files.exists(DATA_DIR)) Files.createDirectories(DATA_DIR);

            if (!Files.exists(ACCOUNTS_FILE)) {
                List<String> seed = Arrays.asList(
                        // accountNumber,name,pin,balance
                        "1001,Dipesh,1234,1500.0",
                        "1002,Ragini,4321,2500.0",
                        "1003,Guest,1111,1000.0"
                );
                Files.write(ACCOUNTS_FILE, seed, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }

            if (!Files.exists(TXN_FILE)) {
                Files.createFile(TXN_FILE);
            }
        } catch (IOException e) {
            System.out.println("Failed to prepare data files: " + e.getMessage());
        }
    }

    private void loadAccounts() {
        accounts.clear();
        if (!Files.exists(ACCOUNTS_FILE)) return;

        try (BufferedReader br = Files.newBufferedReader(ACCOUNTS_FILE)) {
            String line;
            while ((line = br.readLine()) != null) {
                Account acc = Account.fromCSV(line);
                if (acc != null) {
                    accounts.put(acc.getAccountNumber(), acc);
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to load accounts: " + e.getMessage());
        }
    }

    private void saveAccounts() {
        List<String> all = new ArrayList<>();
        for (Account acc : accounts.values()) {
            all.add(acc.toCSV());
        }
        try {
            Files.write(ACCOUNTS_FILE, all, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            System.out.println("Failed to save accounts: " + e.getMessage());
        }
    }

    private void recordTransaction(String accountNumber, String type, double amount, double balanceAfter) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String row = accountNumber + "," + type + "," + amount + "," + balanceAfter + "," + ts;
        try (BufferedWriter bw = Files.newBufferedWriter(TXN_FILE, StandardOpenOption.APPEND)) {
            bw.write(row);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Failed to record transaction: " + e.getMessage());
        }
    }
}

