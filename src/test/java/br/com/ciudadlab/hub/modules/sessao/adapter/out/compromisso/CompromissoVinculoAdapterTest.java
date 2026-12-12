package br.com.ciudadlab.hub.modules.sessao.adapter.out.compromisso;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ListarCompromissosUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.MarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.domain.model.Categoria;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.CompromissoVinculado;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompromissoVinculoAdapterTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private ListarCompromissosUseCase listarCompromissos;

    @Mock
    private MarcarConclusaoUseCase marcarConclusao;

    private CompromissoVinculoAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new CompromissoVinculoAdapter(listarCompromissos, marcarConclusao);
    }

    private CompromissoDetalhe compromisso(UUID id, Categoria categoria) {
        return new CompromissoDetalhe(id, "Teste", categoria, List.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), null, false, true);
    }

    @Test
    void deveConverterCategoriaEDiasDoCompromissoEncontrado() {
        UUID id = UUID.randomUUID();
        when(listarCompromissos.executar(USUARIO_ID)).thenReturn(List.of(
                compromisso(UUID.randomUUID(), Categoria.ESTUDO), compromisso(id, Categoria.FITNESS)));

        CompromissoVinculado vinculado = adapter.buscarDoUsuario(USUARIO_ID, id).orElseThrow();

        assertThat(vinculado.id()).isEqualTo(id);
        assertThat(vinculado.modulo()).isEqualTo(Modulo.FITNESS);
        assertThat(vinculado.dias()).containsExactlyInAnyOrder(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
    }

    @Test
    void lembreteEOutroNaoTemModuloDeSessao() {
        UUID lembrete = UUID.randomUUID();
        UUID outro = UUID.randomUUID();
        when(listarCompromissos.executar(USUARIO_ID)).thenReturn(List.of(
                compromisso(lembrete, Categoria.LEMBRETE), compromisso(outro, Categoria.OUTRO)));

        assertThat(adapter.buscarDoUsuario(USUARIO_ID, lembrete).orElseThrow().modulo()).isNull();
        assertThat(adapter.buscarDoUsuario(USUARIO_ID, outro).orElseThrow().modulo()).isNull();
    }

    @Test
    void compromissoQueNaoEDoUsuarioDeveRetornarVazio() {
        when(listarCompromissos.executar(USUARIO_ID)).thenReturn(List.of(compromisso(UUID.randomUUID(), Categoria.FITNESS)));

        assertThat(adapter.buscarDoUsuario(USUARIO_ID, UUID.randomUUID())).isEmpty();
    }

    @Test
    void concluirDeveDelegarAoCasoDeUsoDeCompromissos() {
        UUID id = UUID.randomUUID();
        LocalDate dia = LocalDate.of(2026, 12, 11);

        adapter.concluir(USUARIO_ID, id, dia);

        verify(marcarConclusao).executar(USUARIO_ID, id, dia);
    }
}
