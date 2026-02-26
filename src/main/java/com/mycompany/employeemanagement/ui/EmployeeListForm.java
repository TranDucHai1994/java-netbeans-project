package com.mycompany.employeemanagement.ui;

import com.mycompany.employeemanagement.service.EmployeeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EmployeeListForm extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    // Buttons (phải là field)
    private JButton btnUpdate;
    private JButton btnDelete;

    // Columns
    private static final String[] COLUMNS = {
            "EmpID", "Mã NV", "Họ tên", "Ngày sinh", "Giới tính",
            "Quốc tịch", "CCCD", "Passport", "Mã số thuế", "Số BHXH",
            "SĐT", "Email", "Địa chỉ", "Hôn nhân", "Trình độ", "Chuyên môn"
    };

    public EmployeeListForm() {
        initUI();
        loadEmployeeList();
    }

    /* ================= UI ================= */

    private void initUI() {
        setTitle("Danh sách nhân viên");
        setSize(1200, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        /* ===== TABLE ===== */

        model = new DefaultTableModel();
        model.setColumnIdentifiers(COLUMNS);

        table = new JTable(model);
        table.setDefaultEditor(Object.class, null); // không cho sửa trực tiếp
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table), BorderLayout.CENTER);

        /* ===== BUTTON PANEL ===== */

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton btnAdd = new JButton("➕ Thêm mới");
        btnAdd.addActionListener(e -> new EmployeeForm(this).setVisible(true));

        btnUpdate = new JButton("✏️ Sửa");
        btnUpdate.setEnabled(false);
        btnUpdate.addActionListener(e -> updateEmployee());

        btnDelete = new JButton("❌ Xóa");
        btnDelete.setEnabled(false);
        btnDelete.addActionListener(e -> deleteEmployee());

        JButton btnDependent = new JButton("👤 Người thân");
        btnDependent.addActionListener(e -> openDependentList());

        JButton btnWorkHistory = new JButton("⏳ Quá trình làm việc");
        btnWorkHistory.addActionListener(e -> openWorkHistory());

        JButton btnReload = new JButton("🔄 Tải lại danh sách");
        btnReload.addActionListener(e -> loadEmployeeList());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnDependent);
        buttonPanel.add(btnWorkHistory);
        buttonPanel.add(btnReload);

        add(buttonPanel, BorderLayout.SOUTH);

        /* ===== SELECTION LISTENER ===== */

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() != -1;
                btnUpdate.setEnabled(selected);
                btnDelete.setEnabled(selected);
            }
        });
    }

    /* ================= LOAD ================= */

    public void loadEmployeeList() {
        DefaultTableModel newModel = EmployeeService.getEmployeeTableModel();
        newModel.setColumnIdentifiers(COLUMNS);
        table.setModel(newModel);
        model = newModel;

        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    /* ================= COMMON ================= */

    private Integer getSelectedEmpId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chọn nhân viên để thao tác!",
                    "Lưu ý",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }
        return Integer.parseInt(table.getValueAt(row, 0).toString());
    }

    private String getSelectedEmpCode() {
        int row = table.getSelectedRow();
        if (row == -1) return null;
        return table.getValueAt(row, 1).toString();
    }

    /* ================= ACTIONS ================= */

    private void openDependentList() {
        Integer empId = getSelectedEmpId();
        if (empId == null) return;

        new DependentListForm(empId, getSelectedEmpCode()).setVisible(true);
    }

    private void openWorkHistory() {
        Integer empId = getSelectedEmpId();
        if (empId == null) return;

        new WorkHistoryListForm(empId).setVisible(true);
    }

    private void deleteEmployee() {
        Integer empId = getSelectedEmpId();
        if (empId == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn chắc chắn muốn xóa nhân viên này?\n"
                        + "Lưu ý: Người thân và Quá trình làm việc cũng sẽ bị xóa!",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            EmployeeService.deleteEmployeeById(empId);
            loadEmployeeList();
            JOptionPane.showMessageDialog(
                    this,
                    "Đã xóa toàn bộ thông tin nhân viên!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void updateEmployee() {
        Integer empId = getSelectedEmpId();
        if (empId == null) return;

        int row = table.getSelectedRow();

        new EmployeeForm(
                this,
                empId,
                table.getValueAt(row, 1).toString(),
                table.getValueAt(row, 2).toString(),
                table.getValueAt(row, 3).toString(),
                table.getValueAt(row, 4).toString(),
                table.getValueAt(row, 5).toString(),
                table.getValueAt(row, 6).toString(),
                table.getValueAt(row, 7).toString(),
                table.getValueAt(row, 8).toString(),
                table.getValueAt(row, 9).toString(),
                table.getValueAt(row, 10).toString(),
                table.getValueAt(row, 11).toString(),
                table.getValueAt(row, 12).toString(),
                table.getValueAt(row, 13).toString(),
                table.getValueAt(row, 14).toString(),
                table.getValueAt(row, 15).toString()
        ).setVisible(true);
    }
}
