package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.AvisDAO;
import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class AvisService {

    private final AvisDAO avisDAO = new AvisDAO();

    private final ReservationService reservationService =
            new ReservationService();

    public Avis ajouter(Utilisateur utilisateur,
                        Long reservationId,
                        int note,
                        String commentaire)
            throws SQLException {

        // Vérifie également que l'utilisateur a accès à la réservation.
        Reservation reservation = reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        if (!(utilisateur instanceof Locataire)
                || !utilisateur.getId().equals(
                reservation.getLocataire().getId())) {

            throw new IllegalArgumentException(
                    "Seul le locataire de cette réservation "
                            + "peut ajouter un avis."
            );
        }

        if (reservation.getStatut() != StatutReservation.TERMINEE) {
            throw new IllegalArgumentException(
                    "Vous pouvez ajouter un avis "
                            + "uniquement après une location terminée."
            );
        }

        if (note < 1 || note > 5) {
            throw new IllegalArgumentException(
                    "La note doit être comprise entre 1 et 5."
            );
        }

        if (commentaire == null || commentaire.isBlank()) {
            throw new IllegalArgumentException(
                    "Le commentaire est obligatoire."
            );
        }

        if (avisDAO.trouverParReservation(reservationId) != null) {
            throw new IllegalArgumentException(
                    "Un avis existe déjà pour cette réservation."
            );
        }

        Avis avis = new Avis(
                null,
                note,
                commentaire.trim(),
                reservation
        );

        try {
            avisDAO.ajouter(avis);

        } catch (SQLIntegrityConstraintViolationException e) {

            // La contrainte UNIQUE protège aussi contre
            // deux envois simultanés pour la même réservation.
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException(
                        "Un avis existe déjà pour cette réservation."
                );
            }

            throw e;
        }

        return avis;
    }

    public Avis consulter(Utilisateur utilisateur, Long reservationId)
            throws SQLException {

        reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        return avisDAO.trouverParReservation(reservationId);
    }
}