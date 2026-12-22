package com.attendance.ui;

import com.attendance.dao.AttendanceDAO;
import com.attendance.dao.EmployeeDAO;
import com.attendance.model.AttendanceRecord;
import com.attendance.model.Employee;
import com.attendance.model.User;
import com.attendance.util.ReportExporter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardFrame extends JFrame {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final User currentUser;
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    private final DefaultTableModel employeeTableModel = new DefaultTableModel(
        new String[]{"ID", "Code", "Full Name", "Email", "Department", "Designation", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };

    private final DefaultTableModel attendanceTableModel = new DefaultTableModel(
        new String[]{"Date", "Code", "Name", "Department", "Clock In", "Clock Out", "Status", "Hours", "Remarks"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };

    private List<AttendanceRecord> lastLoadedRecords = new ArrayList<>();
    private final JTextField fromDateField = new JTextField(LocalDate.now().minusDays(30).toString(), 10);
    private final JTextField toDateField = new JTextField(LocalDate.now().toString(), 10);

    public AdminDashboardFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("Employee Attendance System - Admin Dashboard (" + currentUser.getUsername() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        initUI();
        refreshEmployees();
        refreshAttendance();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topBar = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Admin Dashboard — Logged in as " + currentUser.getUsername());
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(30, 58, 138));
        topBar.add(title, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        topBar.add(logoutBtn, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Attendance & Reports", buildAttendancePanel());
        tabs.addTab("Manage Employees", buildEmployeesPanel());
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterBar.add(new JLabel("From (YYYY-MM-DD):"));
        filterBar.add(fromDateField);
        filterBar.add(new JLabel("To:"));
        filterBar.add(toDateField);

        JButton refreshBtn = new JButton("Filter / Refresh");
        refreshBtn.addActionListener(e -> refreshAttendance());
        filterBar.add(refreshBtn);

        JButton exportCsvBtn = new JButton("Export CSV");
        exportCsvBtn.addActionListener(e -> exportReport("csv"));
        filterBar.add(exportCsvBtn);

        JButton exportExcelBtn = new JButton("Export Excel (.xls)");
        exportExcelBtn.addActionListener(e -> exportReport("xls"));
        filterBar.add(exportExcelBtn);

        JButton exportPdfBtn = new JButton("Export PDF");
        exportPdfBtn.addActionListener(e -> exportReport("pdf"));
        filterBar.add(exportPdfBtn);

        panel.add(filterBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(attendanceTableModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildEmployeesPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JTable table = new JTable(employeeTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Employee");
        addBtn.addActionListener(e -> openAddEmployeeDialog());
        actions.add(addBtn);

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an employee row first.");
                return;
            }
            int empId = (int) employeeTableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete employee ID " + empId + " and their attendance logs?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    employeeDAO.deleteEmployee(empId);
                    refreshEmployees();
                    refreshAttendance();
                } catch (SQLException ex) {
                    showError("Failed to delete employee: " + ex.getMessage());
                }
            }
        });
        actions.add(deleteBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshEmployees());
        actions.add(refreshBtn);

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void openAddEmployeeDialog() {
        JTextField code = new JTextField();
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField dept = new JTextField();
        JTextField desig = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Employee Code:")); form.add(code);
        form.add(new JLabel("Full Name:")); form.add(name);
        form.add(new JLabel("Email:")); form.add(email);
        form.add(new JLabel("Department:")); form.add(dept);
        form.add(new JLabel("Designation:")); form.add(desig);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Employee",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            Employee emp = new Employee(0, code.getText().trim(), name.getText().trim(),
                email.getText().trim(), dept.getText().trim(), desig.getText().trim(), "ACTIVE");
            try {
                employeeDAO.addEmployee(emp);
                refreshEmployees();
            } catch (SQLException ex) {
                showError("Failed to add employee: " + ex.getMessage());
            }
        }
    }

    private void refreshEmployees() {
        employeeTableModel.setRowCount(0);
        try {
            for (Employee e : employeeDAO.findAll()) {
                employeeTableModel.addRow(new Object[]{
                    e.getEmployeeId(), e.getEmployeeCode(), e.getFullName(),
                    e.getEmail(), e.getDepartment(), e.getDesignation(), e.getStatus()
                });
            }
        } catch (SQLException ex) {
            showError("Could not load employees: " + ex.getMessage());
        }
    }

    private void refreshAttendance() {
        attendanceTableModel.setRowCount(0);
        try {
            LocalDate from = fromDateField.getText().isBlank() ? null : LocalDate.parse(fromDateField.getText().trim());
            LocalDate to = toDateField.getText().isBlank() ? null : LocalDate.parse(toDateField.getText().trim());
            lastLoadedRecords = attendanceDAO.findRecords(null, from, to);

            for (AttendanceRecord r : lastLoadedRecords) {
                attendanceTableModel.addRow(new Object[]{
                    r.getAttendanceDate(),
                    r.getEmployeeCode(),
                    r.getEmployeeName(),
                    r.getDepartment(),
                    r.getClockIn() != null ? r.getClockIn().format(TIME_FMT) : "-",
                    r.getClockOut() != null ? r.getClockOut().format(TIME_FMT) : "-",
                    r.getStatus(),
                    String.format("%.2f", r.getTotalHours()),
                    r.getRemarks() != null ? r.getRemarks() : ""
                });
            }
        } catch (DateTimeParseException ex) {
            showError("Invalid date format. Please use YYYY-MM-DD.");
        } catch (SQLException ex) {
            showError("Could not load attendance logs: " + ex.getMessage());
        }
    }

    private void exportReport(String format) {
        if (lastLoadedRecords.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No attendance records to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("attendance_report." + format));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            switch (format) {
                case "csv" -> ReportExporter.exportToCsv(lastLoadedRecords, file);
                case "xls" -> ReportExporter.exportToExcelXml(lastLoadedRecords, file);
                case "pdf" -> ReportExporter.exportToPdf(lastLoadedRecords, file,
                    "Employee Attendance Report (" + LocalDate.now() + ")");
                default -> throw new IllegalArgumentException("Unsupported format: " + format);
            }
            JOptionPane.showMessageDialog(this, "Report exported successfully to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            showError("Failed to export report: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
