package com.mycompany.employeemanagement.model;

/**
 * Lớp Employee dùng để mô tả thông tin nhân viên.
 * Đây là lớp model, chỉ chứa dữ liệu và các phương thức getter/setter.
 * Không xử lý nghiệp vụ và không làm việc trực tiếp với file.
 */
public class Employee {

    // Mã nhân viên nội bộ do hệ thống tự sinh (khóa hệ thống)
    private int empId;

    // Mã nhân viên do người dùng nhập (dùng để phân biệt ngoài nghiệp vụ)
    private String empCode;

    // Họ và tên nhân viên (bắt buộc, không kiểm tra trùng)
    private String fullName;

    // Ngày sinh (yyyy-MM-dd)
    private String dob;

    // Giới tính (Nam / Nữ)
    private String gender;

    // Quốc tịch (nullable)
    private String nationality;

    // Căn cước công dân (12 chữ số, nullable, kiểm tra trùng ở service)
    private String cccd;

    // Passport (nullable)
    private String passport;

    // Mã số thuế cá nhân (nullable)
    private String taxCode;

    // Số BHXH (nullable)
    private String socialInsuranceNo;

    // Số điện thoại (bắt buộc)
    private String phone;

    // Email (nullable)
    private String email;

    // Địa chỉ (nullable)
    private String address;

    // Tình trạng hôn nhân (Độc thân / Đã kết hôn / Ly hôn)
    private String maritalStatus;

    // Trình độ (THPT / Đại học / Sau đại học)
    private String educationLevel;

    // Chuyên môn (nullable)
    private String specialization;

    /**
     * Constructor dùng khi tạo mới một nhân viên
     */
    public Employee(int empId, String empCode, String fullName,
                    String dob, String gender, String nationality,
                    String cccd, String passport,
                    String taxCode, String socialInsuranceNo,
                    String phone, String email, String address,
                    String maritalStatus, String educationLevel,
                    String specialization) {
        this.empId = empId;
        this.empCode = empCode;
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.nationality = nationality;
        this.cccd = cccd;
        this.passport = passport;
        this.taxCode = taxCode;
        this.socialInsuranceNo = socialInsuranceNo;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.maritalStatus = maritalStatus;
        this.educationLevel = educationLevel;
        this.specialization = specialization;
    }

    // Getter
    public int getEmpId() { return empId; }
    public String getEmpCode() { return empCode; }
    public String getFullName() { return fullName; }
    public String getDob() { return dob; }
    public String getGender() { return gender; }
    public String getNationality() { return nationality; }
    public String getCccd() { return cccd; }
    public String getPassport() { return passport; }
    public String getTaxCode() { return taxCode; }
    public String getSocialInsuranceNo() { return socialInsuranceNo; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getMaritalStatus() { return maritalStatus; }
    public String getEducationLevel() { return educationLevel; }
    public String getSpecialization() { return specialization; }

    // Setter
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setDob(String dob) { this.dob = dob; }
    public void setGender(String gender) { this.gender = gender; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public void setCccd(String cccd) { this.cccd = cccd; }
    public void setPassport(String passport) { this.passport = passport; }
    public void setTaxCode(String taxCode) { this.taxCode = taxCode; }
    public void setSocialInsuranceNo(String socialInsuranceNo) { this.socialInsuranceNo = socialInsuranceNo; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
    public void setMaritalStatus(String maritalStatus) { this.maritalStatus = maritalStatus; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    /**
     * Chuyển đối tượng Employee thành một dòng chuỗi
     * để lưu xuống file employees.txt
     * Các trường được phân tách bằng dấu |
     */
    public String toLine() {
        return empId + "|" + empCode + "|" + fullName + "|" +
               dob + "|" + gender + "|" +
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
    }
}