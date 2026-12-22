package com.attendance.ui;

import com.attendance.dao.AttendanceDAO;
import com.attendance.model.AttendanceRecord;
import com.attendance.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EmployeeDashboardFrame extends JFrame {
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final User currentUser;
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final JLabel clockLabel = new JLabel();
    private final JTextField remarksField = new JTextField(22);

    private final DefaultTableModel historyModel = new DefaultTableModel(
        new String[]{"Date", "Clock In", "Clock Out", "Status", "Hours", "Remarks"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };

    public EmployeeDashboardFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Employee Attendance System - Employee Portal (" + currentUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(null);
        initUI();
        startClock();
        loadMyAttendance();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Welcome, " + currentUser.getUsername());
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(30, 58, 138));
        header.add(title, BorderLayout.WEST);

        clockLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        header.add(clockLabel, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        header.add(logoutBtn, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actions.add(new JLabel("Remarks:"));
        actions.add(remarksField);

        JButton clockInBtn = new JButton("Clock In");
        clockInBtn.setBackground(new Color(22, 163, 74));
        clockInBtn.setForeground(Color.WHITE);
        clockInBtn.addActionListener(e -> handleClockIn());
        actions.add(clockInBtn);

        JButton clockOutBtn = new JButton("Clock Out");
        clockOutBtn.setBackground(new Color(220, 38, 38));
        clockOutBtn.setForeground(Color.WHITE);
        clockOutBtn.addActionListener(e -> handleClockOut());
        actions.add(clockOutBtn);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(actions, BorderLayout.NORTH);
        center.add(new JScrollPane(new JTable(historyModel)), BorderLayout.CENTER);

        root.add(center, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void startClock() {
        clockLabel.setText("   " + LocalDateTime.now().format(CLOCK_FMT));
        new Timer(1000, e -> clockLabel.setText("   " + LocalDateTime.now().format(CLOCK_FMT))).start();
    }

    private void handleClockIn() {
        if (currentUser.getEmployeeId() == null) {
            JOptionPane.showMessageDialog(this, "No employee profile linked to this account.");
            return;
        }
        try {
            attendanceDAO.clockIn(currentUser.getEmployeeId(), remarksField.getText().trim());
            remarksField.setText("");
            JOptionPane.showMessageDialog(this, "Clock-in recorded successfully.");
            loadMyAttendance();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Clock-in failed: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleClockOut() {
        if (currentUser.getEmployeeId() == null) {
            JOptionPane.showMessageDialog(this, "No employee profile linked to this account.");
            return;
        }
        try {
            boolean ok = attendanceDAO.clockOut(currentUser.getEmployeeId(), remarksField.getText().trim());
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Please clock in first before clocking out.");
                return;
            }
            remarksField.setText("");
            JOptionPane.showMessageDialog(this, "Clock-out recorded successfully.");
            loadMyAttendance();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Clock-out failed: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadMyAttendance() {
        historyModel.setRowCount(0);
        if (currentUser.getEmployeeId() == null) {
            return;
        }
        try {
            List<AttendanceRecord> list = attendanceDAO.findRecords(
                currentUser.getEmployeeId(),
                LocalDate.now().minusDays(30),
                LocalDate.now()
            );
            for (AttendanceRecord r : list) {
                historyModel.addRow(new Object[]{
                    r.getAttendanceDate(),
                    r.getClockIn() != null ? r.getClockIn().format(TIME_FMT) : "-",
                    r.getClockOut() != null ? r.getClockOut().format(TIME_FMT) : "-",
                    r.getStatus(),
                    String.format("%.2f", r.getTotalHours()),
                    r.getRemarks() != null ? r.getRemarks() : ""
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load history: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
