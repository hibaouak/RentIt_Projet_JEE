package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class AnnonceDAO {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public void ajouter(Annonce annonce) throws SQLException {
        String sql = """
                INSERT INTO annonce
                    (proprietaire_id, titre, description,
                     prix_par_jour, active)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, annonce.getProprietaire().getId());
            ps.setString(2, annonce.getTitre());
            ps.setString(3, annonce.getDescription());
            ps.setBigDecimal(4, annonce.getPrixParJour());
            ps.setBoolean(5, annonce.isActive());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    annonce.setId(rs.getLong(1));
                }
            }
        }
    }

    public Annonce trouverParId(Long id) throws SQLException {
        String sql = "SELECT * FROM annonce WHERE id = ?";

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
            }
        }

        return null;
    }

    public List<Annonce> listerActives() throws SQLException {
        List<Annonce> annonces = new ArrayList<>();

        String sql = """
                SELECT * FROM annonce
                WHERE active = TRUE
                ORDER BY id DESC
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                annonces.add(convertir(rs));
            }
        }

        return annonces;
    }

    public List<Annonce> listerParProprietaire(Long proprietaireId)
            throws SQLException {

        List<Annonce> annonces = new ArrayList<>();

        String sql = """
                SELECT * FROM annonce
                WHERE proprietaire_id = ?
                ORDER BY id DESC
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, proprietaireId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    annonces.add(convertir(rs));
                }
            }
        }

        return annonces;
    }

    public void modifier(Annonce annonce) throws SQLException {
        String sql = """
                UPDATE annonce
                SET titre = ?, description = ?, prix_par_jour = ?
                WHERE id = ? AND proprietaire_id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setString(1, annonce.getTitre());
            ps.setString(2, annonce.getDescription());
            ps.setBigDecimal(3, annonce.getPrixParJour());
            ps.setLong(4, annonce.getId());
            ps.setLong(5, annonce.getProprietaire().getId());

            ps.executeUpdate();
        }
    }

    public void retirer(Long annonceId, Long proprietaireId)
            throws SQLException {

        String sql = """
                UPDATE annonce
                SET active = FALSE
                WHERE id = ? AND proprietaire_id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, annonceId);
            ps.setLong(2, proprietaireId);

            ps.executeUpdate();
        }
    }

    private Annonce convertir(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = utilisateurDAO.trouverParId(
                rs.getLong("proprietaire_id")
        );

        if (!(utilisateur instanceof Proprietaire)) {
            throw new SQLException(
                    "Le propriétaire de l'annonce est invalide."
            );
        }

        Annonce annonce = new Annonce(
                rs.getLong("id"),
                rs.getString("titre"),
                rs.getString("description"),
                rs.getBigDecimal("prix_par_jour"),
                (Proprietaire) utilisateur
        );

        annonce.setActive(rs.getBoolean("active"));

        return annonce;
    }
    public List<Annonce> rechercher(String motCle,
                                    BigDecimal prixMin,
                                    BigDecimal prixMax,
                                    String tri)
            throws SQLException {

        List<Annonce> annonces = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM annonce WHERE active = TRUE"
        );

        List<Object> parametres = new ArrayList<>();

        // Recherche par titre ou description
        if (motCle != null && !motCle.isBlank()) {

            sql.append(" AND (titre LIKE ? OR description LIKE ?)");

            String recherche = "%" + motCle.trim() + "%";

            parametres.add(recherche);
            parametres.add(recherche);
        }

        // Filtre par prix minimum
        if (prixMin != null) {

            sql.append(" AND prix_par_jour >= ?");

            parametres.add(prixMin);
        }

        // Filtre par prix maximum
        if (prixMax != null) {

            sql.append(" AND prix_par_jour <= ?");

            parametres.add(prixMax);
        }

        // Tri des résultats
        if ("asc".equals(tri)) {

            sql.append(" ORDER BY prix_par_jour ASC, id DESC");

        } else if ("desc".equals(tri)) {

            sql.append(" ORDER BY prix_par_jour DESC, id DESC");

        } else {

            sql.append(" ORDER BY id DESC");
        }

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps =
                     connexion.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametres.size(); i++) {

                ps.setObject(i + 1, parametres.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    annonces.add(convertir(rs));
                }
            }
        }

        return annonces;
    }
}