package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.ModificationReservationDAO;
import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.time.LocalDate;

public class ModificationReservationService {

    private final ModificationReservationDAO dao =
            new ModificationReservationDAO();

    private final ReservationService reservationService =
            new ReservationService();

    public void modifier(Utilisateur utilisateur,
                         Long id,
                         LocalDate debut,
                         LocalDate fin)
            throws SQLException {

        Reservation reservation =
                verifierReservation(utilisateur, id);

        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les dates sont obligatoires."
            );
        }

        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La date de fin est invalide."
            );
        }

        if (debut.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La date de début est déjà passée."
            );
        }

        if (!reservation.getAnnonce().isActive()) {
            throw new IllegalArgumentException(
                    "Cette annonce n'est plus disponible."
            );
        }

        if (!dao.modifier(id, utilisateur.getId(), debut, fin)) {
            throw new IllegalArgumentException(
                    "Modification impossible."
            );
        }
    }

    public void supprimer(Utilisateur utilisateur, Long id)
            throws SQLException {

        verifierReservation(utilisateur, id);

        if (!dao.supprimer(id, utilisateur.getId())) {
            throw new IllegalArgumentException(
                    "Suppression impossible."
            );
        }
    }

    private Reservation verifierReservation(
            Utilisateur utilisateur, Long id)
            throws SQLException {

        if (!(utilisateur instanceof Locataire)
                || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Accès réservé aux locataires."
            );
        }

        Reservation reservation =
                reservationService.consulterDetail(utilisateur, id);

        if (reservation.getStatut()
                != StatutReservation.EN_ATTENTE) {

            throw new IllegalArgumentException(
                    "Seule une réservation en attente "
                            + "peut être modifiée ou supprimée."
            );
        }

        return reservation;
    }
}