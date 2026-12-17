package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.CautionDAO;
import ma.emsi.rentit.metier.*;

import java.math.BigDecimal;
import java.sql.SQLException;

public class CautionService {

    private final CautionDAO cautionDAO =
            new CautionDAO();

    private final ReservationService reservationService =
            new ReservationService();

    // Créer une caution
    public Caution creer(Utilisateur utilisateur,
                         Long reservationId,
                         BigDecimal montant)
            throws SQLException {

        verifierProprietaire(utilisateur);

        Reservation reservation =
                reservationService.consulterDetail(
                        utilisateur, reservationId
                );

        if (reservation.getStatut()
                != StatutReservation.CONFIRMEE) {

            throw new IllegalArgumentException(
                    "La réservation doit être confirmée."
            );
        }

        if (montant == null || montant.signum() <= 0) {

            throw new IllegalArgumentException(
                    "Le montant doit être strictement positif."
            );
        }

        if (montant.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Le montant doit avoir au maximum deux décimales."
            );
        }

        if (cautionDAO.trouverParReservation(reservationId)
                != null) {

            throw new IllegalArgumentException(
                    "Une caution existe déjà."
            );
        }

        Caution caution = new Caution(montant, reservation);

        try {

            cautionDAO.ajouter(caution);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "Une caution existe déjà."
                );
            }

            throw e;
        }

        return caution;
    }

    // Consulter une caution
    public Caution consulter(Utilisateur utilisateur,
                             Long reservationId)
            throws SQLException {

        reservationService.consulterDetail(
                utilisateur, reservationId
        );

        return cautionDAO.trouverParReservation(reservationId);
    }

    // Déposer une caution
    public void deposer(Utilisateur utilisateur,
                        Long reservationId)
            throws SQLException {

        if (!(utilisateur instanceof Locataire)) {

            throw new IllegalArgumentException(
                    "Seul le locataire peut déposer la caution."
            );
        }

        reservationService.consulterDetail(
                utilisateur, reservationId
        );

        if (!cautionDAO.deposer(
                reservationId, utilisateur.getId())) {

            throw new IllegalArgumentException(
                    "Dépôt de la caution impossible."
            );
        }
    }

    // Restituer une caution
    public void restituer(Utilisateur utilisateur,
                          Long reservationId)
            throws SQLException {

        verifierProprietaire(utilisateur);

        reservationService.consulterDetail(
                utilisateur, reservationId
        );

        if (!cautionDAO.restituer(
                reservationId, utilisateur.getId())) {

            throw new IllegalArgumentException(
                    "Restitution impossible : vérifiez le statut "
                            + "de la location, de la caution et des litiges."
            );
        }
    }

    private void verifierProprietaire(Utilisateur utilisateur) {

        if (!(utilisateur instanceof Proprietaire)
                || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Accès réservé aux propriétaires."
            );
        }
    }
}