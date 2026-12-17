package ma.emsi.rentit.metier;

import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;

@Entity
@DiscriminatorValue("LOCATAIRE")
public class Locataire extends Utilisateur {

    public Locataire() {
        super(Role.LOCATAIRE);
    }

    public Locataire(Long id, String nom, String email,
                     String motDePasseHash) {

        super(id, nom, email, motDePasseHash, Role.LOCATAIRE);
    }
}