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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlterarStatusCompromissoServiceTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();

    @Mock
    private CompromissoRepositoryPort compromissoRepository;

    private AlterarStatusCompromissoService service;
    private Compromisso corrida;

    @BeforeEach
    void setUp() {
        service = new AlterarStatusCompromissoService(compromissoRepository);
        corrida = CompromissoTestData.corrida(USUARIO_ID);
    }

    @Test
    void deveDesativarEReativar() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));
        when(compromissoRepository.salvar(corrida)).thenReturn(corrida);

        assertThat(service.executar(USUARIO_ID, corrida.getId(), false).ativo()).isFalse();
        assertThat(service.executar(USUARIO_ID, corrida.getId(), true).ativo()).isTrue();
    }

    @Test
    void naoDeveAlterarCompromissoDeOutroUsuario() {
        when(compromissoRepository.buscarPorId(corrida.getId())).thenReturn(Optional.of(corrida));

        assertThatThrownBy(() -> service.executar(UUID.randomUUID(), corrida.getId(), false))
                .isInstanceOf(CompromissoNaoEncontradoException.class);

        assertThat(corrida.isAtivo()).isTrue();
    }
}
