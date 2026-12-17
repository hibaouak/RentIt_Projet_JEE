package ma.emsi.rentit.metier;

public class Proprietaire extends Utilisateur {

    public Proprietaire() {
        super(Role.PROPRIETAIRE);
    }

    public Proprietaire(Long id, String nom, String email,
                        String motDePasseHash) {
        super(id, nom, email, motDePasseHash, Role.PROPRIETAIRE);
    }
}