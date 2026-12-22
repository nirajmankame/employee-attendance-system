package com.attendance.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceRecord {
    private int attendanceId;
    private int employeeId;
    private String employeeCode;
    private String employeeName;
    private String department;
    private LocalDate attendanceDate;
    private LocalDateTime clockIn;
    private LocalDateTime clockOut;
    private String status;
    private double totalHours;
    private String remarks;

    public AttendanceRecord() {}

    public AttendanceRecord(int attendanceId, int employeeId, String employeeCode, String employeeName,
                            String department, LocalDate attendanceDate, LocalDateTime clockIn,
                            LocalDateTime clockOut, String status, double totalHours, String remarks) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.employeeName = employeeName;
        this.department = department;
        this.attendanceDate = attendanceDate;
        this.clockIn = clockIn;
        this.clockOut = clockOut;
        this.status = status;
        this.totalHours = totalHours;
        this.remarks = remarks;
    }

    public int getAttendanceId() { return attendanceId; }
    public void setAttendanceId(int attendanceId) { this.attendanceId = attendanceId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }

    public LocalDateTime getClockIn() { return clockIn; }
    public void setClockIn(LocalDateTime clockIn) { this.clockIn = clockIn; }

    public LocalDateTime getClockOut() { return clockOut; }
    public void setClockOut(LocalDateTime clockOut) { this.clockOut = clockOut; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalHours() { return totalHours; }
    public void setTotalHours(double totalHours) { this.totalHours = totalHours; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
