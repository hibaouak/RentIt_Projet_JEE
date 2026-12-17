package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.AnnonceDAO;
import ma.emsi.rentit.dao.ReservationDAO;
import ma.emsi.rentit.metier.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReservationService {

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final AnnonceDAO annonceDAO = new AnnonceDAO();

    public Reservation demander(Utilisateur utilisateur,
                                Long annonceId,
                                LocalDate debut,
                                LocalDate fin)
            throws SQLException {

        verifierConnexion(utilisateur);

        if (!(utilisateur instanceof Locataire)) {
            throw new IllegalArgumentException(
                    "Seul un locataire peut demander une réservation."
            );
        }

        verifierDates(debut, fin);

        if (annonceId == null || annonceId <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'annonce est invalide."
            );
        }

        Annonce annonce = annonceDAO.trouverParId(annonceId);

        if (annonce == null || !annonce.isActive()) {
            throw new IllegalArgumentException(
                    "Cette annonce n'est pas disponible."
            );
        }

        Reservation reservation = new Reservation(
                null,
                debut,
                fin,
                (Locataire) utilisateur,
                annonce
        );

        reservationDAO.ajouter(reservation);

        return reservation;
    }

    public void confirmer(Utilisateur utilisateur, Long reservationId)
            throws SQLException {

        verifierProprietaire(utilisateur);

        Reservation reservation = chargerReservation(reservationId);

        verifierProprietaireReservation(utilisateur, reservation);

        // Le DAO revérifie les informations sous verrou.
        reservationDAO.confirmerSiDisponible(
                reservation.getId(),
                reservation.getAnnonce().getId(),
                utilisateur.getId()
        );
    }

    public void terminer(Utilisateur utilisateur, Long reservationId)
            throws SQLException {

        verifierProprietaire(utilisateur);

        Reservation reservation = chargerReservation(reservationId);

        verifierProprietaireReservation(utilisateur, reservation);

        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new IllegalArgumentException(
                    "Seule une réservation confirmée peut être terminée."
            );
        }

        // La date de fin est incluse dans la période de location.
        if (!LocalDate.now().isAfter(reservation.getDateFin())) {
            throw new IllegalArgumentException(
                    "La période de location n'est pas encore terminée."
            );
        }

        reservation.terminer();

        reservationDAO.modifierStatut(
                reservationId,
                reservation.getStatut()
        );
    }

    public List<Reservation> consulterMesReservations(
            Utilisateur utilisateur) throws SQLException {

        verifierConnexion(utilisateur);

        if (!(utilisateur instanceof Locataire)) {
            throw new IllegalArgumentException(
                    "Cet espace est réservé aux locataires."
            );
        }

        return reservationDAO.listerParLocataire(
                utilisateur.getId()
        );
    }

    public List<Reservation> consulterDemandesRecues(
            Utilisateur utilisateur) throws SQLException {

        verifierProprietaire(utilisateur);

        return reservationDAO.listerParProprietaire(
                utilisateur.getId()
        );
    }

    public Reservation consulterDetail(Utilisateur utilisateur,
                                       Long reservationId)
            throws SQLException {

        verifierConnexion(utilisateur);

        Reservation reservation = chargerReservation(reservationId);

        boolean estLocataire =
                utilisateur instanceof Locataire
                        && utilisateur.getId().equals(
                        reservation.getLocataire().getId()
                );

        boolean estProprietaire =
                utilisateur instanceof Proprietaire
                        && utilisateur.getId().equals(
                        reservation.getAnnonce().getProprietaire().getId()
                );

        if (!estLocataire && !estProprietaire) {
            throw new IllegalArgumentException(
                    "Vous ne pouvez pas consulter cette réservation."
            );
        }

        return reservation;
    }

    public long compterParStatut(Utilisateur utilisateur,
                                 StatutReservation statut)
            throws SQLException {

        verifierProprietaire(utilisateur);

        if (statut == null) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire."
            );
        }

        return reservationDAO.compterParProprietaireEtStatut(
                utilisateur.getId(),
                statut
        );
    }

    private void verifierConnexion(Utilisateur utilisateur) {
        if (utilisateur == null || utilisateur.getId() == null) {
            throw new IllegalArgumentException(
                    "Vous devez vous connecter."
            );
        }
    }

    private void verifierProprietaire(Utilisateur utilisateur) {
        verifierConnexion(utilisateur);

        if (!(utilisateur instanceof Proprietaire)) {
            throw new IllegalArgumentException(
                    "Cet espace est réservé aux propriétaires."
            );
        }
    }

    private void verifierProprietaireReservation(
            Utilisateur utilisateur,
            Reservation reservation) {

        Long proprietaireId =
                reservation.getAnnonce().getProprietaire().getId();

        if (!utilisateur.getId().equals(proprietaireId)) {
            throw new IllegalArgumentException(
                    "Cette réservation ne concerne pas votre matériel."
            );
        }
    }

    private Reservation chargerReservation(Long reservationId)
            throws SQLException {

        if (reservationId == null || reservationId <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant de la réservation est invalide."
            );
        }

        Reservation reservation =
                reservationDAO.trouverParId(reservationId);

        if (reservation == null) {
            throw new IllegalArgumentException(
                    "Cette réservation n'existe pas."
            );
        }

        return reservation;
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les deux dates sont obligatoires."
            );
        }

        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La date de fin doit être supérieure "
                            + "ou égale à la date de début."
            );
        }

        if (debut.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La réservation ne peut pas commencer dans le passé."
            );
        }
    }
}