package com.mycompany.employeemanagement.ui;

import com.mycompany.employeemanagement.service.EmployeeService;
import com.mycompany.employeemanagement.service.WorkHistoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class WorkHistoryListForm extends JFrame {

    private static WorkHistoryListForm currentInstance;

    private JTable table;
    private int empId;

    private JButton btnEdit;
    private JButton btnDelete;

    public WorkHistoryListForm(int empId) {
        currentInstance = this;
        this.empId = empId;

        String empCode = EmployeeService.getEmpCodeById(empId);

        setTitle("Quá trình làm việc của nhân viên " + empId + " - mã " + empCode);
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        /* ================= TABLE ================= */

        table = new JTable();
        table.setDefaultEditor(Object.class, null); // khóa edit cell
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        /* ================= BUTTON PANEL ================= */

        JPanel panel = new JPanel();

        JButton btnAdd = new JButton("➕ Thêm mới");
        btnAdd.addActionListener(this::addAction);
        panel.add(btnAdd);

        btnEdit = new JButton("✏️ Sửa");
        btnEdit.setEnabled(false);
        btnEdit.addActionListener(this::editAction);
        panel.add(btnEdit);

        btnDelete = new JButton("❌ Xóa");
        btnDelete.setEnabled(false);
        btnDelete.addActionListener(this::deleteAction);
        panel.add(btnDelete);

        JButton btnReload = new JButton("🔄 Tải lại danh sách");
        btnReload.addActionListener(e -> loadData());
        panel.add(btnReload);

        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dispose());
        panel.add(btnClose);

        add(panel, BorderLayout.SOUTH);

        /* ================= SELECTION LISTENER ================= */

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = table.getSelectedRow() != -1;
                btnEdit.setEnabled(selected);
                btnDelete.setEnabled(selected);
            }
        });

        /* ================= LOAD DATA (PHẢI ĐỂ CUỐI) ================= */
        loadData();

        setVisible(true);
    }

    /* ================= LOAD ================= */

    private void loadData() {
        DefaultTableModel model =
                WorkHistoryService.getWorkHistoryTableModel(empId);
        table.setModel(model);

        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    /* ================= ADD ================= */

    private void addAction(ActionEvent e) {
        new WorkHistoryForm(
                empId,
                null,
                "", "", "", "", "",
                "", "", "", "", "", ""
        );
    }

    /* ================= EDIT ================= */

    private void editAction(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng để sửa");
            return;
        }

        new WorkHistoryForm(
                empId,
                table.getValueAt(row, 0).toString(),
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
                table.getValueAt(row, 12).toString()
        );
    }

    /* ================= DELETE ================= */

    private void deleteAction(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng để xóa");
            return;
        }

        int lastRow = table.getRowCount() - 1;
        if (row != lastRow) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chỉ được xóa trạng thái mới nhất.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String idx = table.getValueAt(row, 0).toString();

        if (JOptionPane.showConfirmDialog(
                this,
                "Bạn chắc chắn muốn xóa?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;

        String err = WorkHistoryService.deleteOne(idx);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Xóa thành công");
        loadData();
    }

    /* ================= RELOAD FROM FORM CON ================= */

    public static void reloadCurrent() {
        if (currentInstance != null) {
            currentInstance.loadData();
        }
    }
}