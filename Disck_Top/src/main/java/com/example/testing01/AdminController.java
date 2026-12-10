package com.example.testing01;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
public class AdminController {

    // ── En-tête ──
    @FXML private Label lblAdminInfo;

    // ── Onglet Trajets ──
    @FXML private TextField tfLieuDep, tfDest, tfDistance, tfDuree;
    @FXML private TableView<Trajet> tableTrajetsAdmin;
    @FXML private TableColumn<Trajet, Integer> colTrajId;
    @FXML private TableColumn<Trajet, String>  colTrajDep, colTrajDest, colTrajDuree;
    @FXML private TableColumn<Trajet, Double>  colTrajDist;
    @FXML private TableColumn<Trajet, Boolean> colTrajDispo;

    // ── Onglet Réservations ──
    @FXML private TableView<Reservation> tableReservationsAdmin;
    @FXML private TableColumn<Reservation, Integer> colResId, colResPlaces, colResEtu, colResTrajId;
    @FXML private TableColumn<Reservation, String>  colResDate, colResStatut, colResMoyen;
    @FXML private TableColumn<Reservation, Double>  colResMontant;

    // ── Onglet Étudiants ──
    @FXML private TableView<Etudiant> tableEtudiants;
    @FXML private TableColumn<Etudiant, Integer> colEtuId;
    @FXML private TableColumn<Etudiant, String>  colEtuNom, colEtuPrenom, colEtuEmail,
            colEtuTel, colEtuStatut;
    private Admin admin;

