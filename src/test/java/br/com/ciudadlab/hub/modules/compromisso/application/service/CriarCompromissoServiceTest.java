package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoComando;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.DiasDaSemanaInvalidoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.NotificacaoSemHorarioException;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CriarCompromissoServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-11T15:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    private CriarCompromissoService service;

    @BeforeEach
    void setUp() {
        service = new CriarCompromissoService(compromissoRepository, Clock.fixed(AGORA, ZoneOffset.UTC));
    }

    @Test
    void deveCriarCompromissoComDiasEmOrdem() {
        when(compromissoRepository.salvar(any(Compromisso.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        CompromissoDetalhe detalhe = service.executar(new CriarCompromissoComando(USUARIO_ID, "Corrida",
                Categoria.FITNESS, Set.of(FRIDAY, MONDAY, WEDNESDAY), LocalTime.of(6, 30), true));

        ArgumentCaptor<Compromisso> captor = ArgumentCaptor.forClass(Compromisso.class);
        verify(compromissoRepository).salvar(captor.capture());

        assertThat(captor.getValue().getUsuarioId()).isEqualTo(USUARIO_ID);
        assertThat(captor.getValue().getCriadoEm()).isEqualTo(AGORA);
        assertThat(detalhe.titulo()).isEqualTo("Corrida");
        assertThat(detalhe.dias()).containsExactly(MONDAY, WEDNESDAY, FRIDAY);
        assertThat(detalhe.horario()).isEqualTo(LocalTime.of(6, 30));
        assertThat(detalhe.notificar()).isTrue();
        assertThat(detalhe.ativo()).isTrue();
    }

    @Test
    void naoDeveSalvarSemDias() {
        assertThatThrownBy(() -> service.executar(new CriarCompromissoComando(USUARIO_ID, "Corrida",
                Categoria.FITNESS, Set.of(), null, false)))
                .isInstanceOf(DiasDaSemanaInvalidoException.class);

        verifyNoInteractions(compromissoRepository);
    }

    @Test
    void naoDeveSalvarNotificacaoSemHorario() {
        assertThatThrownBy(() -> service.executar(new CriarCompromissoComando(USUARIO_ID, "AWS Builder Center",
                Categoria.LEMBRETE, Set.of(MONDAY), null, true)))
                .isInstanceOf(NotificacaoSemHorarioException.class);

        verifyNoInteractions(compromissoRepository);
    }
}
