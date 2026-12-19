package ma.emsi.rentit.service;

import ma.emsi.rentit.dao.AdministrateurDAO;
import ma.emsi.rentit.metier.Administrateur;
import ma.emsi.rentit.metier.Litige;
import ma.emsi.rentit.metier.Role;
import ma.emsi.rentit.metier.Utilisateur;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import ma.emsi.rentit.metier.Annonce;
import java.util.Locale;
import ma.emsi.rentit.metier.Reservation;
import ma.emsi.rentit.metier.StatutReservation;
import ma.emsi.rentit.metier.Avis;

public class AdministrateurService {

    private final AdministrateurDAO administrateurDAO =
            new AdministrateurDAO();

    // Statistiques globales
    public Map<String, Long> consulterStatistiques(
            Utilisateur utilisateur)
            throws SQLException {

        verifierAdministrateur(utilisateur);

        return administrateurDAO.chargerStatistiques();
    }

    // Consulter tous les litiges
    public List<Litige> consulterLitiges(
            Utilisateur utilisateur)
            throws SQLException {

        verifierAdministrateur(utilisateur);

        return administrateurDAO.listerLitiges();
    }

    // Clôturer un litige
    public void cloturerLitige(
            Utilisateur utilisateur,
            Long litigeId)
            throws SQLException {

        verifierAdministrateur(utilisateur);

        if (litigeId == null || litigeId <= 0) {

            throw new IllegalArgumentException(
                    "Identifiant du litige invalide."
            );
        }

        if (!administrateurDAO.cloturerLitige(litigeId)) {

            throw new IllegalArgumentException(
                    "Litige introuvable ou déjà clôturé."
            );
        }
    }

    // Vérification des droits
    private void verifierAdministrateur(
            Utilisateur utilisateur) {

        if (!(utilisateur instanceof Administrateur)
                || utilisateur.getRole() != Role.ADMIN
                || utilisateur.getId() == null) {

            throw new IllegalArgumentException(
                    "Accès réservé aux administrateurs."
            );
        }
    }
    // Consulter et rechercher les annonces
    public List<Annonce> consulterAnnonces(
            Utilisateur utilisateur,
            String motCle,
            String statut)
            throws SQLException {

        verifierAdministrateur(utilisateur);

        String recherche = motCle == null
                ? ""
                : motCle.trim().toLowerCase(Locale.ROOT);

        if (recherche.length() > 200) {

            throw new IllegalArgumentException(
                    "Le mot-clé est trop long."
            );
        }

        return administrateurDAO.listerAnnonces()
                .stream()
                .filter(a -> {

                    boolean correspondRecherche =
                            recherche.isEmpty()

                                    || a.getTitre()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(recherche)

                                    || a.getProprietaire().getNom()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(recherche);

                    boolean correspondStatut =
                            (!"ACTIVE".equals(statut)
                                    && !"INACTIVE".equals(statut))

                                    || ("ACTIVE".equals(statut)
                                    && a.isActive())

                                    || ("INACTIVE".equals(statut)
                                    && !a.isActive());

                    return correspondRecherche
                            && correspondStatut;

                })
                .toList();
    }

