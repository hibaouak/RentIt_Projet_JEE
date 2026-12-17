package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;

public class AvisDAO {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    public void ajouter(Avis avis) throws SQLException {
        String sql = """
                INSERT INTO avis
                    (reservation_id, note, commentaire, date_publication)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, avis.getReservation().getId());
            ps.setInt(2, avis.getNote());
            ps.setString(3, avis.getCommentaire());
            ps.setTimestamp(
                    4, Timestamp.valueOf(avis.getDatePublication())
            );

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    avis.setId(rs.getLong(1));
                }
            }
        }
    }

    public Avis trouverParReservation(Long reservationId)
            throws SQLException {

        String sql = """
                SELECT * FROM avis
                WHERE reservation_id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    Reservation reservation =
                            reservationDAO.trouverParId(reservationId);

                    Avis avis = new Avis(
                            rs.getLong("id"),
                            rs.getInt("note"),
                            rs.getString("commentaire"),
                            reservation
                    );

                    avis.setDatePublication(
                            rs.getTimestamp("date_publication")
                                    .toLocalDateTime()
                    );

                    return avis;
                }
            }
        }

        return null;
    }

    public void modifier(Avis avis) throws SQLException {
        String sql = """
                UPDATE avis
                SET note = ?, commentaire = ?
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setInt(1, avis.getNote());
            ps.setString(2, avis.getCommentaire());
            ps.setLong(3, avis.getId());

            ps.executeUpdate();
        }
    }
}