package com.example.ui;

import com.example.model.Account;
import com.example.model.Transaction;
import com.example.model.User;
import com.example.service.AccountService;
import com.example.service.AuthService;

import java.util.List;
import java.util.Scanner;

/**
 * Menu console: chỉ lo HIỂN THỊ và NHẬN DỮ LIỆU người dùng gõ.
 * Không viết SQL hay logic ở đây, mọi việc giao cho Service.
 * Luôn đọc bằng scanner.nextLine() (không dùng nextInt) để khỏi bị lỗi "trôi lệnh".
 */
public class Menu {
    private Scanner scanner = new Scanner(System.in);
    private AuthService authService = new AuthService();
    private AccountService accountService = new AccountService();
    private User currentUser = null;   // người đang đăng nhập (null = chưa đăng nhập)
    // ================= MENU CHÍNH (chưa đăng nhập) =================
    public void start() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("===== NGÂN HÀNG =====");
            System.out.println("1. Đăng ký");
            System.out.println("2. Đăng nhập");
            System.out.println("0. Thoát");
            String choice = readText("Chọn: ");

            switch (choice) {
                case "1":
                    register();
                    break;
                case "2":
                    login();
                    break;
                case "0":
                    running = false;
                    System.out.println("Tạm biệt!");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ");
            }
        }
    }

    private void register() {
        System.out.println("--- Đăng ký ---");
        String username = readText("Username: ");
        String password = readText("Mật khẩu (từ 6 ký tự): ");
        String fullName = readText("Họ tên: ");

        System.out.println(authService.register(username, password, fullName));
    }

    private void login() {
        System.out.println("--- Đăng nhập ---");
        String username = readText("Username: ");
        String password = readText("Mật khẩu: ");

        User user = authService.login(username, password);
        if (user == null) {
            System.out.println("Sai username hoặc mật khẩu");
        } else {
            currentUser = user;
            userMenu();            // vào menu của người dùng, đăng xuất thì quay lại đây
        }
    }

    // ================= MENU SAU KHI ĐĂNG NHẬP =================

    private void userMenu() {
        while (currentUser != null) {
            System.out.println();
            System.out.println("===== Xin chào, " + currentUser.getFullName() + " =====");
            System.out.println("1. Mở tài khoản mới");
            System.out.println("2. Xem tài khoản và số dư");
            System.out.println("3. Nạp tiền");
            System.out.println("4. Rút tiền");
            System.out.println("5. Chuyển tiền");
            System.out.println("6. Lịch sử giao dịch");
            System.out.println("0. Đăng xuất");
            String choice = readText("Chọn: ");

            switch (choice) {
                case "1":
                    openAccount();
                    break;
                case "2":
                    showAccounts();
                    break;
                case "3":
                    deposit();
                    break;
                case "4":
                    withdraw();
                    break;
                case "5":
                    transfer();
                    break;
                case "6":
                    history();
                    break;
                case "0":
                    currentUser = null;        // đăng xuất -> vòng while dừng
                    System.out.println("Đã đăng xuất");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ");
            }
        }
    }

    //CÁC CHỨC NĂN=G 

    private void openAccount() {
        String accNo = readText("Nhập số tài khoản muốn tạo (ví dụ 1003): ");
        System.out.println(accountService.openAccount(currentUser.getId(), accNo));
    }

    // In danh sách tài khoản của mình, đồng thời trả về danh sách đó
    private List<Account> showAccounts() {
        List<Account> list = accountService.getAccounts(currentUser.getId());

        if (list.isEmpty()) {
            System.out.println("Bạn chưa có tài khoản nào (chọn 1 để mở tài khoản)");
        } else {
            System.out.println("Tài khoản của bạn:");
            for (Account a : list) {
                System.out.println("  " + a.getAccountNumber() + " | Số dư: " + a.getBalance());
            }
        }
        return list;
    }

    private void deposit() {
        String accNo = chooseOwnAccount("Nạp vào tài khoản số: ");
        if (accNo == null) {
            return;
        }
        long amount = readAmount();
        if (amount == 0) {
            return;
        }
        System.out.println(accountService.deposit(accNo, amount));
    }

    private void withdraw() {
        String accNo = chooseOwnAccount("Rút từ tài khoản số: ");
        if (accNo == null) {
            return;
        }
        long amount = readAmount();
        if (amount == 0) {
            return;
        }
        System.out.println(accountService.withdraw(accNo, amount));
    }

    private void transfer() {
        String fromNo = chooseOwnAccount("Chuyển từ tài khoản số: ");
        if (fromNo == null) {
            return;
        }
        String toNo = readText("Chuyển đến tài khoản số: ");   // tài khoản nhận: của ai cũng được
        long amount = readAmount();
        if (amount == 0) {
            return;
        }
        System.out.println(accountService.transfer(fromNo, toNo, amount));
    }

    private void history() {
        String accNo = chooseOwnAccount("Xem lịch sử tài khoản số: ");
        if (accNo == null) {
            return;
        }

        List<Transaction> list = accountService.getHistory(accNo);
        if (list.isEmpty()) {
            System.out.println("Chưa có giao dịch nào");
            return;
        }
        for (Transaction t : list) {
            System.out.println(t.getCreatedAt() + " | " + t.getType() + " | " + t.getAmount());
        }
    }

    // HÀM PHỤ 

    // In danh sách tài khoản của mình, cho người dùng gõ 1 số, và kiểm tra đó đúng là tài khoản của mình.
    // Trả về số tài khoản, hoặc null nếu không hợp lệ.
    private String chooseOwnAccount(String label) {
        List<Account> list = showAccounts();
        if (list.isEmpty()) {
            return null;
        }

        String accNo = readText(label);
        for (Account a : list) {
            if (a.getAccountNumber().equals(accNo)) {
                return accNo;
            }
        }
        System.out.println("Đây không phải tài khoản của bạn");
        return null;
    }

    // In câu hỏi, đọc 1 dòng người dùng gõ, cắt khoảng trắng 2 đầu
    private String readText(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    // Đọc số tiền. Gõ sai (chữ, số âm, để trống...) thì báo lỗi và trả về 0
    private long readAmount() {
        String text = readText("Nhập số tiền: ");

        try {
            long amount = Long.parseLong(text);     // đổi chữ thành số
            if (amount <= 0) {
                System.out.println("Số tiền phải lớn hơn 0");
                return 0;
            }
            return amount;
        } catch (NumberFormatException e) {
            System.out.println("Số tiền không hợp lệ (chỉ gõ số nguyên, ví dụ 500000)");
            return 0;
        }
    }
}
