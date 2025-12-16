package dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.TaskModel;

public class TaskDao {
    private Connection connection;

    public TaskDao(Connection connection) {
        this.connection = connection;
    }

    // Create a new task
    public TaskModel createNewTask(TaskModel taskModel) throws SQLException {
        String sql = "INSERT INTO task (task_id, title, description, due_time, desk_id, helper_desk_id, created_at, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, taskModel.getTaskId());
            stmt.setString(2, taskModel.getTitle());
            stmt.setString(3, taskModel.getDescription());
            stmt.setTimestamp(4, Timestamp.valueOf(taskModel.getDueTime()));
            stmt.setInt(5, taskModel.getDeskId());
            
            if(taskModel.getHelperDeskId() != null) {
                stmt.setInt(6, taskModel.getHelperDeskId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }
            
            stmt.setTimestamp(7, Timestamp.valueOf(taskModel.getCreatedAt()));
            stmt.setBoolean(8, taskModel.isStatus());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                return taskModel;
            }
        }

        return null;
    }

    // Get task by ID
    public TaskModel getTaskById(int taskId) {
        String sql = "SELECT * FROM task WHERE task_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    TaskModel taskModel = new TaskModel();
                    taskModel.setTaskId(rs.getInt("task_id")); 
                    taskModel.setTitle(rs.getString("title"));
                    taskModel.setDescription(rs.getString("description"));
                    taskModel.setDueTime(rs.getTimestamp("due_time").toLocalDateTime());
                    taskModel.setDeskId(rs.getInt("desk_id"));
                    taskModel.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime()); 
                    taskModel.setStatus(rs.getBoolean("status"));

                    int helperId = rs.getInt("helper_desk_id");
                    if (!rs.wasNull()) {
                        taskModel.setHelperDeskId(helperId);
                    }

                    return taskModel;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get all tasks assigned to a desk
    public List<TaskModel> getTasksByDeskId(int deskId) {
        List<TaskModel> tasks = new ArrayList<>();
        String sql = "SELECT * FROM task WHERE desk_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, deskId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    TaskModel task = new TaskModel();
                    
                    task.setTaskId(rs.getInt("task_id"));
                    task.setTitle(rs.getString("title"));
                    task.setDescription(rs.getString("description"));
                    task.setDueTime(rs.getTimestamp("due_time").toLocalDateTime());
                    task.setDeskId(rs.getInt("desk_id"));
                    task.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    task.setStatus(rs.getBoolean("status"));
                    int helperId = rs.getInt("helper_desk_id");
                    if (!rs.wasNull()) task.setHelperDeskId(helperId);

                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }
    
    // Update task
    public boolean updateTask(TaskModel task) throws SQLException {
        String sql = "UPDATE task SET title = ?, description = ?, due_time = ?, desk_id = ?, helper_desk_id = ?, status = ? WHERE task_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setTimestamp(3, Timestamp.valueOf(task.getDueTime()));
            stmt.setInt(4, task.getDeskId());
            
            if (task.getHelperDeskId() != null) {
                stmt.setInt(5, task.getHelperDeskId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }
            
            stmt.setBoolean(6, task.isStatus());
            stmt.setInt(7, task.getTaskId());
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }
    
    // Update task due time (for drag and drop)
    public boolean updateTaskDueTime(int taskId, LocalDateTime newDueTime) throws SQLException {
        String sql = "UPDATE task SET due_time = ? WHERE task_id = ?";
        System.out.println("DEBUG TaskDao: Executing UPDATE for task_id=" + taskId + " with due_time=" + newDueTime);
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(newDueTime));
            stmt.setInt(2, taskId);
            int rows = stmt.executeUpdate();
            System.out.println("DEBUG TaskDao: UPDATE affected " + rows + " rows, autoCommit=" + connection.getAutoCommit());
            return rows > 0;
        }
    }

    // Delete task by ID
    public boolean deleteTask(int taskId) throws SQLException {
        String sql = "DELETE FROM task WHERE task_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }
    
    public boolean updateTaskStatus(int taskId, boolean status) throws SQLException {
        String sql = "UPDATE task SET status = ? WHERE task_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, status);
            stmt.setInt(2, taskId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        }
    }
}
