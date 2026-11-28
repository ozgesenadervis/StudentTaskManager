package com.student.dao;

import com.student.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class TaskDAO {

    public boolean addTask(String title, String description,
            String deadline, String priority) {
        String sql = "INSERT INTO tasks "
                + "(title, description, deadline, priority) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setString(2, description);
            statement.setDate(3, java.sql.Date.valueOf(deadline));
            statement.setString(4, priority);
            int result = statement.executeUpdate();
            return result > 0;
        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }

    public java.util.List<java.util.Map<String, String>> getAllTasks() {
        java.util.List<java.util.Map<String, String>> tasks
                = new java.util.ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection(); java.sql.PreparedStatement statement
                = connection.prepareStatement(sql); java.sql.ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                java.util.Map<String, String> task
                        = new java.util.HashMap<>();
                task.put("id", String.valueOf(result.getInt("id")));
                task.put("title", result.getString("title"));
                task.put("description", result.getString("description"));
                task.put("deadline", String.valueOf(result.getDate("deadline")));
                task.put("status", result.getString("status"));
                task.put("priority", result.getString("priority"));
                tasks.add(task);
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public boolean deleteTask(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int result = statement.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateTaskStatus(int id, String status) {
        String sql = "UPDATE tasks SET status = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, id);
            int result = statement.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countTasksByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE status = ?";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            try (java.sql.ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countAllTasks() {
        String sql = "SELECT COUNT(*) FROM tasks";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); java.sql.ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return result.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public java.util.List<java.util.Map<String, String>> searchTasks(String keyword) {
        java.util.List<java.util.Map<String, String>> tasks
                = new java.util.ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE title LIKE ? ORDER BY created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword + "%");
            try (java.sql.ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    java.util.Map<String, String> task
                            = new java.util.HashMap<>();
                    task.put("id", String.valueOf(result.getInt("id")));
                    task.put("title", result.getString("title"));
                    task.put("description", result.getString("description"));
                    task.put("deadline", String.valueOf(result.getDate("deadline")));
                    task.put("status", result.getString("status"));
                    task.put("priority", result.getString("priority"));
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public List<Map<String, String>> filterTasks(
            String keyword, String status, String priority) {

        List<Map<String, String>> tasks = new java.util.ArrayList<>();
        String sql = "SELECT * FROM tasks "
                + "WHERE title LIKE ? "
                + "AND (? = 'All' OR status = ?) "
                + "AND (? = 'All' OR priority = ?) "
                + "ORDER BY deadline IS NULL, deadline ASC";

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword + "%");
            statement.setString(2, status);
            statement.setString(3, status);
            statement.setString(4, priority);
            statement.setString(5, priority);
            try (java.sql.ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, String> task = new java.util.HashMap<>();
                    task.put("id", String.valueOf(result.getInt("id")));
                    task.put("title", result.getString("title"));
                    task.put("description", result.getString("description"));
                    task.put("deadline", String.valueOf(result.getDate("deadline")));
                    task.put("status", result.getString("status"));
                    task.put("priority", result.getString("priority"));
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tasks;
    }

}
