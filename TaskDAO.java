package com.todo.app;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    // Add a connection method (replace with your DB credentials)
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/todo_app",
                "root",
                "joshua"
        );
    }

    public void addTask(Task task) throws SQLException {
        String sql = "INSERT INTO tasks (title, description, is_done) VALUES (?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, task.getTitle());
            pst.setString(2, task.getDescription());
            pst.setInt(3, task.isDone() ? 1 : 0);
            pst.executeUpdate();
        }
    }

    public List<Task> getAllTasks() throws SQLException {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT id, title, description, is_done FROM tasks";

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Task t = new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getInt("is_done") == 1
                );
                list.add(t);
            }
        }
        return list;
    }

    public void updateTaskStatus(int id, boolean done) throws SQLException {
        String sql = "UPDATE tasks SET is_done = ? WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, done ? 1 : 0);
            pst.setInt(2, id);
            pst.executeUpdate();
        }
    }

    public void deleteTask(int id) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }
}
