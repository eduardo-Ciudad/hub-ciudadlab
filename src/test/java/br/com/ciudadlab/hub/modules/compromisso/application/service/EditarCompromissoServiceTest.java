package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.EditarCompromissoComando;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import br.com.ciudadlab.hub.modules.compromisso.domain.exception.CompromissoNaoEncontradoException;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Compromisso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static java.time.DayOfWeek.SATURDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EditarCompromissoServiceTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    private EditarCompromissoService service;
    private Compromisso corrida;

    @BeforeEach
    void setUp() {
        service = new EditarCompromissoService(compromissoRepository);
        corrida = CompromissoTestData.corrida(USUARIO_ID);
    }

    @Test
    void deveEditarCompromissoDoUsuario() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));
        when(compromissoRepository.salvar(corrida)).thenReturn(corrida);

        CompromissoDetalhe detalhe = service.executar(new EditarCompromissoComando(USUARIO_ID, corrida.getId(),
                "Corrida longa", Categoria.FITNESS, Set.of(SATURDAY), LocalTime.of(7, 0), false));

        assertThat(detalhe.titulo()).isEqualTo("Corrida longa");
        assertThat(detalhe.dias()).containsExactly(SATURDAY);
        assertThat(detalhe.notificar()).isFalse();
    }

    @Test
    void deveRetornarNaoEncontradoParaCompromissoDeOutroUsuario() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

        assertThatThrownBy(() -> service.executar(new EditarCompromissoComando(UUID.randomUUID(), corrida.getId(),
                "Invasão", Categoria.OUTRO, Set.of(SATURDAY), null, false)))
                .isInstanceOf(CompromissoNaoEncontradoException.class);

        verify(compromissoRepository, never()).salvar(any());
        assertThat(corrida.getTitulo()).isEqualTo("Corrida");
    }
}
