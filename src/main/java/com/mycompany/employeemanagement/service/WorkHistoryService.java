package com.mycompany.employeemanagement.service;

import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkHistoryService {

    private static final String FILE_PATH = "data/workhistory.txt";

    private static final String[] COLUMNS = {
            "Index", "EmpID", "Trạng thái ghi", "Ngày hiệu lực trạng thái",
            "Loại hợp đồng", "Phòng ban", "Chức vụ",
            "Ngày hiệu lực hợp đồng", "Đến ngày",
            "Thời gian thử việc", "Thử việc đến ngày",
            "Lương", "Phụ cấp"
    };

    /* ================= LOAD ================= */

    public static DefaultTableModel getWorkHistoryTableModel(int empId) {
        List<String[]> list = readByEmpId(empId);
        bubbleSortByDate(list);

        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0);
        for (String[] row : list) model.addRow(row);

        return model;
    }

    /* ================= VALIDATION ================= */

    private static String validateInput(
            String status,
            String statusDate,
            String contractType,
            String department,
            String position,
            String effDate,
            String endDate,
            String probFrom,
            String probTo,
            String salary,
            String allowance
    ) {

        // Trạng thái ghi
        if (isEmpty(status))
            return "Trạng thái ghi không được để trống.";

        String[] validStatus = {"Tuyển mới", "Tăng lương", "Gia hạn hợp đồng", "Thăng chức", "Khác"};
        if (!inList(status, validStatus))
            return "Trạng thái ghi không hợp lệ.";

        // Ngày hiệu lực trạng thái
        if (!isValidDate(statusDate))
            return "Ngày hiệu lực trạng thái không hợp lệ (yyyy-MM-dd).";

        // Loại hợp đồng
        if (isEmpty(contractType))
            return "Loại hợp đồng không được để trống.";

        String[] validContract = {"Xác định thời hạn", "Không xác định thời hạn", "Thử việc", "Học việc"};
        if (!inList(contractType, validContract))
            return "Loại hợp đồng không hợp lệ.";

        // Phòng ban
        if (isEmpty(department))
            return "Phòng ban không được để trống.";

        // Chức vụ
        if (isEmpty(position))
            return "Chức vụ không được để trống.";

        // Ngày hiệu lực hợp đồng
        if (!isValidDate(effDate))
            return "Ngày hiệu lực hợp đồng không hợp lệ (yyyy-MM-dd).";

        // Hợp đồng đến ngày (nullable)
        if (!isEmpty(endDate) && !isValidDate(endDate))
            return "Hợp đồng đến ngày không hợp lệ (yyyy-MM-dd).";

        // Thời gian thử việc (nullable)
        if (!isEmpty(probFrom) && !isValidDate(probFrom))
            return "Thời gian thử việc không hợp lệ (yyyy-MM-dd).";

        // Thử việc đến ngày (nullable)
        if (!isEmpty(probTo) && !isValidDate(probTo))
            return "Thử việc đến ngày không hợp lệ (yyyy-MM-dd).";

        // Lương
        if (isEmpty(salary))
            return "Lương không được để trống.";

        try {
            double s = Double.parseDouble(salary);
            if (s <= 0) return "Lương phải lớn hơn 0.";
        } catch (Exception e) {
            return "Lương phải là số.";
        }

        // Phụ cấp (nullable → 0)
        if (!isEmpty(allowance)) {
            try {
                Double.parseDouble(allowance);
            } catch (Exception e) {
                return "Phụ cấp phải là số.";
            }
        }

        return null; // OK
    }

    /* ================= SAVE ================= */

    public static String save(
            int empId,
            String status,
            String statusEffectiveDate,
            String contractType,
            String department,
            String position,
            String effectiveDate,
            String endDate,
            String probationFrom,
            String probationTo,
            String salary,
            String allowance
    ) {

        // VALIDATION
        String err = validateInput(status, statusEffectiveDate, contractType, department, position,
                effectiveDate, endDate, probationFrom, probationTo, salary, allowance);
        if (err != null) return err;

        int stt = getNextStt(empId);
        String idx = "idx" + stt;

        LocalDate eff = LocalDate.parse(effectiveDate);
        LocalDate end = isEmpty(endDate) ? null : LocalDate.parse(endDate);

        // Check chồng lấn hợp đồng
        if (isContractStatus(status)) {
            for (String[] row : readByEmpId(empId)) {
                try {
                    String oldStatus = row[2];
                    if (!isContractStatus(oldStatus)) continue;

                    LocalDate oldEff = LocalDate.parse(row[7]);
                    LocalDate oldEnd = row[8].isEmpty() ? null : LocalDate.parse(row[8]);

                    if (isOverlap(eff, end, oldEff, oldEnd))
                        return "Thời gian hợp đồng bị trùng hoặc chồng lấn.";

                } catch (Exception ignored) {}
            }
        }

        new File("data").mkdirs();

        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH, true))) {
            pw.println(
                    idx + "|" +
                            empId + "|" +
                            nv(status) + "|" +
                            nv(statusEffectiveDate) + "|" +
                            nv(contractType) + "|" +
                            nv(department) + "|" +
                            nv(position) + "|" +
                            nv(effectiveDate) + "|" +
                            nv(endDate) + "|" +
                            nv(probationFrom) + "|" +
                            nv(probationTo) + "|" +
                            nv(salary) + "|" +
                            (isEmpty(allowance) ? "0" : allowance)
            );
        } catch (IOException e) {
            return "Lỗi ghi file dữ liệu.";
        }

        return null;
    }

    /* ================= UPDATE ================= */

    public static String update(
            String idx,
            int empId,
            String status,
            String statusEffectiveDate,
            String contractType,
            String department,
            String position,
            String effectiveDate,
            String endDate,
            String probationFrom,
            String probationTo,
            String salary,
            String allowance
    ) {

        // VALIDATION
        String err = validateInput(status, statusEffectiveDate, contractType, department, position,
                effectiveDate, endDate, probationFrom, probationTo, salary, allowance);
        if (err != null) return err;

        LocalDate newEff = LocalDate.parse(effectiveDate);
        LocalDate newEnd = isEmpty(endDate) ? null : LocalDate.parse(endDate);

        // Check chồng lấn hợp đồng
        if (isContractStatus(status)) {
            for (String[] row : readByEmpId(empId)) {

                String rowIdx = row[0];
                if (rowIdx.equals(idx)) continue;

                try {
                    String oldStatus = row[2];
                    if (!isContractStatus(oldStatus)) continue;

                    LocalDate oldEff = LocalDate.parse(row[7]);
                    LocalDate oldEnd = row[8].isEmpty() ? null : LocalDate.parse(row[8]);

                    if (isOverlap(newEff, newEnd, oldEff, oldEnd))
                        return "Thời gian hợp đồng bị trùng hoặc chồng lấn.";

                } catch (Exception ignored) {}
            }
        }

        File file = new File(FILE_PATH);
        if (!file.exists()) return "Không tìm thấy file dữ liệu.";

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);

                String rowIdx = p[0];

                if (rowIdx.equals(idx)) {

                    lines.add(
                            idx + "|" +
                                    empId + "|" +
                                    nv(status) + "|" +
                                    nv(statusEffectiveDate) + "|" +
                                    nv(contractType) + "|" +
                                    nv(department) + "|" +
                                    nv(position) + "|" +
                                    nv(effectiveDate) + "|" +
                                    nv(endDate) + "|" +
                                    nv(probationFrom) + "|" +
                                    nv(probationTo) + "|" +
                                    nv(salary) + "|" +
                                    (isEmpty(allowance) ? "0" : allowance)
                    );

                } else {
                    lines.add(line);
                }
            }

        } catch (Exception e) {
            return "Lỗi đọc file dữ liệu.";
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (Exception e) {
            return "Lỗi ghi file dữ liệu.";
        }

        return null;
    }

    /* ================= DELETE ONE ================= */

    public static String deleteOne(String idx) {

        File file = new File(FILE_PATH);
        if (!file.exists()) return "Không tìm thấy file dữ liệu.";

        List<String[]> rows = readAll();
        if (rows.isEmpty()) return "Không có dữ liệu để xóa.";

        String lastIdx = rows.get(rows.size() - 1)[0];
        if (!idx.equals(lastIdx))
            return "Thao tác không hợp lệ.\n Chỉ thực hiện trên trạng thái mới nhất.";

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);

                String rowIdx = p[0];

                if (rowIdx.equals(idx)) continue;

                lines.add(line);
            }

        } catch (Exception e) {
            return "Lỗi đọc file dữ liệu.";
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (Exception e) {
            return "Lỗi ghi file dữ liệu.";
        }

        return null;
    }

    /* ================= DELETE ALL BY EMPID ================= */

    public static void deleteByEmpId(int empId) {

        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);

                int id = parseInt(p[1]); // EmpID ở cột 1

                if (id != empId) lines.add(line);
            }

        } catch (Exception ignored) {}

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (Exception ignored) {}
    }

    /* ================= UTIL ================= */

    private static boolean inList(String value, String[] list) {
        for (String s : list) if (s.equals(value)) return true;
        return false;
    }

    private static boolean isValidDate(String s) {
        try {
            LocalDate.parse(s);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static int getNextStt(int empId) {
        int max = -1;

        for (String[] row : readByEmpId(empId)) {
            String idx = row[0]; // ví dụ: idx2
            int stt = Integer.parseInt(idx.replace("idx", ""));
            if (stt > max) max = stt;
        }

        return max + 1;
    }

    private static List<String[]> readByEmpId(int empId) {
        List<String[]> list = new ArrayList<>();

        File file = new File(FILE_PATH);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);

                if (parseInt(p[1]) == empId)
                    list.add(p);
            }

        } catch (Exception ignored) {}

        return list;
    }

    private static List<String[]> readAll() {
        List<String[]> list = new ArrayList<>();

        File file = new File(FILE_PATH);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                list.add(line.split("\\|", -1));
            }

        } catch (Exception ignored) {}

        return list;
    }

    private static boolean isContractStatus(String status) {
        return "Tuyển mới".equals(status)
                || "Gia hạn hợp đồng".equals(status)
                || "Tuyển lại".equals(status);
    }

    private static boolean isOverlap(LocalDate f1, LocalDate t1, LocalDate f2, LocalDate t2) {

        LocalDate end1 = (t1 == null) ? LocalDate.MAX : t1;
        LocalDate end2 = (t2 == null) ? LocalDate.MAX : t2;

        if (end1.isBefore(f2) || end2.isBefore(f1)) {
            return false;
        }

        return true;
    }

    private static void bubbleSortByDate(List<String[]> list) {

        int n = list.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {

                try {
                    LocalDate d1 = LocalDate.parse(list.get(j)[7]);
                    LocalDate d2 = LocalDate.parse(list.get(j + 1)[7]);

                    if (d1.isAfter(d2)) {
                        String[] tmp = list.get(j);
                        list.set(j, list.get(j + 1));
                        list.set(j + 1, tmp);
                    }

                } catch (Exception ignored) {}
            }
        }
    }

    private static int parseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String nv(String s) {
        return s == null ? "" : s;
    }
}