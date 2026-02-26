package com.mycompany.employeemanagement.service;

import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.util.*;

public class EmployeeService {

    private static final String FILE_PATH = "data/employees.txt";
    private static int AUTO_ID = 1;

    // ================== CỘT THEO BẢNG MỚI ==================
    private static final String[] COLUMNS = {
            "EmpID", "Mã NV", "Họ tên", "Ngày sinh", "Giới tính",
            "Quốc tịch", "CCCD", "Passport", "Mã số thuế", "Số BHXH",
            "SĐT", "Email", "Địa chỉ", "Hôn nhân", "Trình độ", "Chuyên môn"
    };

    /* ================== LOAD TABLE ================== */
    public static DefaultTableModel getEmployeeTableModel() {
        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(COLUMNS);

        File file = new File(FILE_PATH);
        if (!file.exists()) return model;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int maxId = 0;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 16) continue;

                model.addRow(p);

                int id = Integer.parseInt(p[0]);
                if (id > maxId) maxId = id;
            }
            AUTO_ID = maxId + 1;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }

    /* ================== SAVE EMPLOYEE ================== */
    public static void save(
            String empCode,
            String fullName,
            String dob,
            String gender,
            String nationality,
            String cccd,
            String passport,
            String taxCode,
            String socialInsuranceNo,
            String phone,
            String email,
            String address,
            String maritalStatus,
            String educationLevel,
            String specialization
    ) {
        new File("data").mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH, true))) {

            String line =
                    AUTO_ID + "|" +
                    empCode + "|" +
                    fullName + "|" +
                    dob + "|" +
                    gender + "|" +
                    (nationality == null ? "" : nationality) + "|" +
                    (cccd == null ? "" : cccd) + "|" +
                    (passport == null ? "" : passport) + "|" +
                    (taxCode == null ? "" : taxCode) + "|" +
                    (socialInsuranceNo == null ? "" : socialInsuranceNo) + "|" +
                    phone + "|" +
                    (email == null ? "" : email) + "|" +
                    (address == null ? "" : address) + "|" +
                    maritalStatus + "|" +
                    educationLevel + "|" +
                    (specialization == null ? "" : specialization);

            bw.write(line);
            bw.newLine();
            AUTO_ID++;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ================== UPDATE EMPLOYEE ================== */
    public static void updateEmployee(
            int empId,
            String empCode,
            String fullName,
            String dob,
            String gender,
            String nationality,
            String cccd,
            String passport,
            String taxCode,
            String socialInsuranceNo,
            String phone,
            String email,
            String address,
            String maritalStatus,
            String educationLevel,
            String specialization
    ) {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 16) continue;

                int currentId = Integer.parseInt(p[0]);

                if (currentId == empId) {
                    lines.add(
                            empId + "|" + empCode + "|" + fullName + "|" + dob + "|" + gender + "|" +
                            (nationality == null ? "" : nationality) + "|" +
                            (cccd == null ? "" : cccd) + "|" +
                            (passport == null ? "" : passport) + "|" +
                            (taxCode == null ? "" : taxCode) + "|" +
                            (socialInsuranceNo == null ? "" : socialInsuranceNo) + "|" +
                            phone + "|" +
                            (email == null ? "" : email) + "|" +
                            (address == null ? "" : address) + "|" +
                            maritalStatus + "|" +
                            educationLevel + "|" +
                            (specialization == null ? "" : specialization)
                    );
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

    /* ================== CHECK DUPLICATE CODE ================== */
    public static boolean isDuplicateCode(String empCode) {
        File file = new File(FILE_PATH);
        if (!file.exists()) return false;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length >= 2 && p[1].equalsIgnoreCase(empCode)) {
                    return true;
                }
            }

        } catch (IOException ignored) {}
        return false;
    }

    /* ================== CHECK DUPLICATE CCCD ================== */
    public static boolean isDuplicateCccd(String cccd) {
        if (cccd == null || cccd.isEmpty()) return false;

        File file = new File(FILE_PATH);
        if (!file.exists()) return false;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length >= 7 && p[6].equalsIgnoreCase(cccd)) {
                    return true;
                }
            }

        } catch (IOException ignored) {}
        return false;
    }

    /* ================== DELETE EMPLOYEE ================== */
    public static void deleteEmployeeById(int empId) {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 16) continue;

                int currentId = Integer.parseInt(p[0]);
                if (currentId != empId) {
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

        // Xóa dữ liệu liên quan
        DependentService.deleteByEmpId(empId);
        WorkHistoryService.deleteByEmpId(empId);
    }
    
    public static String getEmpCodeById(int empId) {
            try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    int id = Integer.parseInt(parts[0]);
                    if (id == empId) {
                        return parts[1]; // empCode
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
    }


}