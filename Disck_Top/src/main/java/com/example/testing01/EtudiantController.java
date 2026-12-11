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
import java.time.LocalDateTime;

public class EtudiantController {

    @FXML private Label welcomeLabel;

    // Onglet Trajets
    @FXML private RadioButton rbAller, rbRetour;
    @FXML private ComboBox<String>  cmbZone, cmbPaiement;
    @FXML private TableView<Trajet> tableTrajets;
    @FXML private TableColumn<Trajet, Integer> colTrajId;
    @FXML private TableColumn<Trajet, String>  colTrajDep, colTrajDest, colTrajDuree;
    @FXML private TableColumn<Trajet, Double>  colTrajDist;
    @FXML private TableColumn<Trajet, Boolean> colTrajDispo;
    @FXML private Spinner<Integer> spinnerPlaces;

    //nglet Mes réservations
    @FXML private TableView<Reservation> tableMesReservations;
    @FXML private TableColumn<Reservation, Integer> colResId, colResPlaces, colResTraj;
    @FXML private TableColumn<Reservation, String>  colResDate, colResStatut, colResMoyen;
    @FXML private TableColumn<Reservation, Double>  colResMontant;

    // Onglet Profil
    @FXML private TextField tfProfilNom, tfProfilPrenom, tfProfilEmail,
            tfProfilTel, tfProfilAdresse, tfProfilFilier;
    @FXML private Label lblProfilStatut;

    private Etudiant etudiant;

    private static final String   EHEI  = "EHEI Oujda";
    private static final String[] ZONES = {
            "Hay Andalous", "Hay Al Qods", "Hay Salam", "Centre Ville",
            "Hay Lazaret",  "Hay Nassim",  "Hay El Wafa", "Gare Routière"
    };

