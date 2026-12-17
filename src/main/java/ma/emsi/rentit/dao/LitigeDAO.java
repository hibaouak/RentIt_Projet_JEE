package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LitigeDAO {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    public void ajouter(Litige litige) throws SQLException {
        String sql = """
                INSERT INTO litige
                    (reservation_id, description, statut, date_creation)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, litige.getReservation().getId());
            ps.setString(2, litige.getDescription());
            ps.setString(3, litige.getStatut().name());
            ps.setTimestamp(
                    4, Timestamp.valueOf(litige.getDateCreation())
            );

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    litige.setId(rs.getLong(1));
                }
            }
        }
    }

    public List<Litige> listerParReservation(Long reservationId)
            throws SQLException {

        List<Litige> litiges = new ArrayList<>();

        Reservation reservation =
                reservationDAO.trouverParId(reservationId);

        if (reservation == null) {
            return litiges;
        }

        String sql = """
                SELECT * FROM litige
                WHERE reservation_id = ?
                ORDER BY date_creation DESC, id DESC
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Litige litige = new Litige(
                            rs.getLong("id"),
                            rs.getString("description"),
                            reservation
                    );

                    litige.setStatut(
                            StatutLitige.valueOf(rs.getString("statut"))
                    );

                    litige.setDateCreation(
                            rs.getTimestamp("date_creation")
                                    .toLocalDateTime()
                    );

                    litiges.add(litige);
                }
            }
        }

        return litiges;
    }

    public void modifierStatut(Long litigeId, StatutLitige statut)
            throws SQLException {

        String sql = """
                UPDATE litige
                SET statut = ?
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setString(1, statut.name());
            ps.setLong(2, litigeId);

            ps.executeUpdate();
        }
    }
}