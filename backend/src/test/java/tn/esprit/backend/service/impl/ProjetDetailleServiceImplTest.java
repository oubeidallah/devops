package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    @Test
    void addProjetDetailleSavesAndReturnsEntity() {
        ProjetDetaille detail = ProjetDetaille.builder().technologie("Spring Boot").build();
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertThat(service.addProjetDetaille(detail)).isSameAs(detail);
        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void updateProjetDetailleSavesAndReturnsEntity() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertThat(service.updateProjetDetaille(detail)).isSameAs(detail);
        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void deleteProjetDetailleDeletesById() {
        service.deleteProjetDetaille(1L);

        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleByIdReturnsEntityWhenFound() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));

        assertThat(service.getProjetDetailleById(1L)).isSameAs(detail);
    }

    @Test
    void getProjetDetailleByIdReturnsNullWhenMissing() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getProjetDetailleById(99L)).isNull();
    }

    @Test
    void getAllProjetsDetaillesReturnsRepositoryContent() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail));

        assertThat(service.getAllProjetsDetailles()).containsExactly(detail);
    }

    @Test
    void getProjetDetaillesByProjetFiltersByProjetId() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        when(projetDetailleRepository.findByProjetId(2L)).thenReturn(List.of(detail));

        assertThat(service.getProjetDetaillesByProjet(2L)).containsExactly(detail);
    }

    @Test
    void assignProjetDetailleToProjetLinksBoth() {
        ProjetDetaille detail = ProjetDetaille.builder().id(1L).build();
        Projet projet = Projet.builder().id(2L).build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        ProjetDetaille result = service.assignProjetDetailleToProjet(1L, 2L);

        assertThat(result.getProjet()).isSameAs(projet);
        verify(projetDetailleRepository).save(detail);
    }
}
