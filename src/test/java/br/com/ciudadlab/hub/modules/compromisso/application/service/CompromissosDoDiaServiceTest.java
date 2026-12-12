package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDoDia;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.ConclusaoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.DiasDaSemana;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.THURSDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompromissosDoDiaServiceTest {

    private static final Instant SEXTA_22H30_EM_SAO_PAULO = Instant.parse("2026-12-12T01:30:00Z");
    private static final LocalDate SEXTA = LocalDate.of(2026, 12, 11);
    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    @Mock
    private ConclusaoRepositoryPort conclusaoRepository;

    private CompromissosDoDiaService service;

    @BeforeEach
    void setUp() {
        service = new CompromissosDoDiaService(compromissoRepository, conclusaoRepository,
                Clock.fixed(SEXTA_22H30_EM_SAO_PAULO, ZoneOffset.UTC));
    }

    @Test
    void deveRetornarSomenteOsDoDiaComStatusDeConclusao() {
        Compromisso corrida = CompromissoTestData.corrida(USUARIO_ID);
        Compromisso estudo = CompromissoTestData.compromisso(USUARIO_ID, "Estudo", DiasDaSemana.todos(), LocalTime.of(20, 0));
        Compromisso sabado = CompromissoTestData.compromisso(USUARIO_ID, "Feira", DiasDaSemana.de(SATURDAY), null);
        when(compromissoRepository.listarAtivosPorUsuario(USUARIO_ID)).thenReturn(List.of(corrida, estudo, sabado));
        when(conclusaoRepository.compromissosConcluidosEm(List.of(corrida.getId(), estudo.getId()), SEXTA))
                .thenReturn(Set.of(corrida.getId()));

        List<CompromissoDoDia> resultado = service.executar(USUARIO_ID, SEXTA);

        assertThat(resultado).extracting(CompromissoDoDia::titulo).containsExactly("Corrida", "Estudo");
        assertThat(resultado).extracting(CompromissoDoDia::concluido).containsExactly(true, false);
    }

    @Test
    void semDataDeveUsarOHojeDeSaoPaulo() {
        Compromisso soSexta = CompromissoTestData.compromisso(USUARIO_ID, "Só sexta", DiasDaSemana.de(FRIDAY), null);
        Compromisso soSabado = CompromissoTestData.compromisso(USUARIO_ID, "Só sábado", DiasDaSemana.de(SATURDAY), null);
        when(compromissoRepository.listarAtivosPorUsuario(USUARIO_ID)).thenReturn(List.of(soSexta, soSabado));
        when(conclusaoRepository.compromissosConcluidosEm(anyCollection(), any())).thenReturn(Set.of());

        List<CompromissoDoDia> resultado = service.executar(USUARIO_ID, null);

        assertThat(resultado).extracting(CompromissoDoDia::titulo).containsExactly("Só sexta");
        verify(conclusaoRepository).compromissosConcluidosEm(List.of(soSexta.getId()), SEXTA);
    }

    @Test
    void diaSemCompromissosNaoDeveConsultarConclusoes() {
        Compromisso quinta = CompromissoTestData.compromisso(USUARIO_ID, "Quinta", DiasDaSemana.de(THURSDAY), null);
        when(compromissoRepository.listarAtivosPorUsuario(USUARIO_ID)).thenReturn(List.of(quinta));

        assertThat(service.executar(USUARIO_ID, SEXTA)).isEmpty();
        verifyNoInteractions(conclusaoRepository);
    }
}
