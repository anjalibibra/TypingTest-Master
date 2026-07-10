package com.typingtest.dao;

import com.typingtest.model.TypingResult;
import java.sql.*;
import java.util.*;

public class ResultDAO {

    public boolean save(TypingResult r) {
        String sql =
                "INSERT INTO typing_results " +
                        "(user_id, wpm, accuracy, errors, " +
                        "time_taken, key_errors) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn =
                     DBConnection.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            ps.setInt(1,    r.getUserId());
            ps.setInt(2,    r.getWpm());
            ps.setDouble(3, r.getAccuracy());
            ps.setInt(4,    r.getErrors());
            ps.setDouble(5, r.getTimeTaken());
            ps.setString(6, r.getKeyErrors());
            ps.executeUpdate();

            System.out.println(
                    "[DB] Saved! WPM=" + r.getWpm());
            return true;

        } catch (SQLException e) {
            System.err.println(
                    "[DB ERROR] " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<Map<String, Object>> getLeaderboard() {
        String sql =
                "SELECT u.username, MAX(r.wpm) AS best_wpm, " +
                        "AVG(r.accuracy) AS avg_accuracy, COUNT(r.id) AS total_tests " +
                        "FROM typing_results r JOIN users u ON r.user_id = u.id " +
                        "GROUP BY r.user_id, u.username " +
                        "ORDER BY best_wpm DESC FETCH FIRST 10 ROWS ONLY";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("username",     rs.getString("username"));
                row.put("best_wpm",     rs.getInt("best_wpm"));
                row.put("avg_accuracy", Math.round(rs.getDouble("avg_accuracy") * 100.0) / 100.0);
                row.put("total_tests",  rs.getInt("total_tests"));
                list.add(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<TypingResult> getUserHistory(int userId) {
        String sql =
                "SELECT id, user_id, wpm, accuracy, errors, time_taken, key_errors, " +
                        "TO_CHAR(tested_at, 'YYYY-MM-DD HH24:MI:SS') AS tested_at " +
                        "FROM typing_results WHERE user_id = ? ORDER BY tested_at ASC";
        List<TypingResult> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TypingResult r = new TypingResult();
                r.setId(rs.getInt("id"));
                r.setUserId(rs.getInt("user_id"));
                r.setWpm(rs.getInt("wpm"));
                r.setAccuracy(rs.getDouble("accuracy"));
                r.setErrors(rs.getInt("errors"));
                r.setTimeTaken(rs.getDouble("time_taken"));
                r.setKeyErrors(rs.getString("key_errors"));
                r.setTestedAt(rs.getString("tested_at"));
                results.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return results;
    }

    public String predictSkillLevel(int userId) {
        String sql =
                "SELECT AVG(wpm) AS avg_wpm FROM (" +
                        "SELECT wpm FROM typing_results WHERE user_id = ? " +
                        "ORDER BY tested_at DESC) WHERE ROWNUM <= 5";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double avg = rs.getDouble("avg_wpm");
                if (avg < 30) return "Beginner";
                if (avg < 60) return "Intermediate";
                return "Advanced";
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "Beginner";
    }
}