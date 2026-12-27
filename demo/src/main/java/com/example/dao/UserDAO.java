package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO = nơi chứa toàn bộ câu SQL của bảng users.
 *
 * Mỗi hàm đi theo 4 bước:
 *   1. Lấy Connection   2. Tạo PreparedStatement (câu SQL có dấu ?)
 *   3. Gán giá trị cho các dấu ?   4. Chạy: executeQuery() để SELECT, executeUpdate() để INSERT/UPDATE/DELETE
 *
 * try ( ... ) { } : Java tự đóng kết nối khi chạy xong, mình không cần gọi close().
 * catch (SQLException e) : nếu database có lỗi thì in ra và trả về giá trị "thất bại".
 */
public class UserDAO {

    // INSERT: thêm user mới. Thành công trả về true
    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole());
            return ps.executeUpdate() > 0;      // executeUpdate trả về số dòng bị thay đổi

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
            return false;
        }
    }

    // SELECT theo username. Tìm thấy trả về User, không thấy trả về null
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {                    // rs.next() = có dòng kết quả không?
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("full_name"),
                        rs.getString("role")
                );
            }
            return null;

        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
            return null;
        }
    }
}