    // Activer ou désactiver une annonce
    public void modifierEtatAnnonce(
            Utilisateur utilisateur,
            Long annonceId,
            boolean active)
            throws SQLException {

        verifierAdministrateur(utilisateur);

        if (annonceId == null || annonceId <= 0) {

            throw new IllegalArgumentException(
                    "Identifiant de l'annonce invalide."
            );
        }

        if (!administrateurDAO.modifierEtatAnnonce(
                annonceId, active)) {

            throw new IllegalArgumentException(
                    "Annonce introuvable."
            );
        }
    }
    public List<Map<String, Object>> consulterUtilisateurs(
            Utilisateur administrateur,
            String motCle,
            String role,
            String statut)
            throws SQLException {

        verifierAdministrateur(administrateur);

        String recherche = motCle == null
                ? ""
                : motCle.trim().toLowerCase(Locale.ROOT);

        if (recherche.length() > 200) {

            throw new IllegalArgumentException(
                    "Le mot-clé est trop long."
            );
        }

        return administrateurDAO.listerUtilisateurs()
                .stream()
                .filter(u -> {

                    boolean correspondRecherche =
                            recherche.isEmpty()

                                    || u.getNom()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(recherche)

                                    || u.getEmail()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(recherche);

                    boolean correspondRole =
                            role == null
                                    || role.isBlank()
                                    || "TOUS".equals(role)
                                    || u.getRole().name().equals(role);

                    boolean correspondStatut =
                            (!"ACTIF".equals(statut)
                                    && !"SUSPENDU".equals(statut))

                                    || ("ACTIF".equals(statut)
                                    && u.isActif())

                                    || ("SUSPENDU".equals(statut)
                                    && !u.isActif());

                    return correspondRecherche
                            && correspondRole
                            && correspondStatut;

                })
                .map(u -> Map.<String, Object>of(
                        "id", u.getId(),
                        "nom", u.getNom(),
                        "email", u.getEmail(),
                        "role", u.getRole().name(),
                        "actif", u.isActif()
                ))
                .toList();
    }

    public void modifierEtatUtilisateur(
            Utilisateur administrateur,
            Long utilisateurId,
            boolean actif)
            throws SQLException {

        verifierAdministrateur(administrateur);

        if (utilisateurId == null || utilisateurId <= 0) {

            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }

        if (!administrateurDAO.modifierEtatUtilisateur(
                utilisateurId, actif)) {

            throw new IllegalArgumentException(
                    "Utilisateur introuvable ou compte protégé."
            );
        }

    }
    public List<Reservation> consulterReservations(
            Utilisateur administrateur,
            String motCle,
            String statut)
            throws SQLException {

        verifierAdministrateur(administrateur);

        String recherche = motCle == null
                ? ""
                : motCle.trim().toLowerCase(Locale.ROOT);

        if (recherche.length() > 200) {

            throw new IllegalArgumentException(
                    "Mot-clé trop long."
            );
        }

        StatutReservation filtre = null;

        if (statut != null
                && !statut.isBlank()
                && !"TOUS".equals(statut)) {

            filtre = StatutReservation.valueOf(statut);
        }

        StatutReservation statutFinal = filtre;

        return administrateurDAO.listerReservations()
                .stream()
                .filter(r -> {

                    boolean correspondRecherche =
                            recherche.isEmpty()

                                    || r.getAnnonce().getTitre()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(recherche)

                                    || r.getLocataire().getNom()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(recherche)

                                    || r.getAnnonce().getProprietaire()
                                    .getNom()
                                    .toLowerCase(Locale.ROOT)
                                    .contains(recherche)

                                    || r.getId().toString().equals(recherche);

                    boolean correspondStatut =
                            statutFinal == null
                                    || r.getStatut() == statutFinal;

                    return correspondRecherche
                            && correspondStatut;
                })
                .toList();
    }
    // Consulter et filtrer les avis
    public List<Avis> consulterAvis(
            Utilisateur administrateur,
            String statut)
            throws SQLException {

        verifierAdministrateur(administrateur);

        return administrateurDAO.listerAvis()
                .stream()
                .filter(a ->

                        (!"VISIBLE".equals(statut)
                                && !"MASQUE".equals(statut))

                                || ("VISIBLE".equals(statut)
                                && a.isVisible())

                                || ("MASQUE".equals(statut)
                                && !a.isVisible())
                )
                .toList();
    }

    // Modifier la visibilité d'un avis
    public void modifierVisibiliteAvis(
            Utilisateur administrateur,
            Long avisId,
            boolean visible)
            throws SQLException {

        verifierAdministrateur(administrateur);

        if (avisId == null || avisId <= 0) {

            throw new IllegalArgumentException(
                    "Identifiant de l'avis invalide."
            );
        }

        if (!administrateurDAO.modifierVisibiliteAvis(
                avisId,
                visible)) {

            throw new IllegalArgumentException(
                    "Avis introuvable."
            );
        }
    }
    public List<Reservation> consulterReservationsRecentes(
            Utilisateur administrateur)
            throws SQLException {

        verifierAdministrateur(administrateur);

        return administrateurDAO.listerReservationsRecentes();
    }
}