package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl service;

    @Test
    void addEquipeSavesAndReturnsEntity() {
        Equipe equipe = Equipe.builder().nom("DevOps").build();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertThat(service.addEquipe(equipe)).isSameAs(equipe);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void updateEquipeSavesAndReturnsEntity() {
        Equipe equipe = Equipe.builder().id(1L).nom("DevOps").build();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertThat(service.updateEquipe(equipe)).isSameAs(equipe);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void deleteEquipeDeletesById() {
        service.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeByIdReturnsEntityWhenFound() {
        Equipe equipe = Equipe.builder().id(1L).build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));

        assertThat(service.getEquipeById(1L)).isSameAs(equipe);
    }

    @Test
    void getEquipeByIdReturnsNullWhenMissing() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getEquipeById(99L)).isNull();
    }

    @Test
    void getAllEquipesReturnsRepositoryContent() {
        Equipe equipe = Equipe.builder().id(1L).build();
        when(equipeRepository.findAll()).thenReturn(List.of(equipe));

        assertThat(service.getAllEquipes()).containsExactly(equipe);
    }

    @Test
    void getEquipesByEntrepriseFiltersByEntrepriseId() {
        Equipe equipe = Equipe.builder().id(1L).build();
        when(equipeRepository.findByEntrepriseId(2L)).thenReturn(List.of(equipe));

        assertThat(service.getEquipesByEntreprise(2L)).containsExactly(equipe);
    }

    @Test
    void assignEquipeToEntrepriseLinksBoth() {
        Equipe equipe = Equipe.builder().id(1L).build();
        Entreprise entreprise = Entreprise.builder().id(2L).build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = service.assignEquipeToEntreprise(1L, 2L);

        assertThat(result.getEntreprise()).isSameAs(entreprise);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void assignEquipeToProjetAddsProjet() {
        // Le constructeur initialise la liste des projets, contrairement au builder
        Equipe equipe = new Equipe();
        Projet projet = Projet.builder().id(3L).build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = service.assignEquipeToProjet(1L, 3L);

        assertThat(result.getProjets()).containsExactly(projet);
        verify(equipeRepository).save(equipe);
    }
}
