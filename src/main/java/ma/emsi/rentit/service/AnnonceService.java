package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.AnnonceDAO;
import ma.emsi.rentit.metier.Annonce;
import ma.emsi.rentit.metier.Proprietaire;
import ma.emsi.rentit.metier.Utilisateur;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

public class AnnonceService {

    private final AnnonceDAO annonceDAO = new AnnonceDAO();

    // Ajout sans photo : compatibilite avec les anciens appels.
    public Annonce ajouter(Utilisateur utilisateur,
                           String titre,
                           String description,
                           BigDecimal prixParJour)
            throws SQLException {

        return ajouter(
                utilisateur,
                titre,
                description,
                prixParJour,
                null
        );
    }

    // Ajout avec photo.
    public Annonce ajouter(Utilisateur utilisateur,
                           String titre,
                           String description,
                           BigDecimal prixParJour,
                           String photo)
            throws SQLException {

        Proprietaire proprietaire = verifierProprietaire(utilisateur);

        verifierTextes(titre, description);
        BigDecimal prix = verifierPrix(prixParJour);

        Annonce annonce = new Annonce(
                null,
                titre.trim(),
                description.trim(),
                prix,
                proprietaire
        );

        annonce.setPhoto(photo);

        annonceDAO.ajouter(annonce);

        return annonce;
    }

    // Modification sans changement de photo.
    public void modifier(Utilisateur utilisateur,
                         Long annonceId,
                         String titre,
                         String description,
                         BigDecimal prixParJour)
            throws SQLException {

        modifier(
                utilisateur,
                annonceId,
                titre,
                description,
                prixParJour,
                null
        );
    }

    // Modification avec une nouvelle photo facultative.
    public void modifier(Utilisateur utilisateur,
                         Long annonceId,
                         String titre,
                         String description,
                         BigDecimal prixParJour,
                         String nouvellePhoto)
            throws SQLException {

        Proprietaire proprietaire = verifierProprietaire(utilisateur);

        Annonce annonce = chargerAnnonce(annonceId);
        verifierAppartenance(annonce, proprietaire);

        verifierTextes(titre, description);
        BigDecimal prix = verifierPrix(prixParJour);

        annonce.modifier(
                titre.trim(),
                description.trim(),
                prix
        );

        // Conserver l'ancienne photo si aucun fichier n'est fourni.
        if (nouvellePhoto != null) {
            annonce.setPhoto(nouvellePhoto);
        }

        annonceDAO.modifier(annonce);
    }

    public void retirer(Utilisateur utilisateur, Long annonceId)
            throws SQLException {

        Proprietaire proprietaire = verifierProprietaire(utilisateur);

        Annonce annonce = chargerAnnonce(annonceId);
        verifierAppartenance(annonce, proprietaire);

        annonceDAO.retirer(annonceId, proprietaire.getId());
    }

    public List<Annonce> consulterCatalogue() throws SQLException {
        return annonceDAO.listerActives();
    }

    public Annonce consulterAnnonce(Long annonceId)
            throws SQLException {

        Annonce annonce = chargerAnnonce(annonceId);

        if (!annonce.isActive()) {
            throw new IllegalArgumentException(
                    "Cette annonce n'est plus disponible."
            );
        }

        return annonce;
    }

    public List<Annonce> consulterMesAnnonces(Utilisateur utilisateur)
            throws SQLException {

        Proprietaire proprietaire = verifierProprietaire(utilisateur);

        return annonceDAO.listerParProprietaire(
                proprietaire.getId()
        );
    }

    public Annonce consulterMonAnnonce(Utilisateur utilisateur,
                                       Long annonceId)
            throws SQLException {

        Proprietaire proprietaire = verifierProprietaire(utilisateur);

        Annonce annonce = chargerAnnonce(annonceId);
        verifierAppartenance(annonce, proprietaire);

        return annonce;
    }

    private Proprietaire verifierProprietaire(Utilisateur utilisateur) {

        if (!(utilisateur instanceof Proprietaire)
                || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Vous devez être connecté en tant que propriétaire."
            );
        }

        return (Proprietaire) utilisateur;
    }

    private Annonce chargerAnnonce(Long annonceId)
            throws SQLException {

        if (annonceId == null || annonceId <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'annonce est invalide."
            );
        }

        Annonce annonce = annonceDAO.trouverParId(annonceId);

        if (annonce == null) {
            throw new IllegalArgumentException(
                    "Cette annonce n'existe pas."
            );
        }

        return annonce;
    }

    private void verifierAppartenance(Annonce annonce,
                                      Proprietaire proprietaire) {

        if (!proprietaire.getId().equals(
                annonce.getProprietaire().getId())) {

            throw new IllegalArgumentException(
                    "Vous pouvez gérer uniquement vos propres annonces."
            );
        }
    }

    private void verifierTextes(String titre, String description) {

        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException(
                    "Le titre est obligatoire."
            );
        }

        if (titre.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Le titre ne doit pas dépasser 150 caractères."
            );
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "La description est obligatoire."
            );
        }
    }

    private BigDecimal verifierPrix(BigDecimal prix) {

        if (prix == null || prix.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le prix doit être strictement positif."
            );
        }

        BigDecimal prixValide;

        try {
            prixValide = prix.setScale(2, RoundingMode.UNNECESSARY);

        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Le prix doit comporter au maximum deux décimales."
            );
        }

        if (prixValide.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "Le prix dépasse le montant maximal autorisé."
            );
        }

        return prixValide;
    }

    public List<Annonce> rechercherAnnonces(
            String motCle,
            BigDecimal prixMin,
            BigDecimal prixMax,
            String tri)
            throws SQLException {

        if (motCle != null) {
            motCle = motCle.trim();

            if (motCle.length() > 200) {
                throw new IllegalArgumentException(
                        "Le mot-clé est trop long."
                );
            }
        }

        if (prixMin != null
                && prixMin.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Le prix minimum ne peut pas être négatif."
            );
        }

        if (prixMax != null
                && prixMax.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Le prix maximum ne peut pas être négatif."
            );
        }

        if (prixMin != null && prixMax != null
                && prixMin.compareTo(prixMax) > 0) {

            throw new IllegalArgumentException(
                    "Le prix minimum doit être inférieur "
                            + "ou égal au prix maximum."
            );
        }

        if (tri == null || tri.isBlank()) {
            tri = "normal";
        }

        if (!"normal".equals(tri)
                && !"asc".equals(tri)
                && !"desc".equals(tri)) {

            throw new IllegalArgumentException(
                    "Type de tri invalide."
            );
        }

        return annonceDAO.rechercher(
                motCle,
                prixMin,
                prixMax,
                tri
        );
    }
}