package br.com.ciudadlab.hub.modules.treino.adapter.out.sessao;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoDetalhe;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoRegistrada;
import br.com.ciudadlab.hub.modules.sessao.application.port.out.SessaoRepositoryPort;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Sessao;
import br.com.ciudadlab.hub.modules.sessao.domain.model.TipoSessao;
import br.com.ciudadlab.hub.modules.treino.application.port.out.SessaoDoTreino;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessaoDoTreinoAdapterTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID SESSAO_ID = UUID.randomUUID();
    private static final UUID COMPROMISSO_ID = UUID.randomUUID();
    private static final Instant INICIO = Instant.parse("2026-12-15T19:00:00Z");
    private static final Instant FIM = Instant.parse("2026-12-15T20:10:00Z");

    @Mock
    private RegistrarSessaoUseCase registrarSessao;

    @Mock
    private SessaoRepositoryPort sessaoRepository;

    private Sessao academia(UUID usuarioId) {
        return Sessao.reconstituir(SESSAO_ID, usuarioId, COMPROMISSO_ID, TipoSessao.ACADEMIA, "Treino A · Peito",
                INICIO, FIM, 3900, null, "Pesado", FIM);
    }

    private SessaoDoTreinoAdapter adapter() {
        return new SessaoDoTreinoAdapter(registrarSessao, sessaoRepository);
    }

    @Test
    void registraSempreComoAcademiaSemDistancia() {
        var esperado = new RegistrarSessaoComando(SESSAO_ID, USUARIO_ID, COMPROMISSO_ID, TipoSessao.ACADEMIA,
                "Treino A · Peito", INICIO, FIM, 3900, null, "Pesado");
        when(registrarSessao.executar(esperado))
                .thenReturn(new SessaoRegistrada(SessaoDetalhe.de(academia(USUARIO_ID)), true));

        SessaoDoTreino sessao = adapter().registrarAcademia(SESSAO_ID, USUARIO_ID, COMPROMISSO_ID,
                "Treino A · Peito", INICIO, FIM, 3900, "Pesado");

        assertThat(sessao).isEqualTo(new SessaoDoTreino(SESSAO_ID, "Treino A · Peito", INICIO, FIM, 3900, "Pesado",
                true));
    }

    @Test
    void repassaQuandoASessaoJaExistia() {
        when(registrarSessao.executar(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new SessaoRegistrada(SessaoDetalhe.de(academia(USUARIO_ID)), false));

        assertThat(adapter().registrarAcademia(SESSAO_ID, USUARIO_ID, null, "x", INICIO, FIM, null, null).criada())
                .isFalse();
    }

    @Test
    void buscarSoDevolveSessaoDoUsuario() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.of(academia(UUID.randomUUID())));

        assertThat(adapter().buscar(USUARIO_ID, SESSAO_ID)).isEmpty();
    }

    @Test
    void buscarConverteASessao() {
        when(sessaoRepository.buscarPorId(SESSAO_ID)).thenReturn(Optional.of(academia(USUARIO_ID)));

        assertThat(adapter().buscar(USUARIO_ID, SESSAO_ID)).contains(new SessaoDoTreino(SESSAO_ID,
                "Treino A · Peito", INICIO, FIM, 3900, "Pesado", false));
    }
}
