package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.Locataire;
import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UtilisateurDAO {

    public void ajouter(Utilisateur utilisateur) throws SQLException {

        String sql = """
                INSERT INTO utilisateur
                    (nom, email, mot_de_passe_hash, role)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement statement = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, utilisateur.getNom());
            statement.setString(2, utilisateur.getEmail());
            statement.setString(3, utilisateur.getMotDePasseHash());
            statement.setString(4, utilisateur.getRole().name());

            statement.executeUpdate();

            try (ResultSet resultat = statement.getGeneratedKeys()) {
                if (resultat.next()) {
                    utilisateur.setId(resultat.getLong(1));
                }
            }
        }
    }

    public Utilisateur trouverParEmail(String email) throws SQLException {

        String sql = """
                SELECT id, nom, email, mot_de_passe_hash, role
                FROM utilisateur
                WHERE email = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement statement =
                     connexion.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultat = statement.executeQuery()) {

                if (resultat.next()) {
                    return convertirEnUtilisateur(resultat);
                }
            }
        }

        return null;
    }

    private Utilisateur convertirEnUtilisateur(ResultSet resultat)
            throws SQLException {

        Role role = Role.valueOf(resultat.getString("role"));

        Utilisateur utilisateur;

        if (role == Role.LOCATAIRE) {
            utilisateur = new Locataire();
        } else {
            utilisateur = new Proprietaire();
        }

        utilisateur.setId(resultat.getLong("id"));
        utilisateur.setNom(resultat.getString("nom"));
        utilisateur.setEmail(resultat.getString("email"));
        utilisateur.setMotDePasseHash(
                resultat.getString("mot_de_passe_hash")
        );

        return utilisateur;
    }
    public Utilisateur trouverParId(Long id) throws SQLException {

        String sql = "SELECT * FROM utilisateur WHERE id = ?";

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    Utilisateur utilisateur;

                    Role role = Role.valueOf(rs.getString("role"));

                    if (role == Role.LOCATAIRE) {
                        utilisateur = new Locataire();
                    } else {
                        utilisateur = new Proprietaire();
                    }

                    utilisateur.setId(rs.getLong("id"));
                    utilisateur.setNom(rs.getString("nom"));
                    utilisateur.setEmail(rs.getString("email"));
                    utilisateur.setMotDePasseHash(
                            rs.getString("mot_de_passe_hash")
                    );

                    return utilisateur;
                }
            }
        }

        return null;
    }
}