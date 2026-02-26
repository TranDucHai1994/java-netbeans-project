package com.mycompany.employeemanagement.ui;

import com.mycompany.employeemanagement.service.WorkHistoryService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

public class WorkHistoryForm extends JFrame {

    private JComboBox<String> cbStatus, cbContractType;
    private JTextField txtDepartment, txtPosition, txtSalary, txtAllowance;

    private JSpinner spStatusDate, spEffDate, spEndDate, spProbFrom, spProbTo;
    private JCheckBox chkNoEndDate, chkNoProbFrom, chkNoProbTo;

    private final int empId;
    private final String idx;
    private final boolean isEdit;

    private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");

    public WorkHistoryForm(
            int empId,
            String idx,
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

        this.empId = empId;
        this.idx = idx;
        this.isEdit = (idx != null);

        setTitle(isEdit ? "Cập nhật quá trình làm việc" : "Thêm quá trình làm việc");
        setSize(600, 700);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        add(comboField("Trạng thái ghi *", cbStatus = new JComboBox<>(new String[]{
                "", "Tuyển mới", "Tăng lương", "Gia hạn hợp đồng", "Thăng chức", "Khác"
        })));
        cbStatus.setSelectedItem(status);

        add(dateField("Ngày hiệu lực trạng thái *", spStatusDate = createDateSpinner(statusDate)));

        add(comboField("Loại hợp đồng *", cbContractType = new JComboBox<>(new String[]{
                "", "Xác định thời hạn", "Không xác định thời hạn", "Thử việc", "Học việc"
        })));
        cbContractType.setSelectedItem(contractType);

        add(textField("Phòng ban *", txtDepartment = new JTextField(department)));
        add(textField("Chức vụ *", txtPosition = new JTextField(position)));

        add(dateField("Ngày hiệu lực hợp đồng *", spEffDate = createDateSpinner(effDate)));

        add(dateWithCheckbox(
                "Hợp đồng đến ngày",
                spEndDate = createDateSpinner(endDate),
                chkNoEndDate = new JCheckBox("Không áp dụng"),
                endDate
        ));

        add(dateWithCheckbox(
                "Thử việc từ",
                spProbFrom = createDateSpinner(probFrom),
                chkNoProbFrom = new JCheckBox("Không áp dụng"),
                probFrom
        ));

        add(dateWithCheckbox(
                "Thử việc đến ngày",
                spProbTo = createDateSpinner(probTo),
                chkNoProbTo = new JCheckBox("Không áp dụng"),
                probTo
        ));

        add(textField("Mức lương *", txtSalary = new JTextField(salary)));
        add(textField("Phụ cấp", txtAllowance = new JTextField(allowance)));

        /* ===== BUTTON ===== */
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSave = new JButton(isEdit ? "Cập nhật" : "Lưu");
        btnSave.addActionListener(this::saveAction);

        JButton btnCancel = new JButton("Hủy");
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        add(btnPanel);

        setVisible(true);
    }

    /* ================= UI HELPERS ================= */

    private JPanel baseRow() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private JLabel label(String text) {
        JLabel lb = new JLabel(text);
        lb.setPreferredSize(new Dimension(150, 25));
        return lb;
    }

    private JPanel textField(String label, JTextField txt) {
        JPanel p = baseRow();
        txt.setPreferredSize(new Dimension(250, 25));
        p.add(label(label));
        p.add(txt);
        return p;
    }

    private JPanel comboField(String label, JComboBox<?> cb) {
        JPanel p = baseRow();
        cb.setPreferredSize(new Dimension(250, 25));
        p.add(label(label));
        p.add(cb);
        return p;
    }

    private JPanel dateField(String label, JSpinner sp) {
        JPanel p = baseRow();
        sp.setPreferredSize(new Dimension(250, 25));
        p.add(label(label));
        p.add(sp);
        return p;
    }

    private JPanel dateWithCheckbox(String labelText, JSpinner sp, JCheckBox chk, String value) {
        JPanel p = baseRow();

        sp.setPreferredSize(new Dimension(180, 25));
        chk.addActionListener(e -> sp.setEnabled(!chk.isSelected()));

        if (value == null || value.trim().isEmpty()) {
            chk.setSelected(true);
            sp.setEnabled(false);
        }

        p.add(label(labelText));
        p.add(sp);
        p.add(chk);
        return p;
    }

    /* ================= DATE SPINNER ================= */

    private JSpinner createDateSpinner(String value) {
        Date date = new Date();
        try {
            if (value != null && !value.trim().isEmpty())
                date = df.parse(value);
        } catch (Exception ignored) {}

        JSpinner spinner = new JSpinner(
                new SpinnerDateModel(date, null, null, java.util.Calendar.DAY_OF_MONTH)
        );
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        return spinner;
    }

    private String getDate(JSpinner spinner, JCheckBox chk) {
        if (chk != null && chk.isSelected()) return "";
        return df.format((Date) spinner.getValue());
    }

    /* ================= SAVE + VALIDATE (GIỮ NGUYÊN) ================= */

    private void saveAction(ActionEvent e) {
        String errUI = validateUI();
        if (errUI != null) {
            JOptionPane.showMessageDialog(this, errUI, "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String error;
        if (isEdit) {
            error = WorkHistoryService.update(
                    idx, empId,
                    cbStatus.getSelectedItem().toString(),
                    getDate(spStatusDate, null),
                    cbContractType.getSelectedItem().toString(),
                    txtDepartment.getText().trim(),
                    txtPosition.getText().trim(),
                    getDate(spEffDate, null),
                    getDate(spEndDate, chkNoEndDate),
                    getDate(spProbFrom, chkNoProbFrom),
                    getDate(spProbTo, chkNoProbTo),
                    txtSalary.getText().trim(),
                    txtAllowance.getText().trim()
            );
        } else {
            error = WorkHistoryService.save(
                    empId,
                    cbStatus.getSelectedItem().toString(),
                    getDate(spStatusDate, null),
                    cbContractType.getSelectedItem().toString(),
                    txtDepartment.getText().trim(),
                    txtPosition.getText().trim(),
                    getDate(spEffDate, null),
                    getDate(spEndDate, chkNoEndDate),
                    getDate(spProbFrom, chkNoProbFrom),
                    getDate(spProbTo, chkNoProbTo),
                    txtSalary.getText().trim(),
                    txtAllowance.getText().trim()
            );
        }

        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, isEdit ? "Cập nhật thành công" : "Lưu thành công");
        WorkHistoryListForm.reloadCurrent();
        dispose();
    }

    private String validateUI() {
        if (txtDepartment.getText().trim().isEmpty()) return "Phòng ban không được để trống.";
        if (txtPosition.getText().trim().isEmpty()) return "Chức vụ không được để trống.";
        if (txtSalary.getText().trim().isEmpty()) return "Lương không được để trống.";

        try {
            double s = Double.parseDouble(txtSalary.getText().trim());
            if (s <= 0) return "Lương phải lớn hơn 0.";
        } catch (Exception e) {
            return "Lương phải là số.";
        }

        if (!txtAllowance.getText().trim().isEmpty()) {
            try {
                Double.parseDouble(txtAllowance.getText().trim());
            } catch (Exception e) {
                return "Phụ cấp phải là số.";
            }
        }
        return null;
    }
}
