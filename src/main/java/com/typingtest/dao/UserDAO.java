package com.typingtest.dao;

import com.typingtest.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // REGISTER USER
    public boolean register(User user) {

        String sql = "INSERT INTO users (ID, USERNAME, EMAIL, PASSWORD_HASH) " +
                "VALUES (users_seq.NEXTVAL, ?, ?, ?)";

        String hashedPassword = BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt());

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashedPassword);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {

            // ORA-00001 duplicate username/email
            if (e.getErrorCode() == 1) {
                return false;
            }

            e.printStackTrace();
            return false;
        }
    }


    // LOGIN USER
    public User login(String email, String plainPassword) {

        String sql = "SELECT ID, USERNAME, EMAIL, PASSWORD_HASH FROM users WHERE EMAIL = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedHash = rs.getString("PASSWORD_HASH");

                if (BCrypt.checkpw(plainPassword, storedHash)) {

                    User user = new User();

                    user.setId(rs.getInt("ID"));
                    user.setUsername(rs.getString("USERNAME"));
                    user.setEmail(rs.getString("EMAIL"));

                    return user;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

}
