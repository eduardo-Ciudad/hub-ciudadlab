package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UrlsDeImagemTest {

    @Test
    void deveJuntarBaseECaminhoComUmaUnicaBarra() {
        List<String> esperado = List.of("https://img.test/ex/Supino/0.jpg", "https://img.test/ex/Supino/1.jpg");

        assertThat(new UrlsDeImagem("https://img.test/ex/").completar(List.of("Supino/0.jpg", "Supino/1.jpg")))
                .isEqualTo(esperado);
        assertThat(new UrlsDeImagem("https://img.test/ex").completar(List.of("Supino/0.jpg", "/Supino/1.jpg")))
                .isEqualTo(esperado);
    }

    @Test
    void completaUmCaminhoSoENuloContinuaNulo() {
        UrlsDeImagem urls = new UrlsDeImagem("https://img.test/ex/");

        assertThat(urls.completar("Supino/0.jpg")).isEqualTo("https://img.test/ex/Supino/0.jpg");
        assertThat(urls.completar((String) null)).isNull();
    }

    @Test
    void semImagensDevolveListaVazia() {
        assertThat(new UrlsDeImagem("https://img.test/ex/").completar(List.of())).isEmpty();
    }

    @Test
    void baseEObrigatoria() {
        assertThatThrownBy(() -> new UrlsDeImagem(null)).isInstanceOf(NullPointerException.class);
    }
}
