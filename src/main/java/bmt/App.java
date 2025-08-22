package bmt;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class App extends Application {
    private Connection connect() {
        try {
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/your_db", "root", "blueelement1");
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void start(Stage stage) {
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        Button loginButton = new Button("Login");
        Label resultLabel = new Label();

        loginButton.setOnAction(event -> {
            String user = usernameField.getText();
            String pass = passwordField.getText();
            if (authenticate(user, pass)) {
                resultLabel.setText("Login successful!");
                openTaskManagerWindow();
            } else {
                resultLabel.setText("Invalid credentials.");
            }
        });
        VBox root = new VBox(10, usernameField, passwordField, loginButton, resultLabel);
        stage.setScene(new Scene(root, 300, 200));
        stage.setTitle("Login Page");
        stage.show();
    }



    // Opens a new window with a simple task management system
    private void openTaskManagerWindow() {
        Stage taskStage = new Stage();
        taskStage.setTitle("Task Manager");

        ListView<String> taskList = new ListView<>();
        TextField taskInput = new TextField();
        Button addButton = new Button("Add Task");
        Button removeButton = new Button("Remove Selected");

        addButton.setOnAction(addEvent -> {
            String task = taskInput.getText();
            if (!task.isEmpty()) {
                taskList.getItems().add(task);
                taskInput.clear();
            }
        });

        removeButton.setOnAction(removeEvent -> {
            int selectedIdx = taskList.getSelectionModel().getSelectedIndex();
            if (selectedIdx != -1) {
                taskList.getItems().remove(selectedIdx);
            }
        });

        VBox taskRoot = new VBox(10, taskList, taskInput, addButton, removeButton);
        taskRoot.setPrefSize(400, 300);
        taskStage.setScene(new Scene(taskRoot));
        taskStage.show();
    }

    private boolean authenticate(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
