package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

/** Données acceptées par l'API pour une équipe. */
public record EquipeRequest(Long id, String nom, String specialite, EntrepriseRequest entreprise) {

    public Equipe toEntity() {
        Equipe equipe = new Equipe();
        equipe.setId(id);
        equipe.setNom(nom);
        equipe.setSpecialite(specialite);
        if (entreprise != null) {
            Entreprise reference = entreprise.toEntity();
            equipe.setEntreprise(reference);
        }
        return equipe;
    }
}