    @FXML
    public void initialize() {
        // Colonnes Trajets
        colTrajId   .setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getIdTraj()).asObject());
        colTrajDep  .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLieuDepart()));
        colTrajDest .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDestination()));
        colTrajDist .setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getDistanceKm()).asObject());
        colTrajDuree.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDureeEstimee() != null ? d.getValue().getDureeEstimee().toString() : ""));
        colTrajDispo.setCellValueFactory(d -> new SimpleBooleanProperty(d.getValue().isDisponi()).asObject());

        // Colonnes Réservations
        colResId     .setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getIdRes()).asObject());
        colResDate   .setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateHrRes() != null ? d.getValue().getDateHrRes().toString() : ""));
        colResPlaces .setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getNbPlaces()).asObject());
        colResStatut .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut()));
        colResMoyen  .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMoyenPaiem()));
        colResMontant.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getMontantTotal()).asObject());
        colResEtu    .setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getIdEtudiant()).asObject());
        colResTrajId .setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getIdTrajet()).asObject());

        // Colonnes Étudiants
        colEtuId    .setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getIdEtd()).asObject());
        colEtuNom   .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));
        colEtuPrenom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrenom()));
        colEtuEmail .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        colEtuTel   .setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelephone()));
        colEtuStatut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut()));
    }

    // Initialisation après login
    public void setAdmin(Admin admin) {
        this.admin = admin;
        lblAdminInfo.setText("Connecté : " + admin.getPrenom() + " "
                + admin.getNom() + " (" + admin.getService() + ")");
        rafraichirTrajets();
        rafraichirReservations();
        rafraichirEtudiants();
    }

    //Gestion des Trajets
    @FXML
    public void ajouterTrajet() {
        String lieuDep = tfLieuDep.getText().trim();
        String dest    = tfDest.getText().trim();

        if (lieuDep.isEmpty() || dest.isEmpty()
                || tfDistance.getText().isBlank() || tfDuree.getText().isBlank()) {
            showAlert("Remplissez tous les champs.");
            return;
        }

        try {
            double distance = Double.parseDouble(tfDistance.getText().trim());
            Time   duree    = Time.valueOf(tfDuree.getText().trim());

            String sql = "INSERT INTO trajet (lieu_dpr, destination, distance_km, duree_estimee, disponi) "
                    + "VALUES (?, ?, ?, ?, TRUE)";

            try (Connection conn = connection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, lieuDep);
                stmt.setString(2, dest);
                stmt.setDouble(3, distance);
                stmt.setTime(4, duree);
                stmt.executeUpdate();
            }
            tfLieuDep.clear(); tfDest.clear(); tfDistance.clear(); tfDuree.clear();
            rafraichirTrajets();
            showAlert("✅ Trajet ajouté !");

        } catch (NumberFormatException e) {
            showAlert("Distance invalide (nombre attendu).");
        } catch (IllegalArgumentException e) {
            showAlert("Format de durée invalide (HH:MM:SS attendu).");
        } catch (SQLException e) {
            showAlert("Erreur : " + e.getMessage());
        }
    }

    @FXML
    public void supprimerTrajet() {
        Trajet t = tableTrajetsAdmin.getSelectionModel().getSelectedItem();
        if (t == null) { showAlert("Sélectionnez un trajet."); return; }

        try (Connection conn = connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "DELETE FROM trajet WHERE id_traj = ?")) {
            stmt.setInt(1, t.getIdTraj());
            stmt.executeUpdate();
            rafraichirTrajets();
        } catch (SQLException e) {
            showAlert("Erreur : " + e.getMessage());
        }
    }

    //Gestion des Réservations
    @FXML public void validerReservation() { changerStatut("confirmee"); }
    @FXML public void refuserReservation()  { changerStatut("annulee");   }

    private void changerStatut(String statut) {
        Reservation r = tableReservationsAdmin.getSelectionModel().getSelectedItem();//se que je veux
        if (r == null) { showAlert("Sélectionnez une réservation."); return; }

        try (Connection conn = connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE reservation SET statut = ? WHERE id_res = ?")) {
            stmt.setString(1, statut);
            stmt.setInt(2, r.getIdRes());
            stmt.executeUpdate();
            rafraichirReservations();
        } catch (SQLException e) {
            showAlert("Erreur : " + e.getMessage());
        }
    }

    // Déconnexion
    @FXML
    public void seDeconnecter() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/com/example/testing01/hello-view.fxml"));
            Stage stage = (Stage) lblAdminInfo.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            showAlert("Erreur de navigation : " + e.getMessage());
        }
    }

    //Chargement des données
    private void rafraichirTrajets() {
        ObservableList<Trajet> liste = FXCollections.observableArrayList();//tab
        try (Connection conn = connection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM trajet")) {
            while (rs.next()) {
                Trajet t = new Trajet();
                t.setIdTraj(rs.getInt("id_traj"));
                t.setLieuDepart(rs.getString("lieu_dpr"));
                t.setDestination(rs.getString("destination"));
                t.setDistanceKm(rs.getDouble("distance_km"));
                t.setDureeEstimee(rs.getTime("duree_estimee"));
                t.setDisponi(rs.getBoolean("disponi"));
                liste.add(t);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        tableTrajetsAdmin.setItems(liste);
    }

    private void rafraichirReservations() {
        ObservableList<Reservation> liste = FXCollections.observableArrayList();
        try (Connection conn = connection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery(
                     "SELECT * FROM reservation WHERE statut = 'en_attente'")) {
            while (rs.next()) {
                Reservation r = new Reservation();
                r.setIdRes(rs.getInt("id_res"));
                r.setDateHrRes(rs.getTimestamp("date_hr_res").toLocalDateTime());
                r.setNbPlaces(rs.getInt("nb_places"));
                r.setStatut(rs.getString("statut"));
                r.setMoyenPaiem(rs.getString("moyen_paiem"));
                r.setMontantTotal(rs.getDouble("montant_total"));
                r.setIdEtudiant(rs.getInt("id_etd"));
                r.setIdTrajet(rs.getInt("id_traj"));
                liste.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        tableReservationsAdmin.setItems(liste);
    }

    private void rafraichirEtudiants() {
        ObservableList<Etudiant> liste = FXCollections.observableArrayList();
        try (Connection conn = connection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM etudiant")) {
            while (rs.next()) {
                Etudiant e = new Etudiant();
                e.setIdEtd(rs.getInt("id_etd"));
                e.setNom(rs.getString("nom_etd"));
                e.setPrenom(rs.getString("prenom_etd"));
                e.setEmail(rs.getString("email_etd"));
                e.setTelephone(rs.getString("telephone_etd"));
                e.setStatut(rs.getString("statut"));
                liste.add(e);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        tableEtudiants.setItems(liste);
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}