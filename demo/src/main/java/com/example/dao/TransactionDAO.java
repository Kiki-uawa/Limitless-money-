package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Toàn bộ câu SQL của bảng transactions (lịch sử giao dịch).
 */
public class TransactionDAO {

    // INSERT 1 giao dịch. Không insert created_at vì MySQL tự điền giờ hiện tại
    public boolean insert(Transaction t) {
        String sql = "INSERT INTO transactions (account_id, type, amount) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, t.getAccountId());
            ps.setString(2, t.getType());
            ps.setLong(3, t.getAmount());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
            return false;
        }
    }

    // SELECT lịch sử của 1 tài khoản, mới nhất lên đầu (ORDER BY id DESC)
    public List<Transaction> findByAccountId(int accountId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getInt("id"),
                        rs.getInt("account_id"),
                        rs.getString("type"),
                        rs.getLong("amount"),
                        rs.getString("created_at")      // đọc thời gian ra dạng chữ cho đơn giản
                );
                list.add(t);
            }

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
        return list;
    }
}
