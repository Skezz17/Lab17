package com.example.view;

import com.example.model.Task;
import com.example.vm.TaskViewModel;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import java.sql.SQLException;

/** Представление: интерфейс без SQL-запросов. */
public class TodoView {
    private final TaskViewModel viewModel;
    private final ListView<Task> taskList = new ListView<>();
    private final TextField taskNameField = new TextField();
    private final ComboBox<String> filterBox = new ComboBox<>();
    private final Label messageLabel = new Label("Нажмите на задачу, чтобы изменить статус.");
    private FilteredList<Task> filteredTasks;

    public TodoView(TaskViewModel viewModel) { this.viewModel = viewModel; }

    public Scene createScene() {
        filteredTasks = new FilteredList<>(viewModel.getTasks(), task -> true);
        taskList.setItems(filteredTasks);
        taskList.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                // Очищаем текст и стиль пустых переиспользуемых ячеек.
                setText(null);
                setStyle("");
                setTextFill(Color.BLACK);
                if (empty || task == null) return;
                String status = task.isCompleted() ? "✓ Выполнено" : "✗ Не выполнено";
                setText(task.getName() + "   —   " + status);
                setTextFill(task.isCompleted() ? Color.DARKGREEN : Color.FIREBRICK);
                setStyle(task.isCompleted()
                        ? "-fx-background-color: #e4f6e8; -fx-padding: 10;"
                        : "-fx-background-color: #fde9e7; -fx-padding: 10;");
            }
        });

        filterBox.getItems().addAll("Все", "Выполненные", "Невыполненные");
        filterBox.setValue("Все");
        filterBox.setOnAction(event -> applyFilter());

        taskList.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1) {
                Task selected = taskList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    runDatabaseAction(() -> viewModel.toggleTaskCompletion(selected));
                    taskList.refresh();
                }
            }
        });

        taskNameField.setPromptText("Название новой задачи");
        taskNameField.setOnAction(event -> addTask());
        Button addButton = new Button("Добавить");
        addButton.setOnAction(event -> addTask());
        Button deleteButton = new Button("Удалить выбранную");
        deleteButton.setOnAction(event -> {
            Task selected = taskList.getSelectionModel().getSelectedItem();
            runDatabaseAction(() -> viewModel.deleteTask(selected));
        });

        HBox inputRow = new HBox(8, taskNameField, addButton);
        inputRow.setAlignment(Pos.CENTER);
        HBox filterRow = new HBox(10, new Label("Показать:"), filterBox, deleteButton);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Список задач");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        messageLabel.setStyle("-fx-text-fill: #555555;");

        VBox root = new VBox(12, title, inputRow, filterRow, taskList, messageLabel);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f5f7fa;");
        VBox.setVgrow(taskList, javafx.scene.layout.Priority.ALWAYS);
        return new Scene(root, 620, 460);
    }

    private void applyFilter() {
        String selected = filterBox.getValue();
        filteredTasks.setPredicate(task -> {
            if (selected == null || selected.equals("Все")) return true;
            if (selected.equals("Выполненные")) return task.isCompleted();
            return !task.isCompleted();
        });
    }

    private void addTask() {
        try {
            viewModel.addTask(taskNameField.getText());
            taskNameField.clear();
            messageLabel.setText("Задача добавлена.");
        } catch (IllegalArgumentException ex) {
            messageLabel.setText(ex.getMessage());
        } catch (SQLException ex) { showError(ex); }
    }

    private void runDatabaseAction(SqlAction action) {
        try {
            action.run();
            messageLabel.setText("Изменения сохранены.");
        } catch (IllegalArgumentException ex) {
            messageLabel.setText(ex.getMessage());
        } catch (SQLException ex) { showError(ex); }
    }

    private void showError(Exception ex) {
        messageLabel.setText("Ошибка: " + ex.getMessage());
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Не удалось выполнить операцию");
        alert.setContentText(ex.getMessage());
        alert.showAndWait();
    }

    @FunctionalInterface private interface SqlAction { void run() throws SQLException; }
}
