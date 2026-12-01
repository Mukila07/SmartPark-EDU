package model;

/**
 * User Entity Model for SmartPark EDU
 */
public class User {

    private int userId;
    private String name;
    private String registerNo;
    private String role; // Student, Faculty, Admin, Security
    private String department;
    private String phone;
    private String email;
    private String password;

    public User() {
    }

    public User(int userId, String name, String registerNo, String role, String department, String phone, String email, String password) {
        this.userId = userId;
        this.name = name;
        this.registerNo = registerNo;
        this.role = role;
        this.department = department;
        this.phone = phone;
        this.email = email;
        this.password = password;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegisterNo() {
        return registerNo;
    }

    public void setRegisterNo(String registerNo) {
        this.registerNo = registerNo;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
