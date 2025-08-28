package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private List<Task> tasks;
    private List<TaskChangeListener> listeners;

    public TaskManager() {
        tasks = new ArrayList<>();
        listeners = new ArrayList<>();
        loadTasksFromDatabase();
    }

    private void loadTasksFromDatabase() {
        String sql = "SELECT * FROM tasks";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            tasks.clear();
            while (rs.next()) {
                Task task = new Task(
                        rs.getInt("id"),
                        rs.getString("description"),
                        rs.getBoolean("is_completed")
                );
                tasks.add(task);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addTask(String description) {
        String sql = "INSERT INTO tasks (description) VALUES (?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, description);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Task task = new Task(rs.getInt(1), description, false);
                    tasks.add(task);
                    notifyListeners();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void markTaskCompleted(int index) {
        if (index >= 0 && index < tasks.size()) {
            Task task = tasks.get(index);
            task.setCompleted(true);

            String sql = "UPDATE tasks SET is_completed = TRUE WHERE id = ?";
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, task.getId());
                pstmt.executeUpdate();
                notifyListeners();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public void deleteTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            Task task = tasks.get(index);

            String sql = "DELETE FROM tasks WHERE id = ?";
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, task.getId());
                pstmt.executeUpdate();
                tasks.remove(index);
                notifyListeners();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Task> getTasks() {
        return new ArrayList<>(tasks);
    }

    public void addTaskChangeListener(TaskChangeListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners() {
        for (TaskChangeListener listener : listeners) {
            listener.onTaskChanged();
        }
    }
}

// Observer interface
interface TaskChangeListener {
    void onTaskChanged();
}
