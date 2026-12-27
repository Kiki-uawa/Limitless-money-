package com.example.service;

import com.example.dao.AccountDAO;
import com.example.dao.TransactionDAO;
import com.example.model.Account;
import com.example.model.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Nghiệp vụ ngân hàng: mở tài khoản, nạp, rút, chuyển, xem lịch sử.
 *
 * Hàm nào cũng đi theo các bước:
 *   1. Kiểm tra số tiền (phải > 0)
 *   2. Tìm tài khoản (có tồn tại không?)
 *   3. Kiểm tra điều kiện (đủ số dư không?)
 *   4. Gọi DAO cập nhật số dư
 *   5. Ghi lịch sử giao dịch
 *
 * Các hàm trả về 1 câu thông báo (String), Menu chỉ việc in ra.
 */
public class AccountService {

    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();

    //  Mở tài khoản mới (số dư ban đầu = 0) 
    public String openAccount(int userId, String accNo) {
        if (accNo.isEmpty()) {
            return "Số tài khoản không được để trống";
        }
        if (accountDAO.findByAccountNumber(accNo) != null) {
            return "Số tài khoản đã tồn tại";
        }

        Account acc = new Account(0, userId, accNo, 0);
        if (accountDAO.insert(acc)) {
            return "Mở tài khoản thành công";
        }
        return "Mở tài khoản thất bại";
    }

    // Danh sách tài khoản của 1 người dùng 
    public List<Account> getAccounts(int userId) {
        return accountDAO.findByUserId(userId);
    }

    // Nạp tiền 
    public String deposit(String accNo, long amount) {
        if (amount <= 0) {
            return "Số tiền phải lớn hơn 0";
        }
        Account acc = accountDAO.findByAccountNumber(accNo);
        if (acc == null) {
            return "Không tìm thấy tài khoản";
        }

        if (!accountDAO.deposit(accNo, amount)) {
            return "Nạp tiền thất bại";
        }
        transactionDAO.insert(new Transaction(0, acc.getId(), "DEPOSIT", amount, null));
        return "Nạp tiền thành công";
    }

    //Rút tiền 
    public String withdraw(String accNo, long amount) {
        if (amount <= 0) {
            return "Số tiền phải lớn hơn 0";
        }
        Account acc = accountDAO.findByAccountNumber(accNo);
        if (acc == null) {
            return "Không tìm thấy tài khoản";
        }
        if (acc.getBalance() < amount) {
            return "Số dư không đủ";
        }

        if (!accountDAO.withdraw(accNo, amount)) {
            return "Rút tiền thất bại";
        }
        transactionDAO.insert(new Transaction(0, acc.getId(), "WITHDRAW", amount, null));
        return "Rút tiền thành công";
    }

    //Chuyển tiền 
    // Chuyển = trừ tiền người gửi + cộng tiền người nhận + ghi lịch sử cho cả 2 bên
    public String transfer(String fromNo, String toNo, long amount) {
        if (amount <= 0) {
            return "Số tiền phải lớn hơn 0";
        }
        if (fromNo.equals(toNo)) {
            return "Không thể chuyển tiền cho chính tài khoản đó";
        }
        Account from = accountDAO.findByAccountNumber(fromNo);
        if (from == null) {
            return "Không tìm thấy tài khoản gửi";
        }
        Account to = accountDAO.findByAccountNumber(toNo);
        if (to == null) {
            return "Không tìm thấy tài khoản nhận";
        }
        if (from.getBalance() < amount) {
            return "Số dư không đủ";
        }

        // Bước 1: trừ tiền người gửi
        if (!accountDAO.withdraw(fromNo, amount)) {
            return "Chuyển tiền thất bại";
        }
        // Bước 2: cộng tiền người nhận
        if (!accountDAO.deposit(toNo, amount)) {
            accountDAO.deposit(fromNo, amount);      // cộng thất bại -> hoàn tiền lại cho người gửi
            return "Chuyển tiền thất bại (đã hoàn tiền)";
        }
        // Bước 3: ghi lịch sử cho 2 bên
        transactionDAO.insert(new Transaction(0, from.getId(), "TRANSFER_OUT", amount, null));
        transactionDAO.insert(new Transaction(0, to.getId(), "TRANSFER_IN", amount, null));
        return "Chuyển tiền thành công";
    }

    //Lịch sử giao dịch của 1 tài khoản 
    public List<Transaction> getHistory(String accNo) {
        Account acc = accountDAO.findByAccountNumber(accNo);
        if (acc == null) {
            return new ArrayList<>();      // không có tài khoản -> trả về danh sách rỗng
        }
        return transactionDAO.findByAccountId(acc.getId());
    }
}
