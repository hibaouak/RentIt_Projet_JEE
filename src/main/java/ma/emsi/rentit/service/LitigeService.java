package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.LitigeDAO;
import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.util.List;

public class LitigeService {

    private final LitigeDAO litigeDAO =
            new LitigeDAO();

    private final ReservationService reservationService =
            new ReservationService();

    // Signaler un litige
    public Litige signaler(Utilisateur utilisateur,
                           Long reservationId,
                           String description)
            throws SQLException {

        Reservation reservation =
                reservationService.consulterDetail(
                        utilisateur, reservationId
                );

        if (reservation.getStatut()
                != StatutReservation.CONFIRMEE
                && reservation.getStatut()
                != StatutReservation.TERMINEE) {

            throw new IllegalArgumentException(
                    "Un litige ne peut être signalé que pour "
                            + "une réservation confirmée ou terminée."
            );
        }

        if (description == null || description.isBlank()) {

            throw new IllegalArgumentException(
                    "La description est obligatoire."
            );
        }

        description = description.trim();

        if (description.length() > 2000) {

            throw new IllegalArgumentException(
                    "La description ne doit pas dépasser "
                            + "2000 caractères."
            );
        }

        Litige litige = new Litige(
                null,
                description,
                reservation
        );

        litigeDAO.ajouter(litige);

        return litige;
    }

    // Consulter les litiges
    public List<Litige> consulter(
            Utilisateur utilisateur,
            Long reservationId)
            throws SQLException {

        reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        return litigeDAO.listerParReservation(
                reservationId
        );
    }

    // Clôturer un litige
    public void cloturer(Utilisateur utilisateur,
                         Long reservationId,
                         Long litigeId)
            throws SQLException {

        if (!(utilisateur instanceof Proprietaire)
                || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Seul le propriétaire peut clôturer un litige."
            );
        }

        reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        if (litigeId == null || litigeId <= 0) {

            throw new IllegalArgumentException(
                    "Identifiant du litige invalide."
            );
        }

        if (!litigeDAO.cloturer(
                litigeId,
                reservationId,
                utilisateur.getId())) {

            throw new IllegalArgumentException(
                    "Litige introuvable ou déjà clôturé."
            );
        }
    }

    // Vérifier si un litige est ouvert
    public boolean existeLitigeOuvert(
            Utilisateur utilisateur,
            Long reservationId)
            throws SQLException {

        reservationService.consulterDetail(
                utilisateur, reservationId
        );

        return litigeDAO.existeLitigeOuvert(
                reservationId
        );
    }
}