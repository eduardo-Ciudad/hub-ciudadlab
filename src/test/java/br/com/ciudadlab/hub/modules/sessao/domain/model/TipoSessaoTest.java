package br.com.ciudadlab.hub.modules.sessao.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TipoSessaoTest {

    @Test
    void cadaTipoDevePertencerAoSeuModulo() {
        assertThat(TipoSessao.CORRIDA.modulo()).isEqualTo(Modulo.FITNESS);
        assertThat(TipoSessao.ACADEMIA.modulo()).isEqualTo(Modulo.FITNESS);
        assertThat(TipoSessao.OUTRO_TREINO.modulo()).isEqualTo(Modulo.FITNESS);
        assertThat(TipoSessao.ESTUDO.modulo()).isEqualTo(Modulo.ESTUDO);
    }

    @Test
    void somenteCorridaAceitaDistancia() {
        assertThat(TipoSessao.CORRIDA.aceitaDistancia()).isTrue();
        assertThat(TipoSessao.ACADEMIA.aceitaDistancia()).isFalse();
        assertThat(TipoSessao.ESTUDO.aceitaDistancia()).isFalse();
    }

    @Test
    void doModuloDeveFiltrarOsTipos() {
        assertThat(TipoSessao.doModulo(Modulo.FITNESS))
                .containsExactlyInAnyOrder(TipoSessao.CORRIDA, TipoSessao.ACADEMIA, TipoSessao.OUTRO_TREINO);
        assertThat(TipoSessao.doModulo(Modulo.ESTUDO)).containsExactly(TipoSessao.ESTUDO);
        assertThat(TipoSessao.doModulo(null)).hasSize(4);
    }
}
