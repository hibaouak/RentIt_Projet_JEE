package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.Avis;
import ma.emsi.rentit.metier.Reservation;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;

public class AvisDAO {

    private final ReservationDAO reservationDAO =
            new ReservationDAO();

    // Vérification commune pour modifier et supprimer
    private static final String CONDITION_AUTEUR = """
            WHERE id = ? AND reservation_id = (
                SELECT id
                FROM reservation
                WHERE id = ?
                  AND locataire_id = ?
                  AND statut = 'TERMINEE'
            )
            """;

    // CREATE - Ajouter un avis
    public void ajouter(Avis avis) throws SQLException {

        String sql = """
                INSERT INTO avis
                    (reservation_id, note, commentaire,
                     date_publication)
                SELECT id, ?, ?, ?
                FROM reservation
                WHERE id = ?
                  AND locataire_id = ?
                  AND statut = 'TERMINEE'
                """;

        Reservation r = avis.getReservation();

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, avis.getNote());

            ps.setString(2, avis.getCommentaire());

            ps.setTimestamp(
                    3,
                    Timestamp.valueOf(avis.getDatePublication())
            );

            ps.setLong(4, r.getId());

            ps.setLong(5, r.getLocataire().getId());

            if (ps.executeUpdate() != 1) {

                throw new IllegalArgumentException(
                        "Cette réservation ne permet pas de publier un avis."
                );
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    avis.setId(rs.getLong(1));
                }
            }
        }
    }

    // READ - Trouver un avis par identifiant de réservation
    public Avis trouverParReservation(Long reservationId)
            throws SQLException {

        Reservation r =
                reservationDAO.trouverParId(reservationId);

        return r == null ? null : trouverPour(r);
    }

    // READ - Récupérer un avis avec une réservation déjà chargée
    public Avis trouverPour(Reservation r)
            throws SQLException {

        String sql = """
                SELECT id, note, commentaire, date_publication
                FROM avis
                WHERE reservation_id = ?
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, r.getId());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                Avis avis = new Avis(
                        rs.getLong("id"),
                        rs.getInt("note"),
                        rs.getString("commentaire"),
                        r
                );

                avis.setDatePublication(
                        rs.getTimestamp("date_publication")
                                .toLocalDateTime()
                );

                return avis;
            }
        }
    }

    // UPDATE - Modifier un avis
    public void modifier(Avis avis)
            throws SQLException {

        String sql = "UPDATE avis SET note = ?, commentaire = ? "
                + CONDITION_AUTEUR;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, avis.getNote());

            ps.setString(2, avis.getCommentaire());

            executerPourAuteur(ps, 3, avis);
        }
    }

    // DELETE - Supprimer un avis
    public void supprimer(Avis avis)
            throws SQLException {

        String sql = "DELETE FROM avis "
                + CONDITION_AUTEUR;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            executerPourAuteur(ps, 1, avis);
        }
    }

    // Vérifier l'auteur et exécuter la modification
    private void executerPourAuteur(
            PreparedStatement ps,
            int debut,
            Avis avis)
            throws SQLException {

        Reservation r = avis.getReservation();

        ps.setLong(debut, avis.getId());

        ps.setLong(debut + 1, r.getId());

        ps.setLong(debut + 2, r.getLocataire().getId());

        if (ps.executeUpdate() != 1) {

            throw new IllegalArgumentException(
                    "Cet avis est introuvable ou n'est plus modifiable."
            );
        }
    }
}