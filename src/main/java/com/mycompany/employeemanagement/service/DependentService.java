package com.mycompany.employeemanagement.service;

import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DependentService {

    private static final String FILE_PATH = "data/dependents.txt";

    // ✅ cập nhật cột theo bảng mới
    private static final String[] COLUMNS = {
            "EmpID", "Họ tên", "Quan hệ", "Giới tính", "Ngày sinh",
            "CCCD", "Passport", "Người phụ thuộc", "Mã số thuế", "SĐT", "Ghi chú"
    };

    /* ================= LOAD ================= */
    public static DefaultTableModel getDependentTableModel(int empId) {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0);

        for (String[] row : readAll()) {
            if (Integer.parseInt(row[0]) == empId) {
                model.addRow(row);
            }
        }
        return model;
    }

    /* ================= SAVE ================= */
    public static void save(
            int empId,
            String fullName,
            String relation,
            String gender,
            String dob,
            String cccd,
            String passport,
            boolean isDependent,
            String taxCode,
            String phone,
            String note
    ) {
        if (isDuplicate(empId, fullName, dob)) {
            throw new RuntimeException("Người thân này đã tồn tại");
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH, true))) {
            pw.println(
                    empId + "|" +
                    fullName + "|" +
                    relation + "|" +
                    gender + "|" +
                    dob + "|" +
                    (cccd == null ? "" : cccd) + "|" +
                    (passport == null ? "" : passport) + "|" +
                    isDependent + "|" +
                    (taxCode == null ? "" : taxCode) + "|" +
                    (phone == null ? "" : phone) + "|" +
                    (note == null ? "" : note)
            );
        } catch (IOException e) {
            throw new RuntimeException("Lỗi lưu người thân");
        }
    }

    /* ================= UPDATE ================= */
    public static void updateDependent(
            int empId,
            String oldFullName,
            String oldDob,
            String newFullName,
            String newRelation,
            String newGender,
            String newDob,
            String newCccd,
            String newPassport,
            boolean newIsDependent,
            String newTaxCode,
            String newPhone,
            String newNote
    ) {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 11) continue;

                int currentEmpId = Integer.parseInt(p[0]);
                String currentFullName = p[1];
                String currentDob = p[4];

                if (currentEmpId == empId
                        && currentFullName.equalsIgnoreCase(oldFullName)
                        && currentDob.equalsIgnoreCase(oldDob)) {
                    // ghi dữ liệu mới
                    lines.add(empId + "|" + newFullName + "|" + newRelation + "|" + newGender + "|" + newDob + "|" +
                            (newCccd == null ? "" : newCccd) + "|" +
                            (newPassport == null ? "" : newPassport) + "|" +
                            newIsDependent + "|" +
                            (newTaxCode == null ? "" : newTaxCode) + "|" +
                            (newPhone == null ? "" : newPhone) + "|" +
                            (newNote == null ? "" : newNote));
                } else {
                    lines.add(line);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ================= CHECK DUPLICATE ================= */
    private static boolean isDuplicate(int empId, String fullName, String dob) {
        for (String[] row : readAll()) {
            if (Integer.parseInt(row[0]) == empId
                    && row[1].equalsIgnoreCase(fullName)
                    && row[4].equalsIgnoreCase(dob)) {
                return true;
            }
        }
        return false;
    }

    /* ================= READ FILE ================= */
    private static List<String[]> readAll() {
        List<String[]> list = new ArrayList<>();

        File file = new File(FILE_PATH);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length == 11) { // ✅ đủ 11 cột
                    list.add(parts);
                }
            }
        } catch (IOException ignored) {
        }
        return list;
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
                if (p.length < 11) continue;

                int currentEmpId = Integer.parseInt(p[0]);
                if (currentEmpId != empId) {
                    lines.add(line);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ================= DELETE ONE DEPENDENT ================= */
    public static void deleteDependent(int empId, String fullName, String dob) {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 11) continue;

                int currentEmpId = Integer.parseInt(p[0]);
                String currentFullName = p[1];
                String currentDob = p[4];

                if (currentEmpId == empId
                        && currentFullName.equalsIgnoreCase(fullName)
                        && currentDob.equalsIgnoreCase(dob)) {
                    continue; // bỏ qua => xóa
                }
                lines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}