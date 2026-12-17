package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LitigeDAO {

    private final ReservationDAO reservationDAO =
            new ReservationDAO();

    // Ajouter un litige
    public void ajouter(Litige litige)
            throws SQLException {

        String sql = """
                INSERT INTO litige
                (reservation_id, description, statut, date_creation)
                SELECT id, ?, ?, ?
                FROM reservation
                WHERE id = ?
                AND statut IN ('CONFIRMEE', 'TERMINEE')
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, litige.getDescription());
            ps.setString(2, litige.getStatut().name());

            ps.setTimestamp(
                    3,
                    Timestamp.valueOf(litige.getDateCreation())
            );

            ps.setLong(4, litige.getReservation().getId());

            if (ps.executeUpdate() != 1) {

                throw new IllegalArgumentException(
                        "Signalement du litige impossible."
                );
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    litige.setId(rs.getLong(1));
                }
            }
        }
    }

    // Consulter les litiges d'une réservation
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

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Litige litige = new Litige(
                            rs.getLong("id"),
                            rs.getString("description"),
                            reservation
                    );

                    litige.setStatut(
                            StatutLitige.valueOf(
                                    rs.getString("statut")
                            )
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

    // Clôturer un litige
    public boolean cloturer(Long litigeId,
                            Long reservationId,
                            Long proprietaireId)
            throws SQLException {

        String sql = """
                UPDATE litige l
                JOIN reservation r
                    ON r.id = l.reservation_id
                JOIN annonce a
                    ON a.id = r.annonce_id
                SET l.statut = 'CLOTURE'
                WHERE l.id = ?
                AND l.reservation_id = ?
                AND a.proprietaire_id = ?
                AND l.statut = 'OUVERT'
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, litigeId);
            ps.setLong(2, reservationId);
            ps.setLong(3, proprietaireId);

            return ps.executeUpdate() == 1;
        }
    }

    // Vérifier l'existence d'un litige ouvert
    public boolean existeLitigeOuvert(Long reservationId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM litige
                WHERE reservation_id = ?
                AND statut = 'OUVERT'
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Compatibilité avec les anciennes méthodes
    public void modifierStatut(Long litigeId,
                               StatutLitige statut)
            throws SQLException {

        String sql = """
                UPDATE litige
                SET statut = ?
                WHERE id = ?
                """;

        try (Connection c = ConnexionBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, statut.name());
            ps.setLong(2, litigeId);

            ps.executeUpdate();
        }
    }
}