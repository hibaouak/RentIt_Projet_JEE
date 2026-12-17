package ma.emsi.rentit.metier;

import java.time.LocalDateTime;

public class Avis {

    private Long id;
    private int note;
    private String commentaire;
    private LocalDateTime datePublication = LocalDateTime.now();

    private Reservation reservation;

    public Avis() {
    }

    public Avis(Long id, int note, String commentaire,
                Reservation reservation) {
        this.id = id;
        setNote(note);
        this.commentaire = commentaire;
        setReservation(reservation);
    }

    public void modifier(int note, String commentaire) {
        setNote(note);
        this.commentaire = commentaire;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNote() {
        return note;
    }

    public void setNote(int note) {
        if (note < 1 || note > 5) {
            throw new IllegalArgumentException(
                    "La note doit être comprise entre 1 et 5."
            );
        }

        this.note = note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(LocalDateTime datePublication) {
        if (datePublication == null) {
            throw new IllegalArgumentException(
                    "La date de publication est obligatoire."
            );
        }

        this.datePublication = datePublication;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException(
                    "L'avis doit être lié à une réservation."
            );
        }

        this.reservation = reservation;
    }
}