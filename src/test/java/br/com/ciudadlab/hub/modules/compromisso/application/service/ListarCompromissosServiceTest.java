package br.com.ciudadlab.hub.modules.compromisso.application.service;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissoDetalhe;
import br.com.ciudadlab.hub.modules.compromisso.application.port.out.CompromissoRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListarCompromissosServiceTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    @Test
    void deveListarOsCompromissosDoUsuario() {
        when(compromissoRepository.listarPorUsuario(USUARIO_ID)).thenReturn(List.of(CompromissoTestData.corrida(USUARIO_ID)));

        List<CompromissoDetalhe> resultado = new ListarCompromissosService(compromissoRepository).executar(USUARIO_ID);

        assertThat(resultado).extracting(CompromissoDetalhe::titulo).containsExactly("Corrida");
    }
}
