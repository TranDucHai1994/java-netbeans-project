package com.mycompany.employeemanagement.ui;

import com.mycompany.employeemanagement.service.EmployeeService;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class EmployeeForm extends JFrame {

    private final EmployeeListForm parentForm;

    private int empId = -1;
    private boolean isEditMode = false;

    private JTextField txtEmpCode = new JTextField();
    private JTextField txtFullName = new JTextField();

    private JComboBox<String> cbGender =
            new JComboBox<>(new String[]{"", "Nam", "Nữ"});

    private JSpinner dobSpinner = new JSpinner(new SpinnerDateModel());

    private JTextField txtNationality = new JTextField();
    private JTextField txtCCCD = new JTextField();
    private JTextField txtPassport = new JTextField();
    private JTextField txtTaxCode = new JTextField();
    private JTextField txtSocialInsuranceNo = new JTextField();
    private JTextField txtPhone = new JTextField();
    private JTextField txtEmail = new JTextField();
    private JTextField txtAddress = new JTextField();

    private JComboBox<String> cbMaritalStatus =
            new JComboBox<>(new String[]{"", "Độc thân", "Đã kết hôn", "Ly hôn"});

    private JComboBox<String> cbEducation =
            new JComboBox<>(new String[]{"", "THPT", "Đại học", "Đào tạo sau đại học"});

    private JTextField txtSpecialization = new JTextField();

    /* ================== ADD MODE ================== */
    public EmployeeForm(EmployeeListForm parentForm) {
        this.parentForm = parentForm;
        initUI("Thêm nhân viên");
    }

    /* ================== EDIT MODE ================== */
    public EmployeeForm(
            EmployeeListForm parentForm,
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
            String education,
            String specialization
    ) {

        this.parentForm = parentForm;
        this.empId = empId;
        this.isEditMode = true;

        initUI("Cập nhật nhân viên");

        txtEmpCode.setText(empCode);
        txtEmpCode.setEditable(false);

        txtFullName.setText(fullName);
        cbGender.setSelectedItem(gender);

        try {
            dobSpinner.setValue(java.sql.Date.valueOf(dob));
        } catch (Exception ignored) {}

        txtNationality.setText(nationality);
        txtCCCD.setText(cccd);
        txtPassport.setText(passport);
        txtTaxCode.setText(taxCode);
        txtSocialInsuranceNo.setText(socialInsuranceNo);
        txtPhone.setText(phone);
        txtEmail.setText(email);
        txtAddress.setText(address);
        cbMaritalStatus.setSelectedItem(maritalStatus);
        cbEducation.setSelectedItem(education);
        txtSpecialization.setText(specialization);
    }

    /* ================== UI ================== */
    private void initUI(String title) {

        setTitle(title);
        setSize(450, 650);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        add(field("Mã NV *", txtEmpCode));
        add(field("Họ tên *", txtFullName));
        add(comboField("Giới tính", cbGender));
        add(dateField("Ngày sinh *", dobSpinner));

        add(field("Quốc tịch", txtNationality));
        add(field("CCCD", txtCCCD));
        add(field("Passport", txtPassport));
        add(field("Mã số thuế", txtTaxCode));
        add(field("Số BHXH", txtSocialInsuranceNo));
        add(field("SĐT *", txtPhone));
        add(field("Email", txtEmail));
        add(field("Địa chỉ", txtAddress));
        add(comboField("Hôn nhân", cbMaritalStatus));
        add(comboField("Trình độ", cbEducation));
        add(field("Chuyên môn", txtSpecialization));

        /* ===== BUTTON PANEL (CENTER) ===== */
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSave = new JButton("Lưu");
        btnSave.addActionListener(e -> saveEmployee());

        btnPanel.add(btnSave);
        add(btnPanel);
    }

    /* ================== FIELD HELPERS ================== */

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

    /* ================== SAVE / UPDATE ================== */
    private void saveEmployee() {

        String empCode = txtEmpCode.getText().trim();
        String fullName = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();

        if (empCode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã nhân viên không được để trống");
            return;
        }

        if (!isEditMode && EmployeeService.isDuplicateCode(empCode)) {
            JOptionPane.showMessageDialog(this, "Mã nhân viên đã tồn tại");
            return;
        }

        if (fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên nhân viên không được để trống");
            return;
        }

        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Số điện thoại không được để trống");
            return;
        }

        String dob = new SimpleDateFormat("yyyy-MM-dd")
                .format((Date) dobSpinner.getValue());

        if (isEditMode) {
            EmployeeService.updateEmployee(
                    empId,
                    empCode,
                    fullName,
                    dob,
                    cbGender.getSelectedItem().toString(),
                    txtNationality.getText().trim(),
                    txtCCCD.getText().trim(),
                    txtPassport.getText().trim(),
                    txtTaxCode.getText().trim(),
                    txtSocialInsuranceNo.getText().trim(),
                    txtPhone.getText().trim(),
                    txtEmail.getText().trim(),
                    txtAddress.getText().trim(),
                    cbMaritalStatus.getSelectedItem().toString(),
                    cbEducation.getSelectedItem().toString(),
                    txtSpecialization.getText().trim()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật nhân viên thành công");
        } else {
            EmployeeService.save(
                    empCode,
                    fullName,
                    dob,
                    cbGender.getSelectedItem().toString(),
                    txtNationality.getText().trim(),
                    txtCCCD.getText().trim(),
                    txtPassport.getText().trim(),
                    txtTaxCode.getText().trim(),
                    txtSocialInsuranceNo.getText().trim(),
                    txtPhone.getText().trim(),
                    txtEmail.getText().trim(),
                    txtAddress.getText().trim(),
                    cbMaritalStatus.getSelectedItem().toString(),
                    cbEducation.getSelectedItem().toString(),
                    txtSpecialization.getText().trim()
            );
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công");
        }

        parentForm.loadEmployeeList();
        dispose();
    }
}
