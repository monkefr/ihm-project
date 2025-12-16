package dao;

import model.DepartmentModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDao {
    private Connection connection;

    public DepartmentDao(Connection connection) {
        this.connection = connection;
    }

    // Add a new department
    public DepartmentModel createDepartment(DepartmentModel department) throws SQLException {
        String sql = "INSERT INTO department (name) VALUES (?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, department.getName());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        department.setDepartmentId(generatedKeys.getInt(1));
                        return department;
                    }
                }
            }
        }

        return null;
    }

    // Get department by ID
    public DepartmentModel getDepartmentById(int departmentId) throws SQLException {
        String sql = "SELECT * FROM department WHERE department_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, departmentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    DepartmentModel department = new DepartmentModel();
                    department.setDepartmentId(rs.getInt("department_id"));
                    department.setName(rs.getString("name"));
                    return department;
                }
            }
        }

        return null;
    }

    // Get all departments
    public List<DepartmentModel> getAllDepartments() throws SQLException {
        List<DepartmentModel> departments = new ArrayList<>();
        String sql = "SELECT * FROM department";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                DepartmentModel department = new DepartmentModel();
                department.setDepartmentId(rs.getInt("department_id"));
                department.setName(rs.getString("name"));
                departments.add(department);
            }
        }

        return departments;
    }

    // Update department
    public boolean updateDepartment(DepartmentModel department) throws SQLException {
        String sql = "UPDATE department SET name = ? WHERE department_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, department.getName());
            stmt.setInt(2, department.getDepartmentId());
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    
    public boolean deleteDepartment(int departmentId) throws SQLException {
        String sql = "DELETE FROM department WHERE department_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, departmentId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }
}
