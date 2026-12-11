package com.example.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Все SQL-операции находятся в этом классе. */
public class TaskDatabase implements AutoCloseable {
    private final Connection connection;

    public TaskDatabase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:tasks.db");
        createTableIfNeeded();
    }

    private void createTableIfNeeded() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, completed INTEGER NOT NULL DEFAULT 0)";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void addTask(Task task) throws SQLException {
        String sql = "INSERT INTO tasks(name, completed) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, task.getName());
            ps.setInt(2, task.isCompleted() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public List<Task> getAllTasks() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT id, name, completed FROM tasks ORDER BY id";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tasks.add(new Task(rs.getInt("id"), rs.getString("name"), rs.getInt("completed") == 1));
            }
        }
        return tasks;
    }

    public void updateTask(Task task) throws SQLException {
        String sql = "UPDATE tasks SET name = ?, completed = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, task.getName());
            ps.setInt(2, task.isCompleted() ? 1 : 0);
            ps.setInt(3, task.getId());
            ps.executeUpdate();
        }
    }

    public void deleteTask(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM tasks WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) connection.close();
    }
}
