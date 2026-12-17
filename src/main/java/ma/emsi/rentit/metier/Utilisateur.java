package ma.emsi.rentit.metier;

public abstract class Utilisateur {

    private Long id;
    private String nom;
    private String email;
    private String motDePasseHash;

    private final Role role;

    protected Utilisateur(Role role) {
        this.role = role;
    }

    protected Utilisateur(Long id, String nom, String email,
                          String motDePasseHash, Role role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.role = role;
    }

    public void modifierProfil(String nom, String email) {
        this.nom = nom;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public Role getRole() {
        return role;
    }
}