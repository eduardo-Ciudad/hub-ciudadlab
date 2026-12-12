package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.CompromissoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExcluirCompromissoServiceTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    private ExcluirCompromissoService service;
    private Compromisso corrida;

    @BeforeEach
    void setUp() {
        service = new ExcluirCompromissoService(compromissoRepository);
        corrida = CompromissoTestData.corrida(USUARIO_ID);
    }

    @Test
    void deveExcluirCompromissoDoUsuario() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

        service.executar(USUARIO_ID, corrida.getId());

        verify(compromissoRepository).excluir(corrida);
    }

    @Test
    void naoDeveExcluirCompromissoDeOutroUsuario() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

        assertThatThrownBy(() -> service.executar(UUID.randomUUID(), corrida.getId()))
                .isInstanceOf(CompromissoNaoEncontradoException.class);

        verify(compromissoRepository, never()).excluir(any());
    }
}
