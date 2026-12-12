package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.CompromissoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.ConclusaoInvalidaException;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.ConclusaoCompromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarcarConclusaoServiceTest {

    private static final Instant SEXTA_22H30_EM_SAO_PAULO = Instant.parse("2026-12-12T01:30:00Z");
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    @Mock
    private ConclusaoRepositoryPort conclusaoRepository;

    private MarcarConclusaoService service;
    private Compromisso corrida;

    @BeforeEach
    void setUp() {
        service = new MarcarConclusaoService(compromissoRepository, conclusaoRepository,
                Clock.fixed(SEXTA_22H30_EM_SAO_PAULO, ZoneOffset.UTC));
        corrida = CompromissoTestData.corrida(USUARIO_ID);
    }

    @Test
    void deveMarcarComoConcluido() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));
        when(conclusaoRepository.buscar(corrida.getId(), SEXTA)).thenReturn(Optional.empty());

        service.executar(USUARIO_ID, corrida.getId(), SEXTA);

        ArgumentCaptor<ConclusaoCompromisso> captor = ArgumentCaptor.forClass(ConclusaoCompromisso.class);
        verify(conclusaoRepository).salvar(captor.capture());
        assertThat(captor.getValue().getCompromissoId()).isEqualTo(corrida.getId());
        assertThat(captor.getValue().getData()).isEqualTo(SEXTA);
        assertThat(captor.getValue().getConcluidoEm()).isEqualTo(SEXTA_22H30_EM_SAO_PAULO);
    }

    @Test
    void marcarDuasVezesNaoDeveDuplicar() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));
        when(conclusaoRepository.buscar(corrida.getId(), SEXTA))
                .thenReturn(Optional.of(ConclusaoCompromisso.reconstituir(UUID.randomUUID(), corrida.getId(), SEXTA,
                        SEXTA_22H30_EM_SAO_PAULO)));

        service.executar(USUARIO_ID, corrida.getId(), SEXTA);

        verify(conclusaoRepository, never()).salvar(any());
    }

    @Test
    void naoDeveMarcarODiaSeguinteMesmoJaSendoDiaSeguinteEmUtc() {
        Compromisso todoDia = CompromissoTestData.compromisso(USUARIO_ID, "Todo dia", DiasDaSemana.todos(), null);
        when(compromissoRepository.buscarPorId(todoDia.getId())).thenReturn(Optional.of(todoDia));
        when(conclusaoRepository.buscar(todoDia.getId(), SEXTA.plusDays(1))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.executar(USUARIO_ID, todoDia.getId(), SEXTA.plusDays(1)))
                .isInstanceOf(ConclusaoInvalidaException.class);

        verify(conclusaoRepository, never()).salvar(any());
    }

    @Test
    void naoDeveMarcarCompromissoDeOutroUsuario() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

        assertThatThrownBy(() -> service.executar(UUID.randomUUID(), corrida.getId(), SEXTA))
                .isInstanceOf(CompromissoNaoEncontradoException.class);

        verifyNoInteractions(conclusaoRepository);
    }
}
