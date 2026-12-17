package ma.emsi.rentit.metier;

import java.time.LocalDateTime;

public class Litige {

    private Long id;
    private String description;
    private StatutLitige statut = StatutLitige.OUVERT;
    private LocalDateTime dateCreation = LocalDateTime.now();

    private Reservation reservation;

    public Litige() {
    }

    public Litige(Long id, String description,
                  Reservation reservation) {
        this.id = id;
        setDescription(description);
        setReservation(reservation);
    }

    public boolean estOuvert() {
        return statut == StatutLitige.OUVERT;
    }

    public void cloturer() {
        if (!estOuvert()) {
            throw new IllegalStateException(
                    "Ce litige est déjà clôturé."
            );
        }

        this.statut = StatutLitige.CLOTURE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La description du litige est obligatoire."
            );
        }

        this.description = description;
    }

    public StatutLitige getStatut() {
        return statut;
    }

    // Utilisé par le DAO pour charger le statut enregistré en base.
    public void setStatut(StatutLitige statut) {
        if (statut == null) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire."
            );
        }

        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        if (dateCreation == null) {
            throw new IllegalArgumentException(
                    "La date de création est obligatoire."
            );
        }

        this.dateCreation = dateCreation;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException(
                    "Le litige doit être lié à une réservation."
            );
        }

        this.reservation = reservation;
    }
}