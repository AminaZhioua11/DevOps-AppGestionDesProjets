package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetServiceImplTest {

    private final ProjetRepository repository = mock(ProjetRepository.class);
    private final ProjetServiceImpl service = new ProjetServiceImpl(repository);

    @Test
    void renvoieLeProjetQuandIlExiste() {
        Projet projet = mock(Projet.class);
        when(repository.findById(1L)).thenReturn(Optional.of(projet));

        assertSame(projet, service.getProjetById(1L));
    }

    @Test
    void renvoieNullQuandLeProjetEstAbsent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getProjetById(99L));
    }

    @Test
    void transmetLaSuppressionAuRepository() {
        service.deleteProjet(1L);

        verify(repository).deleteById(1L);
    }
}
