package com.example.testing01;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class HelloController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleCombo;

    @FXML
    public void initialize() {
        roleCombo.getItems().addAll(
                "Étudiant",
                "Administrateur"
        );
        roleCombo.setValue("Étudiant");
    }

    @FXML
    public void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String role = roleCombo.getValue();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Champs vides",
                    "Veuillez remplir tous les champs."
            );
            return;
        }

        try {
            Object user = LoginService.authenticate(email, password, role);

            if (user == null) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Échec",
                        "Email ou mot de passe incorrect."
                );
                return;
            }

            ouvrirVue(role, user);

        } catch (Exception e) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Erreur technique",
                    e.getMessage()
            );
        }
    }

    private void ouvrirVue(String role, Object user) throws Exception {
        String fxml;

        if (role.equals("Étudiant")) {
            fxml = "Etudiant.fxml";
        } else {
            fxml = "Admin.fxml";
        }

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/testing01/" + fxml)
        );

        Parent root = loader.load();

        if (role.equals("Étudiant")) {
            ((EtudiantController) loader.getController())
                    .setEtudiant((Etudiant) user);
        } else {
            ((AdminController) loader.getController())
                    .setAdmin((Admin) user);
        }

        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}