package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.CompromissoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.ConclusaoCompromisso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DesmarcarConclusaoServiceTest {

    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    @Mock
    private ConclusaoRepositoryPort conclusaoRepository;

    private DesmarcarConclusaoService service;
    private Compromisso corrida;

    @BeforeEach
    void setUp() {
        service = new DesmarcarConclusaoService(compromissoRepository, conclusaoRepository);
        corrida = CompromissoTestData.corrida(USUARIO_ID);
    }

    @Test
    void deveRemoverAConclusao() {
        ConclusaoCompromisso conclusao = ConclusaoCompromisso.reconstituir(UUID.randomUUID(), corrida.getId(), SEXTA,
                Instant.parse("2026-12-11T10:00:00Z"));
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));
        when(conclusaoRepository.buscar(corrida.getId(), SEXTA)).thenReturn(Optional.of(conclusao));

        service.executar(USUARIO_ID, corrida.getId(), SEXTA);

        verify(conclusaoRepository).excluir(conclusao);
    }

    @Test
    void desmarcarDiaNaoConcluidoNaoDeveFalhar() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));
        when(conclusaoRepository.buscar(corrida.getId(), SEXTA)).thenReturn(Optional.empty());

        assertThatCode(() -> service.executar(USUARIO_ID, corrida.getId(), SEXTA)).doesNotThrowAnyException();

        verify(conclusaoRepository, never()).excluir(any());
    }

    @Test
    void naoDeveDesmarcarCompromissoDeOutroUsuario() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

        assertThatThrownBy(() -> service.executar(UUID.randomUUID(), corrida.getId(), SEXTA))
                .isInstanceOf(CompromissoNaoEncontradoException.class);

        verifyNoInteractions(conclusaoRepository);
    }
}
