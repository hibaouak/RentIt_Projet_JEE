package ma.emsi.rentit.metier;

import java.time.LocalDate;

public class Reservation {

    private Long id;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut = StatutReservation.EN_ATTENTE;

    private Locataire locataire;
    private Annonce annonce;

    public Reservation() {
    }

    public Reservation(Long id, LocalDate dateDebut,
                       LocalDate dateFin, Locataire locataire,
                       Annonce annonce) {
        this.id = id;
        modifierDates(dateDebut, dateFin);
        this.locataire = locataire;
        this.annonce = annonce;
    }

    public void modifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les deux dates sont obligatoires."
            );
        }

        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La date de début doit précéder ou égaler la date de fin."
            );
        }

        if (statut != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une réservation en attente peut changer de dates."
            );
        }

        this.dateDebut = debut;
        this.dateFin = fin;
    }

    public void confirmer() {
        if (statut != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une réservation en attente peut être confirmée."
            );
        }

        this.statut = StatutReservation.CONFIRMEE;
    }

    public void terminer() {
        if (statut != StatutReservation.CONFIRMEE) {
            throw new IllegalStateException(
                    "Seule une réservation confirmée peut être terminée."
            );
        }

        this.statut = StatutReservation.TERMINEE;
    }

    public boolean chevauche(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || debut.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La période à vérifier est invalide."
            );
        }

        if (dateDebut == null || dateFin == null) {
            throw new IllegalStateException(
                    "Les dates de la réservation ne sont pas renseignées."
            );
        }

        return !dateFin.isBefore(debut)
                && !dateDebut.isAfter(fin);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public StatutReservation getStatut() {
        return statut;
    }

    // Utilisé par le DAO pour charger le statut enregistré en base.
    public void setStatut(StatutReservation statut) {
        if (statut == null) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire."
            );
        }

        this.statut = statut;
    }

    public Locataire getLocataire() {
        return locataire;
    }

    public void setLocataire(Locataire locataire) {
        this.locataire = locataire;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public void setAnnonce(Annonce annonce) {
        this.annonce = annonce;
    }
}