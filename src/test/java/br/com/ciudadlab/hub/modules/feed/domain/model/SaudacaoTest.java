package br.com.ciudadlab.hub.modules.feed.domain.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class SaudacaoTest {

    @ParameterizedTest
    @CsvSource({
            "00:00, BOA_NOITE",
            "04:59, BOA_NOITE",
            "05:00, BOM_DIA",
            "11:59, BOM_DIA",
            "12:00, BOA_TARDE",
            "17:59, BOA_TARDE",
            "18:00, BOA_NOITE",
            "23:59, BOA_NOITE"
    })
    void deveEscolherASaudacaoPeloHorario(LocalTime horario, Saudacao esperada) {
        assertThat(Saudacao.para(horario)).isEqualTo(esperada);
    }

    @ParameterizedTest
    @CsvSource({"BOM_DIA, Bom dia", "BOA_TARDE, Boa tarde", "BOA_NOITE, Boa noite"})
    void deveTerOTextoEmPortugues(Saudacao saudacao, String texto) {
        assertThat(saudacao.texto()).isEqualTo(texto);
    }
}
