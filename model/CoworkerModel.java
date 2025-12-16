package model;

public class CoworkerModel {
    private int coworkerId;
    private String name;
    private String lastName;
    private String email;
    private String password;

    private String role; // determines permissions (admin, manager, junior, etc....)

    private int taskId;        // 0 or -1 = no task assigned
    private int departmentId;

    public CoworkerModel() {
        this.taskId = -1; // no task assigned by default
    }

    public CoworkerModel(int coworkerId, String name, String lastName, String email,
                         String password, String role, int taskId, int departmentId) {

        this.coworkerId = coworkerId;
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.taskId = taskId;
        this.departmentId = departmentId;
    }

    public int getCoworkerId() {
        return coworkerId;
    }

    public void setCoworkerId(int coworkerId) {
        this.coworkerId = coworkerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    @Override
    public String toString() {
        return "CoworkerModel{" +
                "coworkerId=" + coworkerId +
                ", name='" + name + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", taskId=" + taskId +
                ", departmentId=" + departmentId +
                '}';
    }
}
