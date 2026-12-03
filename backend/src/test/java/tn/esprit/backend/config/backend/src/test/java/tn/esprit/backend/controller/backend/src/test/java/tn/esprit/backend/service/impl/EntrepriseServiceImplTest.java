package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl service;

    @Test
    void addEntrepriseSavesAndReturnsEntity() {
        Entreprise entreprise = Entreprise.builder().nom("Esprit").build();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        assertThat(service.addEntreprise(entreprise)).isSameAs(entreprise);
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void updateEntrepriseSavesAndReturnsEntity() {
        Entreprise entreprise = Entreprise.builder().id(1L).nom("Esprit").build();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        assertThat(service.updateEntreprise(entreprise)).isSameAs(entreprise);
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void deleteEntrepriseDeletesById() {
        service.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseByIdReturnsEntityWhenFound() {
        Entreprise entreprise = Entreprise.builder().id(1L).build();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        assertThat(service.getEntrepriseById(1L)).isSameAs(entreprise);
    }

    @Test
    void getEntrepriseByIdReturnsNullWhenMissing() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.getEntrepriseById(99L)).isNull();
    }

    @Test
    void getAllEntreprisesReturnsRepositoryContent() {
        Entreprise entreprise = Entreprise.builder().id(1L).build();
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise));

        assertThat(service.getAllEntreprises()).containsExactly(entreprise);
    }
}
