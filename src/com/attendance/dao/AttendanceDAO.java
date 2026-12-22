package com.attendance.dao;

import com.attendance.model.AttendanceRecord;
import com.attendance.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {
    private static final LocalTime LATE_THRESHOLD = LocalTime.of(9, 15);

    public void clockIn(int employeeId, String remarks) throws SQLException {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        String status = now.toLocalTime().isAfter(LATE_THRESHOLD) ? "LATE" : "PRESENT";

        String sql = "INSERT INTO attendance_logs (employee_id, attendance_date, clock_in, status, remarks) "
            + "VALUES (?, ?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE clock_in = COALESCE(clock_in, VALUES(clock_in)), remarks = VALUES(remarks)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(today));
            ps.setTimestamp(3, Timestamp.valueOf(now));
            ps.setString(4, status);
            ps.setString(5, remarks != null ? remarks : "Clocked in via desktop app");
            ps.executeUpdate();
        }
    }

    public boolean clockOut(int employeeId, String remarks) throws SQLException {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        String selectSql = "SELECT clock_in FROM attendance_logs WHERE employee_id = ? AND attendance_date = ?";
        String updateSql = "UPDATE attendance_logs SET clock_out = ?, total_hours = ?, status = ?, remarks = ? "
            + "WHERE employee_id = ? AND attendance_date = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement selectPs = conn.prepareStatement(selectSql)) {
            selectPs.setInt(1, employeeId);
            selectPs.setDate(2, Date.valueOf(today));

            try (ResultSet rs = selectPs.executeQuery()) {
                if (!rs.next() || rs.getTimestamp("clock_in") == null) {
                    return false;
                }
                LocalDateTime clockIn = rs.getTimestamp("clock_in").toLocalDateTime();
                double hours = Duration.between(clockIn, now).toMinutes() / 60.0;
                String status = hours < 5.0 ? "HALF_DAY"
                    : (clockIn.toLocalTime().isAfter(LATE_THRESHOLD) ? "LATE" : "PRESENT");

                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setTimestamp(1, Timestamp.valueOf(now));
                    updatePs.setDouble(2, Math.max(0.0, hours));
                    updatePs.setString(3, status);
                    updatePs.setString(4, remarks != null ? remarks : "Clocked out via desktop app");
                    updatePs.setInt(5, employeeId);
                    updatePs.setDate(6, Date.valueOf(today));
                    return updatePs.executeUpdate() > 0;
                }
            }
        }
    }

    public List<AttendanceRecord> findRecords(Integer employeeId, LocalDate fromDate, LocalDate toDate)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT a.attendance_id, a.employee_id, e.employee_code, e.full_name, e.department, "
            + "a.attendance_date, a.clock_in, a.clock_out, a.status, a.total_hours, a.remarks "
            + "FROM attendance_logs a "
            + "JOIN employees e ON a.employee_id = e.employee_id "
            + "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (employeeId != null) {
            sql.append(" AND a.employee_id = ?");
            params.add(employeeId);
        }
        if (fromDate != null) {
            sql.append(" AND a.attendance_date >= ?");
            params.add(Date.valueOf(fromDate));
        }
        if (toDate != null) {
            sql.append(" AND a.attendance_date <= ?");
            params.add(Date.valueOf(toDate));
        }
        sql.append(" ORDER BY a.attendance_date DESC, e.employee_code ASC");

        List<AttendanceRecord> records = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp inTs = rs.getTimestamp("clock_in");
                    Timestamp outTs = rs.getTimestamp("clock_out");
                    records.add(new AttendanceRecord(
                        rs.getInt("attendance_id"),
                        rs.getInt("employee_id"),
                        rs.getString("employee_code"),
                        rs.getString("full_name"),
                        rs.getString("department"),
                        rs.getDate("attendance_date").toLocalDate(),
                        inTs != null ? inTs.toLocalDateTime() : null,
                        outTs != null ? outTs.toLocalDateTime() : null,
                        rs.getString("status"),
                        rs.getDouble("total_hours"),
                        rs.getString("remarks")
                    ));
                }
            }
        }
        return records;
    }
}