    @FXML
    public void initialize() {
        cmbPaiement.getItems().addAll("especes", "carte", "virement");
        cmbPaiement.setValue("especes");
        cmbZone.getItems().addAll(ZONES);

        ToggleGroup tg = new ToggleGroup();
        rbAller.setToggleGroup(tg);
        rbRetour.setToggleGroup(tg);
        rbAller.setSelected(true);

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
        colResTraj   .setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getIdTrajet()).asObject());
    }

    // Initialisation après login
    public void setEtudiant(Etudiant e) {
        this.etudiant = e;
        welcomeLabel.setText("Bienvenue, " + e.getPrenom() + " " + e.getNom());
        tfProfilNom    .setText(e.getNom());
        tfProfilPrenom .setText(e.getPrenom());
        tfProfilEmail  .setText(e.getEmail());
        tfProfilTel    .setText(e.getTelephone());
        tfProfilAdresse.setText(e.getAdresse() != null ? e.getAdresse() : "");
        tfProfilFilier .setText(e.getFilier()  != null ? e.getFilier()  : "");
        lblProfilStatut.setText(e.getStatut());
        chargerMesReservations();
    }

    //Trajets
    @FXML
    public void changerTypeTrajet() {
        tableTrajets.getItems().clear();
        cmbZone.setValue(null);
    }

    @FXML
    public void rechercherTrajets() {
        String zone = cmbZone.getValue();
        if (zone == null || zone.isEmpty()) {
            showAlert("Veuillez sélectionner votre zone.");
            return;
        }

        String sql = "SELECT * FROM trajet WHERE lieu_dpr = ? AND destination = ? AND disponi = TRUE";
        ObservableList<Trajet> liste = FXCollections.observableArrayList();

        try (Connection conn = connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            boolean estAller = rbAller.isSelected();
            stmt.setString(1, estAller ? zone : EHEI);
            stmt.setString(2, estAller ? EHEI : zone);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) liste.add(buildTrajet(rs));
            }
            tableTrajets.setItems(liste);
            if (liste.isEmpty()) showAlert("Aucun trajet disponible pour cette sélection.");

        } catch (SQLException e) {
            showAlert("Erreur : " + e.getMessage());
        }
    }

    //Réservation
    @FXML
    public void reserverTrajet() {
        Trajet selected = tableTrajets.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Veuillez sélectionner un trajet.");
            return;
        }

        String sql = "INSERT INTO reservation "
                + "(date_hr_res, nb_places, statut, moyen_paiem, montant_total, id_etd, id_traj) "
                + "VALUES (?, ?, 'en_attente', 'especes', 0, ?, ?)";

        try (Connection conn = connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, spinnerPlaces.getValue());
            stmt.setInt(3, etudiant.getIdEtd());
            stmt.setInt(4, selected.getIdTraj());
            stmt.executeUpdate();

            chargerMesReservations();
            showAlert("✅ Réservation effectuée avec succès !");

        } catch (SQLException e) {
            showAlert("Erreur : " + e.getMessage());
        }
    }

    //Profil
    @FXML
    public void sauvegarderProfil() {
        String sql = "UPDATE etudiant SET nom_etd=?, prenom_etd=?, email_etd=?, "
                + "telephone_etd=?, adresse=?, filier=? WHERE id_etd=?";

        try (Connection conn = connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, tfProfilNom.getText().trim());
            stmt.setString(2, tfProfilPrenom.getText().trim());
            stmt.setString(3, tfProfilEmail.getText().trim());
            stmt.setString(4, tfProfilTel.getText().trim());
            stmt.setString(5, tfProfilAdresse.getText().trim());
            stmt.setString(6, tfProfilFilier.getText().trim());
            stmt.setInt(7, etudiant.getIdEtd());
            stmt.executeUpdate();

            // Mise à jour de l'objet en mémoire
            etudiant.setNom(tfProfilNom.getText().trim());
            etudiant.setPrenom(tfProfilPrenom.getText().trim());
            etudiant.setEmail(tfProfilEmail.getText().trim());
            etudiant.setTelephone(tfProfilTel.getText().trim());
            etudiant.setAdresse(tfProfilAdresse.getText().trim());
            etudiant.setFilier(tfProfilFilier.getText().trim());

            welcomeLabel.setText("Bienvenue, " + etudiant.getPrenom() + " " + etudiant.getNom());
            showAlert("✅ Profil sauvegardé !");

        } catch (SQLException e) {
            showAlert("Erreur : " + e.getMessage());
        }
    }

    //Déconnexion
    @FXML
    public void seDeconnecter() {
        naviguerVers("/com/example/testing01/hello-view.fxml",
                (Stage) welcomeLabel.getScene().getWindow());
    }

    // Méthodes privées
    private void chargerMesReservations() {
        ObservableList<Reservation> liste = FXCollections.observableArrayList();
        String sql = "SELECT * FROM reservation WHERE id_etd = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, etudiant.getIdEtd());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) liste.add(buildReservation(rs));
            }
            tableMesReservations.setItems(liste);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //Construit un Trajet depuis un ResultSet.
    private Trajet buildTrajet(ResultSet rs) throws SQLException {
        Trajet t = new Trajet();
        t.setIdTraj(rs.getInt("id_traj"));
        t.setLieuDepart(rs.getString("lieu_dpr"));
        t.setDestination(rs.getString("destination"));
        t.setDistanceKm(rs.getDouble("distance_km"));
        t.setDureeEstimee(rs.getTime("duree_estimee"));
        t.setDisponi(rs.getBoolean("disponi"));
        return t;
    }

    //Construit une Reservation depuis un ResultSet.
    private Reservation buildReservation(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setIdRes(rs.getInt("id_res"));
        r.setDateHrRes(rs.getTimestamp("date_hr_res").toLocalDateTime());
        r.setNbPlaces(rs.getInt("nb_places"));
        r.setStatut(rs.getString("statut"));
        r.setMoyenPaiem(rs.getString("moyen_paiem"));
        r.setMontantTotal(rs.getDouble("montant_total"));
        r.setIdEtudiant(rs.getInt("id_etd"));
        r.setIdTrajet(rs.getInt("id_traj"));
        return r;
    }

    //Charge une vue FXML dans la fenêtre donnée.
    private void naviguerVers(String fxmlPath, Stage stage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            showAlert("Erreur de navigation : " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}