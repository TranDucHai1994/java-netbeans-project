package com.mycompany.employeemanagement.ui;

import com.mycompany.employeemanagement.service.DependentService;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DependentForm extends JFrame {

    private final DependentListForm parent;
    private final int empId;

    private JTextField txtFullName = new JTextField();
    private JComboBox<String> cbRelation =
            new JComboBox<>(new String[]{"", "Cha/mẹ", "Vợ/chồng", "Con", "Khác"});
    private JComboBox<String> cbGender =
            new JComboBox<>(new String[]{"Nam", "Nữ"});
    private JSpinner dobSpinner = new JSpinner(new SpinnerDateModel());

    private JTextField txtCCCD = new JTextField();
    private JTextField txtPassport = new JTextField();
    private JTextField txtPhone = new JTextField();

    private JCheckBox chkDependent = new JCheckBox("Là người phụ thuộc thuế");
    private JTextField txtTaxCode = new JTextField();
    private JTextField txtNote = new JTextField();

    private String oldFullName;
    private String oldDob;
    private boolean isEditMode = false;

    /* ================= CONSTRUCTOR ================= */

    public DependentForm(DependentListForm parent, int empId) {
        this.parent = parent;
        this.empId = empId;
        initUI();
    }

    public DependentForm(
            DependentListForm parent,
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
        this(parent, empId);
        this.isEditMode = true;

        oldFullName = fullName;
        oldDob = dob;

        txtFullName.setText(fullName);
        cbRelation.setSelectedItem(relation);
        cbGender.setSelectedItem(gender);

        try {
            dobSpinner.setValue(java.sql.Date.valueOf(dob));
        } catch (Exception ignored) {}

        txtCCCD.setText(cccd);
        txtPassport.setText(passport);
        txtPhone.setText(phone);
        chkDependent.setSelected(isDependent);
        txtTaxCode.setText(taxCode);
        txtNote.setText(note);
    }

    /* ================= UI ================= */

    private void initUI() {
        setTitle("Thông tin người thân");
        setSize(450, 520);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        add(field("Họ tên *", txtFullName));
        add(comboField("Quan hệ *", cbRelation));
        add(comboField("Giới tính", cbGender));
        add(dateField("Ngày sinh *", dobSpinner));

        add(field("CCCD", txtCCCD));
        add(field("Passport", txtPassport));
        add(field("SĐT", txtPhone));

        // Checkbox phụ thuộc thuế – căn thẳng hàng với input
        JPanel dependentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dependentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // label giả để chiếm cột label (100px giống các field khác)
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(100, 25));

        dependentPanel.add(spacer);
        dependentPanel.add(chkDependent);

        add(dependentPanel);


        add(field("Mã số thuế", txtTaxCode));
        add(field("Ghi chú", txtNote));

        /* ===== BUTTON ===== */
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSave = new JButton("Lưu");
        btnSave.addActionListener(e -> saveDependent());
        btnPanel.add(btnSave);

        add(btnPanel);
    }

    /* ================= FIELD HELPERS ================= */

    private JPanel field(String label, JTextField txt) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lb = new JLabel(label);
        lb.setPreferredSize(new Dimension(100, 25));

        txt.setColumns(20);

        p.add(lb);
        p.add(txt);
        return p;
    }

    private JPanel comboField(String label, JComboBox<?> cb) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lb = new JLabel(label);
        lb.setPreferredSize(new Dimension(100, 25));

        cb.setPreferredSize(new Dimension(180, 25));

        p.add(lb);
        p.add(cb);
        return p;
    }

    private JPanel dateField(String label, JSpinner spinner) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lb = new JLabel(label);
        lb.setPreferredSize(new Dimension(100, 25));

        spinner.setPreferredSize(new Dimension(180, 25));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));

        p.add(lb);
        p.add(spinner);
        return p;
    }

    /* ================= SAVE ================= */

    private void saveDependent() {
        String fullName = txtFullName.getText().trim();
        String relation = cbRelation.getSelectedItem().toString();
        String gender = cbGender.getSelectedItem().toString();

        String dob = new SimpleDateFormat("yyyy-MM-dd")
                .format((Date) dobSpinner.getValue());

        String cccd = txtCCCD.getText().trim();
        String passport = txtPassport.getText().trim();
        String phone = txtPhone.getText().trim();
        boolean isDependent = chkDependent.isSelected();
        String taxCode = txtTaxCode.getText().trim();
        String note = txtNote.getText().trim();

        if (fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên người thân không được để trống");
            return;
        }
        if (relation.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Quan hệ không được để trống");
            return;
        }

        try {
            if (isEditMode) {
                DependentService.updateDependent(
                        empId,
                        oldFullName, oldDob,
                        fullName, relation, gender, dob,
                        cccd, passport,
                        isDependent, taxCode, phone, note
                );
                JOptionPane.showMessageDialog(this, "Cập nhật người thân thành công");
            } else {
                DependentService.save(
                        empId,
                        fullName, relation, gender, dob,
                        cccd, passport,
                        isDependent, taxCode, phone, note
                );
                JOptionPane.showMessageDialog(this, "Thêm người thân thành công");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }

        parent.loadDependentList();
        dispose();
    }
}