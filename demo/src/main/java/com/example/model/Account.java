package com.example.model;

/**
 * Model = 1 dòng trong bảng accounts.
 * Tiền VND không có số lẻ nên dùng long (số nguyên lớn): cộng trừ so sánh bình thường, không sai số.
 */
public class Account {


    private int id;
    private int userId;
    private String accountNumber;
    private long balance;
    public Account() {
    }

    // 2. Constructor đầy đủ
    public Account(int id, int userId, String accountNumber, long balance) {
        this.id = id;
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public long getBalance() {
        return balance;
    }

    public void setBalance(long balance) {
        this.balance = balance;
    }
    @Override
    public String toString() {
        return "Account{id=" + id + ", userId=" + userId + ", accountNumber=" + accountNumber+ ", balance=" + balance + "}";
    }
}