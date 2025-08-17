package com.atm.atmsimulation;

/**
 * Description of the class or purpose.
 *
 * @author Dipesh
 * @date 8/17/2025
 */


public class Account {
    private String accountNumber;
    private String name;
    private String pin;
    private double balance;

    public Account(String accountNumber, String name, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public String getPin() { return pin; }
    public double getBalance() { return balance; }

    public void setBalance(double balance) { this.balance = balance; }

    public String toCSV() {
        // accountNumber,name,pin,balance
        return accountNumber + "," + name + "," + pin + "," + balance;
    }

    public static Account fromCSV(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 4) return null;
        String acc = p[0].trim();
        String nm = p[1].trim();
        String pn = p[2].trim();
        double bal = 0.0;
        try { bal = Double.parseDouble(p[3].trim()); } catch (Exception ignored) {}
        return new Account(acc, nm, pn, bal);
    }
}

