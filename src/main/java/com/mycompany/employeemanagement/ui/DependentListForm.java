package com.mycompany.employeemanagement.ui;

import com.mycompany.employeemanagement.service.DependentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DependentListForm extends JFrame {

    private final int empId;
    private final String empCode;

    private JTable table;
    private DefaultTableModel model;

    // ⭐ BUTTON PHẢI LÀ FIELD
    private JButton btnEdit;
    private JButton btnDelete;

    // Cột theo bảng người thân mới
    private static final String[] COLUMNS = {
            "EmpID", "Họ tên", "Quan hệ", "Giới tính",
            "Ngày sinh", "CCCD", "Passport",
            "Người phụ thuộc", "Mã số thuế", "SĐT", "Ghi chú"
    };

    public DependentListForm(int empId, String empCode) {
        this.empId = empId;
        this.empCode = empCode;
        initUI();
        loadDependentList();
    }

    private void initUI() {
        setTitle("Danh sách người thân - NV: " + empCode);
        setSize(1000, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel();
        model.setColumnIdentifiers(COLUMNS);

        table = new JTable(model);

        // ⭐ KHÔNG CHO SỬA TRỰC TIẾP TRÊN JTable
        table.setDefaultEditor(Object.class, null);

        add(new JScrollPane(table), BorderLayout.CENTER);

        /* ================= BUTTON PANEL ================= */

        JPanel btnPanel = new JPanel();

        JButton btnAdd = new JButton("➕ Thêm mới");
        btnAdd.addActionListener(e ->
                new DependentForm(this, empId).setVisible(true)
        );

        btnEdit = new JButton("✏️ Sửa");
        btnEdit.setEnabled(false); // ⭐ disable ban đầu
        btnEdit.addActionListener(e -> editDependent());

        btnDelete = new JButton("❌ Xóa");
        btnDelete.setEnabled(false); // ⭐ disable ban đầu
        btnDelete.addActionListener(e -> deleteDependent());

        JButton btnReload = new JButton("🔄 Tải lại danh sách");
        btnReload.addActionListener(e -> loadDependentList());

        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnReload);
        btnPanel.add(btnClose);

        add(btnPanel, BorderLayout.SOUTH);

        /* ================= TABLE SELECTION LISTENER ================= */
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() != -1;
                btnEdit.setEnabled(selected);
                btnDelete.setEnabled(selected);
            }
        });
    }

    /* ================= LOAD ================= */

    public void loadDependentList() {
        DefaultTableModel newModel = DependentService.getDependentTableModel(empId);
        newModel.setColumnIdentifiers(COLUMNS);
        table.setModel(newModel);
        model = newModel;

        // ⭐ reset trạng thái button
        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    /* ================= EDIT ================= */

    private void editDependent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn người thân để sửa");
            return;
        }

        String fullName = table.getValueAt(row, 1).toString();
        String relation = table.getValueAt(row, 2).toString();
        String gender = table.getValueAt(row, 3).toString();
        String dob = table.getValueAt(row, 4).toString();
        String cccd = table.getValueAt(row, 5).toString();
        String passport = table.getValueAt(row, 6).toString();
        boolean isDependent = Boolean.parseBoolean(table.getValueAt(row, 7).toString());
        String taxCode = table.getValueAt(row, 8).toString();
        String phone = table.getValueAt(row, 9).toString();
        String note = table.getValueAt(row, 10).toString();

        new DependentForm(
                this, empId,
                fullName, relation, gender, dob,
                cccd, passport,
                isDependent, taxCode, phone, note
        ).setVisible(true);
    }

    /* ================= DELETE ================= */

    private void deleteDependent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn người thân để xóa");
            return;
        }

        String fullName = table.getValueAt(row, 1).toString();
        String dob = table.getValueAt(row, 4).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa người thân này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            DependentService.deleteDependent(empId, fullName, dob);
            loadDependentList();
            JOptionPane.showMessageDialog(this, "Đã xóa người thân thành công");
        }
    }
}