package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tn.esprit.backend.dto.EntrepriseRequest;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.dto.ProjetDetailleRequest;
import tn.esprit.backend.dto.ProjetRequest;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetDetailleService;
import tn.esprit.backend.service.IProjetService;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Vérifie la conversion des requêtes en entités par les contrôleurs. */
class RequestMappingTest {

    @Test
    void entrepriseAddIgnoresIdAndUpdateKeepsIt() {
        IEntrepriseService service = mock(IEntrepriseService.class);
        EntrepriseController controller = new EntrepriseController(service);
        EntrepriseRequest request = new EntrepriseRequest(5L, "Esprit", "Tunis");

        controller.addEntreprise(request);
        controller.updateEntreprise(request);

        ArgumentCaptor<Entreprise> added = ArgumentCaptor.forClass(Entreprise.class);
        ArgumentCaptor<Entreprise> updated = ArgumentCaptor.forClass(Entreprise.class);
        verify(service).addEntreprise(added.capture());
        verify(service).updateEntreprise(updated.capture());
        assertNull(added.getValue().getId());
        assertEquals(5L, updated.getValue().getId());
        assertEquals("Esprit", updated.getValue().getNom());
        assertEquals("Tunis", updated.getValue().getAdresse());
    }

    @Test
    void equipeKeepsItsEntrepriseReference() {
        IEquipeService service = mock(IEquipeService.class);
        EquipeController controller = new EquipeController(service);
        EquipeRequest request = new EquipeRequest(5L, "Alpha", "DevOps",
                new EntrepriseRequest(2L, null, null));

        controller.addEquipe(request);
        controller.updateEquipe(new EquipeRequest(5L, "Alpha", "DevOps", null));

        ArgumentCaptor<Equipe> added = ArgumentCaptor.forClass(Equipe.class);
        ArgumentCaptor<Equipe> updated = ArgumentCaptor.forClass(Equipe.class);
        verify(service).addEquipe(added.capture());
        verify(service).updateEquipe(updated.capture());
        assertNull(added.getValue().getId());
        assertEquals(2L, added.getValue().getEntreprise().getId());
        assertEquals("DevOps", added.getValue().getSpecialite());
        assertEquals(5L, updated.getValue().getId());
        assertNull(updated.getValue().getEntreprise());
    }

    @Test
    void projetAddIgnoresIdAndUpdateKeepsIt() {
        IProjetService service = mock(IProjetService.class);
        ProjetController controller = new ProjetController(service);
        ProjetRequest request = new ProjetRequest(5L, "Pipeline");

        controller.addProjet(request);
        controller.updateProjet(request);

        ArgumentCaptor<Projet> added = ArgumentCaptor.forClass(Projet.class);
        ArgumentCaptor<Projet> updated = ArgumentCaptor.forClass(Projet.class);
        verify(service).addProjet(added.capture());
        verify(service).updateProjet(updated.capture());
        assertNull(added.getValue().getId());
        assertEquals(5L, updated.getValue().getId());
        assertEquals("Pipeline", updated.getValue().getSujet());
    }

    @Test
    void projetDetailleCopiesAllFields() {
        IProjetDetailleService service = mock(IProjetDetailleService.class);
        ProjetDetailleController controller = new ProjetDetailleController(service);
        LocalDate date = LocalDate.of(2026, 1, 15);
        ProjetDetailleRequest request = new ProjetDetailleRequest(5L, "CI/CD", "Jenkins", 100.0, date);

        controller.addProjetDetaille(request);
        controller.updateProjetDetaille(request);

        ArgumentCaptor<ProjetDetaille> added = ArgumentCaptor.forClass(ProjetDetaille.class);
        ArgumentCaptor<ProjetDetaille> updated = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(service).addProjetDetaille(added.capture());
        verify(service).updateProjetDetaille(updated.capture());
        assertNull(added.getValue().getId());
        assertEquals(5L, updated.getValue().getId());
        assertEquals("CI/CD", updated.getValue().getDescription());
        assertEquals("Jenkins", updated.getValue().getTechnologie());
        assertEquals(100.0, updated.getValue().getCoutProvisoire());
        assertEquals(date, updated.getValue().getDateDebut());
    }
}
