package ma.emsi.rentit.metier;

import java.math.BigDecimal;

public class Caution {

    private BigDecimal montant;
    private StatutCaution statut = StatutCaution.EN_ATTENTE;
    private Reservation reservation;

    public Caution() {
    }

    public Caution(BigDecimal montant, Reservation reservation) {
        setMontant(montant);
        setReservation(reservation);
    }

    public void deposer() {
        if (statut != StatutCaution.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une caution en attente peut être déposée."
            );
        }

        this.statut = StatutCaution.DEPOSEE;
    }

    public void restituer() {
        if (statut != StatutCaution.DEPOSEE) {
            throw new IllegalStateException(
                    "Seule une caution déposée peut être restituée."
            );
        }

        this.statut = StatutCaution.RESTITUEE;
    }

    public boolean estRestituee() {
        return statut == StatutCaution.RESTITUEE;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        if (montant == null
                || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant de la caution doit être strictement positif."
            );
        }

        this.montant = montant;
    }

    public StatutCaution getStatut() {
        return statut;
    }

    // Permet au DAO de charger le statut enregistré en base.
    public void setStatut(StatutCaution statut) {
        if (statut == null) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire."
            );
        }

        this.statut = statut;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException(
                    "La caution doit être liée à une réservation."
            );
        }

        this.reservation = reservation;
    }
}