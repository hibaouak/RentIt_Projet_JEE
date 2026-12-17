package ma.emsi.rentit.metier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {

    private Long id;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    private StatutReservation statut =
            StatutReservation.EN_ATTENTE;

    private Locataire locataire;
    private Annonce annonce;

    public Reservation() {
    }

    public Reservation(Long id,
                       LocalDate dateDebut,
                       LocalDate dateFin,
                       Locataire locataire,
                       Annonce annonce) {

        this.id = id;
        modifierDates(dateDebut, dateFin);
        this.locataire = locataire;
        this.annonce = annonce;
    }

    // Modifier les dates de réservation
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

    // Confirmer une réservation
    public void confirmer() {

        if (statut != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une réservation en attente peut être confirmée."
            );
        }

        this.statut = StatutReservation.CONFIRMEE;
    }

    // Terminer une réservation
    public void terminer() {

        if (statut != StatutReservation.CONFIRMEE) {
            throw new IllegalStateException(
                    "Seule une réservation confirmée peut être terminée."
            );
        }

        this.statut = StatutReservation.TERMINEE;
    }

    // Calculer le nombre de jours de location
    public long getNombreJours() {

        if (dateDebut == null || dateFin == null) {
            throw new IllegalStateException(
                    "Les dates de la réservation ne sont pas renseignées."
            );
        }

        // Les dates de début et de fin sont incluses.
        return ChronoUnit.DAYS.between(
                dateDebut,
                dateFin
        ) + 1;
    }

    // Calculer le montant total hors caution
    public BigDecimal getMontantTotal() {

        if (annonce == null || annonce.getPrixParJour() == null) {
            throw new IllegalStateException(
                    "Le prix de l'annonce est indisponible."
            );
        }

        return annonce.getPrixParJour().multiply(
                BigDecimal.valueOf(getNombreJours())
        );
    }

    // Vérifier le chevauchement de deux périodes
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

    // Getters et setters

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