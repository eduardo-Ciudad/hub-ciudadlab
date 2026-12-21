package br.com.ciudadlab.hub.modules.anotacao.domain.model;

import br.com.ciudadlab.hub.modules.anotacao.domain.exception.AnotacaoInvalidaException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnotacaoTest {

    private static final Instant AGORA = Instant.parse("2026-12-20T20:00:00Z");
    private static final UUID USUARIO_ID = UUID.randomUUID();

    private static Anotacao aberta(Instant lembrarEm) {
        return Anotacao.reconstituir(UUID.randomUUID(), USUARIO_ID, "Comprar whey", lembrarEm, null,
                AGORA.minus(Duration.ofDays(2)), AGORA.minus(Duration.ofDays(2)));
    }

    @Nested
    class Criar {

        @Test
        void deveCriarComTextoLimpoESemLembrete() {
            Anotacao anotacao = Anotacao.nova(USUARIO_ID, "  Ligar para o cliente  ", null, AGORA);

            assertThat(anotacao.getId()).isNotNull();
            assertThat(anotacao.isNew()).isTrue();
            assertThat(anotacao.getTexto()).isEqualTo("Ligar para o cliente");
            assertThat(anotacao.getLembrarEm()).isNull();
            assertThat(anotacao.estaConcluida()).isFalse();
            assertThat(anotacao.getCriadoEm()).isEqualTo(AGORA);
            assertThat(anotacao.getAtualizadoEm()).isEqualTo(AGORA);
        }

        @Test
        void deveCriarComLembreteFuturo() {
            Instant amanha = AGORA.plus(Duration.ofDays(1));

            assertThat(Anotacao.nova(USUARIO_ID, "Prova", amanha, AGORA).getLembrarEm()).isEqualTo(amanha);
        }

        @Test
        void naoDeveCriarSemTexto() {
            assertThatThrownBy(() -> Anotacao.nova(USUARIO_ID, "   ", null, AGORA))
                    .isInstanceOf(AnotacaoInvalidaException.class)
                    .hasMessage("Texto é obrigatório");
            assertThatThrownBy(() -> Anotacao.nova(USUARIO_ID, null, null, AGORA))
                    .isInstanceOf(AnotacaoInvalidaException.class);
        }

        @Test
        void deveAceitarTextoNoLimiteERecusarAcima() {
            assertThatCode(() -> Anotacao.nova(USUARIO_ID, "a".repeat(1000), null, AGORA)).doesNotThrowAnyException();
            assertThatThrownBy(() -> Anotacao.nova(USUARIO_ID, "a".repeat(1001), null, AGORA))
                    .isInstanceOf(AnotacaoInvalidaException.class)
                    .hasMessage("Texto deve ter no máximo 1000 caracteres");
        }

        @Test
        void naoDeveCriarComLembreteNoPassado() {
            assertThatThrownBy(() -> Anotacao.nova(USUARIO_ID, "Prova", AGORA.minus(Duration.ofMinutes(2)), AGORA))
                    .isInstanceOf(AnotacaoInvalidaException.class)
                    .hasMessage("O lembrete não pode estar no passado");
        }

        @Test
        void deveAceitarLembreteDentroDaToleranciaDoRelogio() {
            assertThatCode(() -> Anotacao.nova(USUARIO_ID, "Agora", AGORA.minus(Duration.ofSeconds(30)), AGORA))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    class Editar {

        @Test
        void deveEditarTextoELembreteEAtualizarData() {
            Anotacao anotacao = aberta(null);
            Instant depois = AGORA.plus(Duration.ofHours(3));

            anotacao.editar(" Comprar creatina ", depois, AGORA);

            assertThat(anotacao.getTexto()).isEqualTo("Comprar creatina");
            assertThat(anotacao.getLembrarEm()).isEqualTo(depois);
            assertThat(anotacao.getAtualizadoEm()).isEqualTo(AGORA);
        }

        @Test
        void deveManterLembreteAntigoAoEditarSoOTexto() {
            Instant ontem = AGORA.minus(Duration.ofDays(1));
            Anotacao anotacao = aberta(ontem);

            anotacao.editar("Comprar whey e creatina", ontem, AGORA);

            assertThat(anotacao.getLembrarEm()).isEqualTo(ontem);
        }

        @Test
        void naoDeveTrocarParaLembreteNoPassado() {
            Anotacao anotacao = aberta(null);

            assertThatThrownBy(() -> anotacao.editar("Texto", AGORA.minus(Duration.ofHours(1)), AGORA))
                    .isInstanceOf(AnotacaoInvalidaException.class)
                    .hasMessage("O lembrete não pode estar no passado");
        }

        @Test
        void devePermitirRemoverLembrete() {
            Anotacao anotacao = aberta(AGORA.plus(Duration.ofHours(1)));

            anotacao.editar("Texto", null, AGORA);

            assertThat(anotacao.getLembrarEm()).isNull();
        }

        @Test
        void naoDeveEditarComTextoVazio() {
            Anotacao anotacao = aberta(null);

            assertThatThrownBy(() -> anotacao.editar(" ", null, AGORA)).isInstanceOf(AnotacaoInvalidaException.class);
            assertThat(anotacao.getTexto()).isEqualTo("Comprar whey");
        }
    }

    @Nested
    class Conclusao {

        @Test
        void deveConcluir() {
            Anotacao anotacao = aberta(null);

            anotacao.concluir(AGORA);

            assertThat(anotacao.estaConcluida()).isTrue();
            assertThat(anotacao.getConcluidaEm()).isEqualTo(AGORA);
            assertThat(anotacao.getAtualizadoEm()).isEqualTo(AGORA);
        }

        @Test
        void concluirDuasVezesDeveManterAPrimeiraData() {
            Anotacao anotacao = aberta(null);
            anotacao.concluir(AGORA);

            anotacao.concluir(AGORA.plus(Duration.ofHours(1)));

            assertThat(anotacao.getConcluidaEm()).isEqualTo(AGORA);
            assertThat(anotacao.getAtualizadoEm()).isEqualTo(AGORA);
        }

        @Test
        void reabrirDeveLimparConclusao() {
            Anotacao anotacao = aberta(null);
            anotacao.concluir(AGORA);
            Instant depois = AGORA.plus(Duration.ofMinutes(5));

            anotacao.reabrir(depois);

            assertThat(anotacao.estaConcluida()).isFalse();
            assertThat(anotacao.getConcluidaEm()).isNull();
            assertThat(anotacao.getAtualizadoEm()).isEqualTo(depois);
        }

        @Test
        void reabrirAnotacaoAbertaNaoDeveAlterarNada() {
            Anotacao anotacao = aberta(null);
            Instant atualizadoAntes = anotacao.getAtualizadoEm();

            anotacao.reabrir(AGORA);

            assertThat(anotacao.getAtualizadoEm()).isEqualTo(atualizadoAntes);
        }
    }

    @Test
    void deveIdentificarDono() {
        Anotacao anotacao = aberta(null);

        assertThat(anotacao.pertenceA(USUARIO_ID)).isTrue();
        assertThat(anotacao.pertenceA(UUID.randomUUID())).isFalse();
    }
}
