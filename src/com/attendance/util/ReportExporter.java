package com.attendance.util;

import com.attendance.model.AttendanceRecord;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Exports attendance reports to Excel-compatible CSV (.csv), SpreadsheetML (.xls),
 * and valid PDF 1.4 (.pdf) without requiring external third-party JARs.
 */
public final class ReportExporter {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private ReportExporter() {}

    public static void exportToCsv(List<AttendanceRecord> records, File outputFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFile);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(osw)) {
            // UTF-8 BOM so Microsoft Excel detects UTF-8 properly
            fos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
            out.println("Date,Employee Code,Employee Name,Department,Clock In,Clock Out,Status,Total Hours,Remarks");
            for (AttendanceRecord r : records) {
                out.printf("%s,%s,%s,%s,%s,%s,%s,%.2f,%s%n",
                    csv(r.getAttendanceDate() != null ? r.getAttendanceDate().format(DATE_FMT) : ""),
                    csv(r.getEmployeeCode()),
                    csv(r.getEmployeeName()),
                    csv(r.getDepartment()),
                    csv(r.getClockIn() != null ? r.getClockIn().format(TIME_FMT) : "-"),
                    csv(r.getClockOut() != null ? r.getClockOut().format(TIME_FMT) : "-"),
                    csv(r.getStatus()),
                    r.getTotalHours(),
                    csv(r.getRemarks() != null ? r.getRemarks() : "")
                );
            }
        }
    }

    public static void exportToExcelXml(List<AttendanceRecord> records, File outputFile) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {
            out.println("<?xml version=\"1.0\"?>");
            out.println("<?mso-application progid=\"Excel.Sheet\"?>");
            out.println("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"");
            out.println(" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">");
            out.println(" <Styles>");
            out.println("  <Style ss:ID=\"header\"><Font ss:Bold=\"1\" ss:Color=\"#FFFFFF\"/>"
                + "<Interior ss:Color=\"#1E3A8A\" ss:Pattern=\"Solid\"/></Style>");
            out.println(" </Styles>");
            out.println(" <Worksheet ss:Name=\"Attendance Report\"><Table>");

            String[] headers = {"Date", "Employee Code", "Employee Name", "Department",
                "Clock In", "Clock Out", "Status", "Total Hours", "Remarks"};
            out.print("  <Row>");
            for (String h : headers) {
                out.printf("<Cell ss:StyleID=\"header\"><Data ss:Type=\"String\">%s</Data></Cell>", xml(h));
            }
            out.println("</Row>");

            for (AttendanceRecord r : records) {
                out.print("  <Row>");
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>",
                    xml(r.getAttendanceDate() != null ? r.getAttendanceDate().format(DATE_FMT) : ""));
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>", xml(r.getEmployeeCode()));
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>", xml(r.getEmployeeName()));
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>", xml(r.getDepartment()));
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>",
                    xml(r.getClockIn() != null ? r.getClockIn().format(TIME_FMT) : "-"));
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>",
                    xml(r.getClockOut() != null ? r.getClockOut().format(TIME_FMT) : "-"));
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>", xml(r.getStatus()));
                out.printf("<Cell><Data ss:Type=\"Number\">%.2f</Data></Cell>", r.getTotalHours());
                out.printf("<Cell><Data ss:Type=\"String\">%s</Data></Cell>",
                    xml(r.getRemarks() != null ? r.getRemarks() : ""));
                out.println("</Row>");
            }

            out.println(" </Table></Worksheet>");
            out.println("</Workbook>");
        }
    }

    public static void exportToPdf(List<AttendanceRecord> records, File outputFile, String title) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(title);
        lines.add("=".repeat(82));
        lines.add(String.format("%-10s %-8s %-18s %-12s %-8s %-8s %-9s %5s",
            "Date", "Code", "Name", "Department", "In", "Out", "Status", "Hours"));
        lines.add("-".repeat(82));

        for (AttendanceRecord r : records) {
            lines.add(String.format("%-10s %-8s %-18s %-12s %-8s %-8s %-9s %5.2f",
                r.getAttendanceDate() != null ? r.getAttendanceDate().format(DATE_FMT) : "",
                trim(r.getEmployeeCode(), 8),
                trim(r.getEmployeeName(), 18),
                trim(r.getDepartment(), 12),
                r.getClockIn() != null ? r.getClockIn().format(TIME_FMT) : "-",
                r.getClockOut() != null ? r.getClockOut().format(TIME_FMT) : "-",
                trim(r.getStatus(), 9),
                r.getTotalHours()
            ));
        }

        lines.add("-".repeat(82));
        lines.add("Total records: " + records.size());

        byte[] pdfBytes = buildSimplePdf(lines);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            fos.write(pdfBytes);
        }
    }

    private static byte[] buildSimplePdf(List<String> lines) throws IOException {
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 9 Tf\n40 760 Td\n13 TL\n");
        for (int i = 0; i < lines.size(); i++) {
            String escaped = escapePdfText(lines.get(i));
            if (i == 0) {
                stream.append("(").append(escaped).append(") Tj\n");
            } else {
                stream.append("T* (").append(escaped).append(") Tj\n");
            }
        }
        stream.append("ET\n");
        byte[] contentBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        out.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));

        offsets.add(out.size());
        out.write("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));

        offsets.add(out.size());
        out.write("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));

        offsets.add(out.size());
        out.write(("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
            + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n")
            .getBytes(StandardCharsets.ISO_8859_1));

        offsets.add(out.size());
        out.write("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n"
            .getBytes(StandardCharsets.ISO_8859_1));

        offsets.add(out.size());
        out.write(("5 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n")
            .getBytes(StandardCharsets.ISO_8859_1));
        out.write(contentBytes);
        out.write("endstream\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));

        int xrefStart = out.size();
        out.write(("xref\n0 " + (offsets.size() + 1) + "\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
        for (int off : offsets) {
            out.write(String.format("%010d 00000 n \n", off).getBytes(StandardCharsets.ISO_8859_1));
        }
        out.write(("trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n"
            + xrefStart + "\n%%EOF\n").getBytes(StandardCharsets.ISO_8859_1));

        return out.toByteArray();
    }

    private static String escapePdfText(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static String csv(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private static String xml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;");
    }

    private static String trim(String value, int maxLen) {
        if (value == null) return "";
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }
}
