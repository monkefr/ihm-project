package model;

public class DepartmentModel {
    private int departmentId;
    private String name;

    public DepartmentModel() {}

    public DepartmentModel(int departmentId, String name) {
        this.departmentId = departmentId;
        this.name = name;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            System.out.println("Department name cannot be empty.");
            return;
        }
        this.name = name;
    }

    @Override
    public String toString() {
        return "DepartmentModel{" +
                "departmentId=" + departmentId +
                ", name='" + name + '\'' +
                '}';
    }
}
