package ma.emsi.rentit.metier;

import java.math.BigDecimal;

public class Annonce {

    private Long id;
    private String titre;
    private String description;
    private BigDecimal prixParJour;
    private boolean active = true;

    private Proprietaire proprietaire;

    public Annonce() {
    }

    public Annonce(Long id, String titre, String description,
                   BigDecimal prixParJour, Proprietaire proprietaire) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        setPrixParJour(prixParJour);
        this.proprietaire = proprietaire;
    }

    public void modifier(String titre, String description,
                         BigDecimal prixParJour) {
        setPrixParJour(prixParJour);
        this.titre = titre;
        this.description = description;
    }

    public void retirer() {
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrixParJour() {
        return prixParJour;
    }

    public void setPrixParJour(BigDecimal prixParJour) {
        if (prixParJour == null
                || prixParJour.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le prix par jour doit être strictement positif."
            );
        }

        this.prixParJour = prixParJour;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Proprietaire getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(Proprietaire proprietaire) {
        this.proprietaire = proprietaire;
    }
}