package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.Locataire;
import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.metier.Utilisateur;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;

public class UtilisateurDAO {

    // CREATE
    public void ajouter(Utilisateur utilisateur)
            throws SQLException {

        String sql = """
                INSERT INTO utilisateur
                (nom, email, mot_de_passe_hash, role)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, utilisateur.getNom());
            ps.setString(2, utilisateur.getEmail());
            ps.setString(3, utilisateur.getMotDePasseHash());
            ps.setString(4, utilisateur.getRole().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    utilisateur.setId(rs.getLong(1));
                }
            }
        }
    }

    // READ : recherche par email
    public Utilisateur trouverParEmail(String email)
            throws SQLException {

        String sql = """
                SELECT id, nom, email, mot_de_passe_hash, role
                FROM utilisateur
                WHERE email = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps =
                     connexion.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return convertirEnUtilisateur(rs);
                }
            }
        }

        return null;
    }

    // READ : recherche par ID
    public Utilisateur trouverParId(Long id)
            throws SQLException {

        String sql = """
                SELECT id, nom, email, mot_de_passe_hash, role
                FROM utilisateur
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps =
                     connexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return convertirEnUtilisateur(rs);
                }
            }
        }

        return null;
    }

    // UPDATE : modification du profil
    public boolean modifierProfil(Long id,
                                  String nom,
                                  String email)
            throws SQLException {

        String sql = """
                UPDATE utilisateur
                SET nom = ?, email = ?
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps =
                     connexion.prepareStatement(sql)) {

            ps.setString(1, nom);
            ps.setString(2, email);
            ps.setLong(3, id);

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE : suppression du compte
    public boolean supprimer(Long id)
            throws SQLException {

        String sql = """
                DELETE FROM utilisateur
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps =
                     connexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Conversion du résultat SQL en objet Java
    private Utilisateur convertirEnUtilisateur(ResultSet rs)
            throws SQLException {

        Role role = Role.valueOf(rs.getString("role"));

        Utilisateur utilisateur;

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