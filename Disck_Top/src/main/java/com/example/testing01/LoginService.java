package com.example.testing01;

import java.sql.*;

public class LoginService {

    public static Object authenticate(String email, String password, String role)
            throws SQLException {

        String sql;

        if (role.equalsIgnoreCase("Étudiant")) {
            sql = "SELECT * FROM etudiant WHERE email_etd = ? AND mp_etd = ?";
        } else {
            sql = "SELECT * FROM admin_sys WHERE email_adm = ? AND mp_adm = ?";
        }

        try (Connection conn = connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                if (role.equalsIgnoreCase("Étudiant")) {
                    return buildEtudiant(rs);
                } else {
                    return buildAdmin(rs);
                }
            }
        }
    }

    // Étudiant
    private static Etudiant buildEtudiant(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();

        e.setIdEtd(rs.getInt("id_etd"));
        e.setNom(rs.getString("nom_etd"));
        e.setPrenom(rs.getString("prenom_etd"));
        e.setEmail(rs.getString("email_etd"));
        e.setTelephone(rs.getString("telephone_etd"));
        e.setAdresse(rs.getString("adress_etd"));
        e.setStatut(rs.getString("statut"));

        return e;
    }

    // Admin
    private static Admin buildAdmin(ResultSet rs) throws SQLException {
        Admin a = new Admin();

        a.setIdAdm(rs.getInt("id_adm"));
        a.setNom(rs.getString("nom_adm"));
        a.setPrenom(rs.getString("prenom_adm"));
        a.setEmail(rs.getString("email_adm"));
        a.setService(rs.getString("service"));

        return a;
    }
}