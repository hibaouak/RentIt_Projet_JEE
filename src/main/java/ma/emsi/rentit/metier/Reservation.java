package ma.emsi.rentit.metier;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReservation statut =
            StatutReservation.EN_ATTENTE;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "locataire_id", nullable = false)
    private Locataire locataire;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "annonce_id", nullable = false)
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

    // Modifier les dates
    public void modifierDates(LocalDate debut, LocalDate fin) {

        if (debut == null || fin == null) {

            throw new IllegalArgumentException(
                    "Les deux dates sont obligatoires."
            );
        }

        if (debut.isAfter(fin)) {

            throw new IllegalArgumentException(
                    "La date de début doit précéder "
                            + "ou égaler la date de fin."
            );
        }

        if (statut != StatutReservation.EN_ATTENTE) {

            throw new IllegalStateException(
                    "Seule une réservation en attente "
                            + "peut changer de dates."
            );
        }

        this.dateDebut = debut;
        this.dateFin = fin;
    }

    // Confirmer une réservation
    public void confirmer() {

        if (statut != StatutReservation.EN_ATTENTE) {

            throw new IllegalStateException(
                    "Seule une réservation en attente "
                            + "peut être confirmée."
            );
        }

        this.statut = StatutReservation.CONFIRMEE;
    }

    // Refuser une réservation
    public void refuser() {

        if (statut != StatutReservation.EN_ATTENTE) {

            throw new IllegalStateException(
                    "Seule une réservation en attente "
                            + "peut être refusée."
            );
        }

        this.statut = StatutReservation.REFUSEE;
    }

    // Terminer une réservation
    public void terminer() {

        if (statut != StatutReservation.CONFIRMEE) {

            throw new IllegalStateException(
                    "Seule une réservation confirmée "
                            + "peut être terminée."
            );
        }

        this.statut = StatutReservation.TERMINEE;
    }

    // Calculer le nombre de jours
    public long getNombreJours() {

        if (dateDebut == null || dateFin == null) {

            throw new IllegalStateException(
                    "Les dates ne sont pas renseignées."
            );
        }

        return ChronoUnit.DAYS.between(
                dateDebut, dateFin
        ) + 1;
    }

    // Calculer le montant total hors caution
    public BigDecimal getMontantTotal() {

        if (annonce == null
                || annonce.getPrixParJour() == null) {

            throw new IllegalStateException(
                    "Le prix de l'annonce est indisponible."
            );
        }

        return annonce.getPrixParJour().multiply(
                BigDecimal.valueOf(getNombreJours())
        );
    }

    // Vérifier le chevauchement
    public boolean chevauche(LocalDate debut, LocalDate fin) {

        if (debut == null || fin == null || debut.isAfter(fin)) {

            throw new IllegalArgumentException(
                    "La période à vérifier est invalide."
            );
        }

        if (dateDebut == null || dateFin == null) {

            throw new IllegalStateException(
                    "Les dates ne sont pas renseignées."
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