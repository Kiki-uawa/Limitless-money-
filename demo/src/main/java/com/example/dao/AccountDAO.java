package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.Account;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Toàn bộ câu SQL của bảng accounts (cách viết giống UserDAO).
 */
public class AccountDAO {

    // INSERT tài khoản mới
    public boolean insert(Account acc) {
        String sql = "INSERT INTO accounts (user_id, account_number, balance) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, acc.getUserId());
            ps.setString(2, acc.getAccountNumber());
            ps.setLong(3, acc.getBalance());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
            return false;
        }
    }

    // SELECT theo số tài khoản. Không thấy thì trả về null
    public Account findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }
            return null;

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
            return null;
        }
    }

    // SELECT tất cả tài khoản của 1 user (có thể nhiều dòng nên trả về danh sách)
    public List<Account> findByUserId(int userId) {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {                 // lặp qua từng dòng kết quả
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
        return list;                            // lỗi thì trả về danh sách rỗng
    }

    // UPDATE: cộng tiền vào tài khoản (nạp tiền)
    public boolean deposit(String accountNumber, long amount) {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, amount);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
            return false;
        }
    }

    // UPDATE: trừ tiền khỏi tài khoản (rút tiền).
    // Việc kiểm tra "đủ số dư chưa" làm ở Service, DAO chỉ chạy câu SQL.
    public boolean withdraw(String accountNumber, long amount) {
        String sql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, amount);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
            return false;
        }
    }

    // Hàm phụ: đổi 1 dòng kết quả thành object Account (dùng ở 2 chỗ nên viết riêng cho gọn).
    // "throws SQLException" = hàm này có thể gặp lỗi DB, nơi gọi (đã có try/catch) sẽ lo.
    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("account_number"),
                rs.getLong("balance")
        );
    }
}
