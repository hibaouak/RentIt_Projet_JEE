package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.AvisDAO;
import ma.emsi.rentit.metier.*;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class AvisService {

    private final AvisDAO avisDAO = new AvisDAO();

    private final ReservationService reservationService =
            new ReservationService();

    // CREATE - Ajouter un avis
    public Avis ajouter(
            Utilisateur utilisateur,
            Long reservationId,
            int note,
            String commentaire)
            throws SQLException {

        Reservation r = verifierLocation(
                utilisateur,
                reservationId
        );

        Avis avis = new Avis(
                null,
                note,
                validerCommentaire(commentaire),
                r
        );

        try {

            avisDAO.ajouter(avis);

            return avis;

        } catch (SQLException e) {

            // Doublon détecté par la contrainte UNIQUE de MySQL
            if (e.getErrorCode() == 1062) {

                throw new IllegalArgumentException(
                        "Un avis existe déjà pour cette réservation."
                );
            }

            throw e;
        }
    }

    // READ - Consulter un avis
    public Avis consulter(
            Utilisateur utilisateur,
            Long reservationId)
            throws SQLException {

        Reservation r = reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        return avisDAO.trouverPour(r);
    }

    // Charger l'avis pour le formulaire du locataire
    public Avis consulterPourFormulaire(
            Utilisateur utilisateur,
            Long reservationId)
            throws SQLException {

        return avisDAO.trouverPour(
                verifierLocation(utilisateur, reservationId)
        );
    }

    // UPDATE - Modifier un avis
    public void modifier(
            Utilisateur utilisateur,
            Long reservationId,
            int note,
            String commentaire)
            throws SQLException {

        Avis avis = exigerAvis(
                utilisateur,
                reservationId
        );

        String texte = validerCommentaire(commentaire);

        // Si aucune donnée n'a changé
        if (avis.getNote() == note
                && texte.equals(avis.getCommentaire())) {

            return;
        }

        avis.modifier(note, texte);

        avisDAO.modifier(avis);
    }

    // DELETE - Supprimer un avis
    public void supprimer(
            Utilisateur utilisateur,
            Long reservationId)
            throws SQLException {

        Avis avis = exigerAvis(
                utilisateur,
                reservationId
        );

        avisDAO.supprimer(avis);
    }

    // Vérifier que l'avis existe
    private Avis exigerAvis(
            Utilisateur utilisateur,
            Long reservationId)
            throws SQLException {

        Avis avis = consulterPourFormulaire(
                utilisateur,
                reservationId
        );

        if (avis == null) {

            throw new IllegalArgumentException(
                    "Aucun avis pour cette réservation."
            );
        }

        return avis;
    }

    // Vérifier le locataire et la réservation
    private Reservation verifierLocation(
            Utilisateur utilisateur,
            Long reservationId)
            throws SQLException {

        if (!(utilisateur instanceof Locataire)) {

            throw new IllegalArgumentException(
                    "Accès réservé aux locataires."
            );
        }

        // Vérifier l'appartenance de la réservation
        Reservation r = reservationService.consulterDetail(
                utilisateur,
                reservationId
        );

        // Vérifier le statut
        if (r.getStatut() != StatutReservation.TERMINEE) {

            throw new IllegalArgumentException(
                    "La location doit être terminée pour gérer un avis."
            );
        }

        return r;
    }

    // Valider le commentaire
    private String validerCommentaire(String commentaire) {

        if (commentaire == null || commentaire.isBlank()) {

            throw new IllegalArgumentException(
                    "Le commentaire est obligatoire."
            );
        }

        String texte = commentaire.strip();

        if (texte.getBytes(StandardCharsets.UTF_8).length > 65535) {

            throw new IllegalArgumentException(
                    "Le commentaire est trop long."
            );
        }

        return texte;
    }
    public List<Avis> consulterAvisAnnonce(Long annonceId)
            throws SQLException {

        if (annonceId == null || annonceId <= 0) {

            throw new IllegalArgumentException(
                    "Identifiant de l'annonce invalide."
            );
        }

        return avisDAO.listerParAnnonce(annonceId);
    }
}