package com.example.service;

import com.example.dao.UserDAO;
import com.example.model.User;

/**
 * Đăng ký + đăng nhập.
 * Service = nơi kiểm tra logic (đúng/sai) rồi mới gọi DAO.
 * Các hàm trả về 1 câu thông báo (String), Menu chỉ việc in ra.
 */
public class AuthService {

    private UserDAO userDAO = new UserDAO();

    // Đăng ký. Trả về câu thông báo thành công hoặc lý do thất bại
    public String register(String username, String password, String fullName) {
        // 1. Kiểm tra dữ liệu người dùng gõ
        if (username.isEmpty() || fullName.isEmpty()) {
            return "Không được để trống";
        }
        if (password.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự";
        }

        // 2. Kiểm tra username đã có người dùng chưa
        if (userDAO.findByUsername(username) != null) {
            return "Username đã tồn tại";
        }

        // 3. Lưu vào database (id = 0 vì MySQL tự tăng)
        User user = new User(0, username, password, fullName, "USER");
        if (userDAO.insert(user)) {
            return "Đăng ký thành công";
        }
        return "Đăng ký thất bại";
    }

    // Đăng nhập. Đúng thì trả về User, sai thì trả về null
    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
}
