package com.example;

import com.example.view.TodoView;
import com.example.vm.TaskViewModel;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.sql.SQLException;

public class App extends Application {
    private TaskViewModel viewModel;

    @Override public void start(Stage primaryStage) {
        try {
            viewModel = new TaskViewModel();
            TodoView todoView = new TodoView(viewModel);
            Scene scene = todoView.createScene();
            primaryStage.setTitle("Todo List — Лабораторная работа №17");
            primaryStage.setScene(scene);
            primaryStage.show();
            primaryStage.setOnCloseRequest(event -> {
                try { viewModel.close(); }
                catch (SQLException ex) { ex.printStackTrace(); }
            });
        } catch (SQLException ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Не удалось открыть базу данных: " + ex.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) { launch(args); }
}
