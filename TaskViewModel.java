package com.example.vm;

import com.example.model.Task;
import com.example.model.TaskDatabase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.SQLException;

/** Посредник между интерфейсом и базой данных. */
public class TaskViewModel implements AutoCloseable {
    private final TaskDatabase database;
    private final ObservableList<Task> tasks = FXCollections.observableArrayList();

    public TaskViewModel() throws SQLException {
        database = new TaskDatabase();
        loadTasks();
    }
    public ObservableList<Task> getTasks() { return tasks; }

    public void addTask(String name) throws SQLException {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty()) throw new IllegalArgumentException("Введите название задачи.");
        database.addTask(new Task(0, cleanName, false));
        loadTasks();
    }
    public void deleteTask(Task task) throws SQLException {
        if (task == null) throw new IllegalArgumentException("Сначала выберите задачу.");
        database.deleteTask(task.getId());
        loadTasks();
    }
    public void toggleTaskCompletion(Task task) throws SQLException {
        if (task == null) return;
        task.setCompleted(!task.isCompleted());
        database.updateTask(task);
        loadTasks();
    }
    private void loadTasks() throws SQLException { tasks.setAll(database.getAllTasks()); }
    @Override public void close() throws SQLException { database.close(); }
}
