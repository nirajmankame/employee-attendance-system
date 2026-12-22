package com.attendance.dao;

import com.attendance.model.User;
import com.attendance.util.DBConnection;
import com.attendance.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;

public class UserDAO {
    public Optional<User> authenticate(String username, String rawPassword) throws SQLException {
        String sql = "SELECT user_id, employee_id, username, password_hash, password_salt, role, is_active "
            + "FROM users WHERE username = ? AND is_active = TRUE";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String salt = rs.getString("password_salt");
                    String hash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(rawPassword, salt, hash)) {
                        int empIdVal = rs.getInt("employee_id");
                        Integer empId = rs.wasNull() ? null : empIdVal;
                        User user = new User(
                            rs.getInt("user_id"),
                            empId,
                            rs.getString("username"),
                            hash,
                            salt,
                            User.Role.valueOf(rs.getString("role")),
                            rs.getBoolean("is_active")
                        );
                        return Optional.of(user);
                    }
                }
            }
        }
        return Optional.empty();
    }

    public boolean createUser(Integer employeeId, String username, String rawPassword, User.Role role)
            throws SQLException {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(rawPassword, salt);
        String sql = "INSERT INTO users (employee_id, username, password_hash, password_salt, role) "
            + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (employeeId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, employeeId);
            }
            ps.setString(2, username);
            ps.setString(3, hash);
            ps.setString(4, salt);
            ps.setString(5, role.name());
            return ps.executeUpdate() > 0;
        }
    }
}
