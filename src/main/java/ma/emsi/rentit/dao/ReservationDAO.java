package ma.emsi.rentit.dao;

import ma.emsi.rentit.metier.*;
import ma.emsi.rentit.util.ConnexionBD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final AnnonceDAO annonceDAO = new AnnonceDAO();

    public void ajouter(Reservation reservation) throws SQLException {
        String sql = """
                INSERT INTO reservation
                    (annonce_id, locataire_id, date_debut,
                     date_fin, statut)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, reservation.getAnnonce().getId());
            ps.setLong(2, reservation.getLocataire().getId());
            ps.setDate(3, Date.valueOf(reservation.getDateDebut()));
            ps.setDate(4, Date.valueOf(reservation.getDateFin()));
            ps.setString(5, reservation.getStatut().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    reservation.setId(rs.getLong(1));
                }
            }
        }
    }

    public Reservation trouverParId(Long id) throws SQLException {
        String sql = "SELECT * FROM reservation WHERE id = ?";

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

    public List<Reservation> listerParLocataire(Long locataireId)
            throws SQLException {

        String sql = """
                SELECT * FROM reservation
                WHERE locataire_id = ?
                ORDER BY id DESC
                """;

        return lister(sql, locataireId);
    }

    public List<Reservation> listerParProprietaire(Long proprietaireId)
            throws SQLException {

        String sql = """
                SELECT r.*
                FROM reservation r
                JOIN annonce a ON r.annonce_id = a.id
                WHERE a.proprietaire_id = ?
                ORDER BY r.id DESC
                """;

        return lister(sql, proprietaireId);
    }

    public void modifierStatut(Long reservationId,
                               StatutReservation statut)
            throws SQLException {

        String sql = """
                UPDATE reservation
                SET statut = ?
                WHERE id = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setString(1, statut.name());
            ps.setLong(2, reservationId);

            ps.executeUpdate();
        }
    }
    public boolean refuserSiEnAttente(
            Long reservationId,
            Long proprietaireId)
            throws SQLException {

        String sql = """
            UPDATE reservation
            SET statut = ?
            WHERE id = ?
              AND statut = ?
              AND EXISTS (
                  SELECT 1
                  FROM annonce a
                  WHERE a.id = reservation.annonce_id
                    AND a.proprietaire_id = ?
              )
            """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps =
                     connexion.prepareStatement(sql)) {

            ps.setString(
                    1, StatutReservation.REFUSEE.name()
            );

            ps.setLong(2, reservationId);

            ps.setString(
                    3, StatutReservation.EN_ATTENTE.name()
            );

            ps.setLong(4, proprietaireId);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean existeChevauchementConfirme(
            Long annonceId,
            LocalDate debut,
            LocalDate fin,
            Long reservationIdExclue) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM reservation
                WHERE annonce_id = ?
                  AND statut = 'CONFIRMEE'
                  AND date_debut <= ?
                  AND date_fin >= ?
                """;

        // Exclut la réservation que l'on est en train de vérifier.
        if (reservationIdExclue != null) {
            sql += " AND id <> ?";
        }

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, annonceId);
            ps.setDate(2, Date.valueOf(fin));
            ps.setDate(3, Date.valueOf(debut));

            if (reservationIdExclue != null) {
                ps.setLong(4, reservationIdExclue);
            }

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        }
    }

    public long compterParProprietaireEtStatut(
            Long proprietaireId,
            StatutReservation statut) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM reservation r
                JOIN annonce a ON r.annonce_id = a.id
                WHERE a.proprietaire_id = ?
                  AND r.statut = ?
                """;

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, proprietaireId);
            ps.setString(2, statut.name());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private List<Reservation> lister(String sql, Long utilisateurId)
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        try (Connection connexion = ConnexionBD.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {

            ps.setLong(1, utilisateurId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(convertir(rs));
                }
            }
        }

        return reservations;
    }

    private Reservation convertir(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = utilisateurDAO.trouverParId(
                rs.getLong("locataire_id")
        );

        if (!(utilisateur instanceof Locataire)) {
            throw new SQLException(
                    "Le locataire de la réservation est invalide."
            );
        }

        Annonce annonce = annonceDAO.trouverParId(
                rs.getLong("annonce_id")
        );

        Reservation reservation = new Reservation(
                rs.getLong("id"),
                rs.getDate("date_debut").toLocalDate(),
                rs.getDate("date_fin").toLocalDate(),
                (Locataire) utilisateur,
                annonce
        );

        reservation.setStatut(
                StatutReservation.valueOf(rs.getString("statut"))
        );

        return reservation;
    }
    public void confirmerSiDisponible(Long reservationId,
                                      Long annonceId,
                                      Long proprietaireId)
            throws SQLException {

        try (Connection connexion = ConnexionBD.getConnection()) {

            connexion.setAutoCommit(false);

            try {
                // Verrouiller l'annonce pendant la confirmation.
                String sqlAnnonce = """
                    SELECT proprietaire_id, active
                    FROM annonce
                    WHERE id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps =
                             connexion.prepareStatement(sqlAnnonce)) {

                    ps.setLong(1, annonceId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "Cette annonce n'existe pas."
                            );
                        }

                        if (rs.getLong("proprietaire_id")
                                != proprietaireId.longValue()) {
                            throw new IllegalArgumentException(
                                    "Cette annonce ne vous appartient pas."
                            );
                        }

                        if (!rs.getBoolean("active")) {
                            throw new IllegalArgumentException(
                                    "Cette annonce a été retirée."
                            );
                        }
                    }
                }

                LocalDate debut;
                LocalDate fin;

                // Relire et verrouiller la demande.
                String sqlReservation = """
                    SELECT date_debut, date_fin, statut
                    FROM reservation
                    WHERE id = ? AND annonce_id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps =
                             connexion.prepareStatement(sqlReservation)) {

                    ps.setLong(1, reservationId);
                    ps.setLong(2, annonceId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "Cette réservation n'existe pas."
                            );
                        }

                        if (!"EN_ATTENTE".equals(rs.getString("statut"))) {
                            throw new IllegalArgumentException(
                                    "La réservation n'est plus en attente."
                            );
                        }

                        debut = rs.getDate("date_debut").toLocalDate();
                        fin = rs.getDate("date_fin").toLocalDate();
                    }
                }

                if (debut.isBefore(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "La date de début est déjà passée."
                    );
                }

                // Rechercher une réservation confirmée incompatible.
                String sqlConflit = """
                    SELECT id
                    FROM reservation
                    WHERE annonce_id = ?
                      AND statut = 'CONFIRMEE'
                      AND id <> ?
                      AND date_debut <= ?
                      AND date_fin >= ?
                    FOR UPDATE
                    """;

                try (PreparedStatement ps =
                             connexion.prepareStatement(sqlConflit)) {

                    ps.setLong(1, annonceId);
                    ps.setLong(2, reservationId);
                    ps.setDate(3, Date.valueOf(fin));
                    ps.setDate(4, Date.valueOf(debut));

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new IllegalArgumentException(
                                    "Le matériel est déjà réservé "
                                            + "sur cette période."
                            );
                        }
                    }
                }

                String sqlConfirmation = """
                    UPDATE reservation
                    SET statut = 'CONFIRMEE'
                    WHERE id = ?
                    """;

                try (PreparedStatement ps =
                             connexion.prepareStatement(sqlConfirmation)) {

                    ps.setLong(1, reservationId);
                    ps.executeUpdate();
                }

                connexion.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    connexion.rollback();
                } catch (SQLException erreurRollback) {
                    e.addSuppressed(erreurRollback);
                }

                throw e;
            }
        }
    }
}