package com.example.model;

/**
 * Model = 1 dòng trong bảng transactions (lịch sử giao dịch).
 *
 * type nhận 1 trong 4 giá trị (kiểu chữ):
 *   "DEPOSIT"      : nạp tiền
 *   "WITHDRAW"     : rút tiền
 *   "TRANSFER_OUT" : chuyển tiền đi
 *   "TRANSFER_IN"  : nhận tiền về
 */
public class Transaction {

    // 1. Thuộc tính = các cột trong bảng
    private int id;
    private int accountId;       // giao dịch này của tài khoản nào
    private String type;
    private long amount;
    private String createdAt;    // thời gian, MySQL tự điền, đọc ra dạng chữ: 2026-12-16 13:13:00

    public Transaction() {
    }


    public Transaction(int id, int accountId, String type, long amount, String createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // 4. toString
    @Override
    public String toString() {
        return "Transaction{id=" + id + ", accountId=" + accountId + ", type=" + type + ", amount=" + amount + ", createdAt=" + createdAt + "}";
    }
}