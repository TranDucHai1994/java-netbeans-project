package com.mycompany.oop_employeemanagement;

import com.mycompany.employeemanagement.ui.EmployeeListForm;

public class MainApp {

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            EmployeeListForm form = new EmployeeListForm();
            form.setLocationRelativeTo(null);
            form.setVisible(true);
        });
    }
}
