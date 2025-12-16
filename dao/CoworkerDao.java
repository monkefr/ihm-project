package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.CoworkerModel;

public class CoworkerDao {
    private Connection connection;

    public CoworkerDao(Connection connection){
        this.connection = connection;
    }

    //add a new coworker (register)
    public void register(CoworkerModel coworker) throws SQLException{
        String sql = "insert into coworker (name, last_name, email, password, role, department_id ) values (?,?,?,?,?,?)";
        
        // Debug output
        System.out.println("=== DAO Register Debug ===");
        System.out.println("SQL: " + sql);
        System.out.println("Name: " + coworker.getName());
        System.out.println("Email: " + coworker.getEmail());
        System.out.println("Role: " + coworker.getRole());
        System.out.println("Dept ID: " + coworker.getDepartmentId());
        System.out.println("========================");
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, coworker.getName());
            stmt.setString(2, coworker.getLastName());
            stmt.setString(3, coworker.getEmail());
            stmt.setString(4, coworker.getPassword());
            stmt.setString(5, coworker.getRole());
            stmt.setInt(6, coworker.getDepartmentId());
            
            System.out.println("Prepared statement parameters set. Executing...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("Rows affected: " + rowsAffected);
            System.out.println("Registration completed successfully");
        } catch (SQLException e) {
            System.err.println("SQL Exception during registration: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public boolean login(CoworkerModel coworker) throws SQLException{
        String sql = "select * from coworker where email = ? and password = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, coworker.getEmail());
            stmt.setString(2, coworker.getPassword());
            try(ResultSet rs = stmt.executeQuery()){
                //if pointer moves to another row of db then its true
                return rs.next();
            }
        }
    }

    public CoworkerModel getCoworkerBy(String field, Object value) throws SQLException {
        String sql = "SELECT * FROM coworker WHERE " + field + " = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, value);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    CoworkerModel coworker = new CoworkerModel();
                    coworker.setCoworkerId(rs.getInt("coworker_id"));
                    coworker.setName(rs.getString("name"));
                    coworker.setLastName(rs.getString("last_name"));
                    coworker.setEmail(rs.getString("email"));
                    coworker.setPassword(rs.getString("password")); // optional: hide in logs
                    coworker.setRole(rs.getString("role"));
                    coworker.setTaskId(rs.getInt("task_id"));
                    coworker.setDepartmentId(rs.getInt("department_id"));
                    return coworker;
                }
            }
        }
        return null;
    }


    public void assignTask(int coworkerId, int taskId) throws SQLException {
        String sql = "UPDATE coworker SET task_id = ? WHERE coworker_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            stmt.setInt(2, coworkerId);
            stmt.executeUpdate();
        }
    }

    public List<CoworkerModel> getAllCoworkers() throws SQLException{
        List <CoworkerModel> coworkers = new ArrayList<>();
        String sql = "select * from coworker";
        try(PreparedStatement stmt = connection.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery()
        ){
            while(rs.next()){
                CoworkerModel coworker = new CoworkerModel();
                coworker.setCoworkerId(rs.getInt("coworker_id"));
                coworker.setName(rs.getString("name"));
                coworker.setLastName(rs.getString("last_name"));
                coworker.setEmail(rs.getString("email"));
                coworker.setPassword(rs.getString("password"));
                coworker.setDepartmentId(rs.getInt("department_id"));
                coworker.setTaskId(rs.getInt("task_id"));
                coworker.setRole(rs.getString("role"));
                coworkers.add(coworker);
            }
            return coworkers;
        } 
    }

    public boolean deleteCoworker(int coworkerId) throws SQLException {
        String sql = "DELETE FROM coworker WHERE coworker_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, coworkerId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }

    
    
}



