package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.FichaResumo;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ItemFichaDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarFichasUseCase;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExerciciosIndisponiveisException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoInvalidaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.LetraDeFichaEmUsoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.shared.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FichaTreinoController.class)
@Import({SecurityConfig.class, FichaTreinoControllerTest.Urls.class})
class FichaTreinoControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID FICHA_ID = UUID.randomUUID();
    private static final UUID SUPINO_ID = UUID.randomUUID();
    private static final UUID TRICEPS_ID = UUID.randomUUID();
    private static final String BASE = "https://imagens.test/exercicios/";

    @TestConfiguration
    static class Urls {

        @Bean
        UrlsDeImagem urlsDeImagem() {
            return new UrlsDeImagem(BASE);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListarFichasUseCase listarFichas;

    @MockitoBean
    private BuscarFichaUseCase buscarFicha;

    @MockitoBean
    private CriarFichaUseCase criarFicha;

    @MockitoBean
    private EditarFichaUseCase editarFicha;

    @MockitoBean
    private ExcluirFichaUseCase excluirFicha;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static FichaDetalhe fichaA() {
        return new FichaDetalhe(FICHA_ID, "A", "Peito e tríceps", "Foco em carga", List.of(
                new ItemFichaDetalhe(SUPINO_ID, "Supino reto", GrupoMuscular.PEITO, Equipamento.BARRA,
                        "Supino/0.jpg", true),
                new ItemFichaDetalhe(TRICEPS_ID, "Tríceps na polia", GrupoMuscular.TRICEPS, Equipamento.CABO, null,
                        false)));
    }

    private static String corpo(String letra) {
        return """
                {"letra": "%s", "titulo": "Peito e tríceps", "descricao": "Foco em carga",
                 "exercicioIds": ["%s", "%s"]}
                """.formatted(letra, SUPINO_ID, TRICEPS_ID);
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mockMvc.perform(get("/treinos")).andExpect(status().isUnauthorized());
        verifyNoInteractions(listarFichas);
    }

    @Test
    void listarRetornaResumos() throws Exception {
        when(listarFichas.executar(USUARIO_ID)).thenReturn(List.of(new FichaResumo(FICHA_ID, "A", "Peito e tríceps",
                null, 2, List.of(GrupoMuscular.PEITO, GrupoMuscular.TRICEPS))));

        mockMvc.perform(get("/treinos").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(FICHA_ID.toString()))
                .andExpect(jsonPath("$[0].letra").value("A"))
                .andExpect(jsonPath("$[0].titulo").value("Peito e tríceps"))
                .andExpect(jsonPath("$[0].quantidadeExercicios").value(2))
                .andExpect(jsonPath("$[0].gruposMusculares[1]").value("TRICEPS"));
    }

    @Test
    void buscarRetornaExerciciosNaOrdemComImagemCompleta() throws Exception {
        when(buscarFicha.executar(USUARIO_ID, FICHA_ID)).thenReturn(fichaA());

        mockMvc.perform(get("/treinos/{id}", FICHA_ID).with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Foco em carga"))
                .andExpect(jsonPath("$.exercicios[0].id").value(SUPINO_ID.toString()))
                .andExpect(jsonPath("$.exercicios[0].nome").value("Supino reto"))
                .andExpect(jsonPath("$.exercicios[0].imagem").value(BASE + "Supino/0.jpg"))
                .andExpect(jsonPath("$.exercicios[0].ativo").value(true))
                .andExpect(jsonPath("$.exercicios[1].imagem").isEmpty())
                .andExpect(jsonPath("$.exercicios[1].ativo").value(false));
    }

    @Test
    void buscarInexistenteRetorna404() throws Exception {
        when(buscarFicha.executar(USUARIO_ID, FICHA_ID)).thenThrow(new FichaTreinoNaoEncontradaException());

        mockMvc.perform(get("/treinos/{id}", FICHA_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Ficha de treino não encontrada"));
    }

    @Test
    void criarRetorna201() throws Exception {
        var comando = new CriarFichaComando(USUARIO_ID, "A", "Peito e tríceps", "Foco em carga",
                List.of(SUPINO_ID, TRICEPS_ID));
        when(criarFicha.executar(comando)).thenReturn(fichaA());

        mockMvc.perform(post("/treinos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("A")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.letra").value("A"))
                .andExpect(jsonPath("$.exercicios.length()").value(2));

        verify(criarFicha).executar(comando);
    }

    @Test
    void criarSemCamposObrigatoriosRetorna400ComCampos() throws Exception {
        mockMvc.perform(post("/treinos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"letra\": \"\", \"titulo\": \" \", \"exercicioIds\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.letra").value("Letra é obrigatória"))
                .andExpect(jsonPath("$.campos.titulo").value("Título é obrigatório"))
                .andExpect(jsonPath("$.campos.exercicioIds").value("Selecione ao menos um exercício"));
        verifyNoInteractions(criarFicha);
    }

    @Test
    void criarComIdDeExercicioInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/treinos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"letra\": \"A\", \"titulo\": \"Peito\", \"exercicioIds\": [\"nao-e-uuid\"]}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(criarFicha);
    }

    @Test
    void criarComLetraInvalidaRetorna400() throws Exception {
        when(criarFicha.executar(any()))
                .thenThrow(new FichaTreinoInvalidaException("Letra deve ser uma única letra de A a Z"));

        mockMvc.perform(post("/treinos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("AB")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Letra deve ser uma única letra de A a Z"));
    }

    @Test
    void criarComLetraEmUsoRetorna409() throws Exception {
        when(criarFicha.executar(any())).thenThrow(new LetraDeFichaEmUsoException("A"));

        mockMvc.perform(post("/treinos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("A")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Você já tem uma ficha com a letra A"));
    }

    @Test
    void criarComExercicioIndisponivelRetorna400() throws Exception {
        when(criarFicha.executar(any())).thenThrow(new ExerciciosIndisponiveisException(List.of(TRICEPS_ID)));

        mockMvc.perform(post("/treinos").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("A")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Exercícios indisponíveis: " + TRICEPS_ID));
    }

    @Test
    void editarRetorna200() throws Exception {
        var comando = new EditarFichaComando(USUARIO_ID, FICHA_ID, "B", "Peito e tríceps", "Foco em carga",
                List.of(SUPINO_ID, TRICEPS_ID));
        when(editarFicha.executar(comando)).thenReturn(fichaA());

        mockMvc.perform(put("/treinos/{id}", FICHA_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("B")))
                .andExpect(status().isOk());

        verify(editarFicha).executar(comando);
    }

    @Test
    void editarInexistenteRetorna404() throws Exception {
        when(editarFicha.executar(any())).thenThrow(new FichaTreinoNaoEncontradaException());

        mockMvc.perform(put("/treinos/{id}", FICHA_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("A")))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirRetorna204() throws Exception {
        mockMvc.perform(delete("/treinos/{id}", FICHA_ID).with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirFicha).executar(USUARIO_ID, FICHA_ID);
    }

    @Test
    void excluirInexistenteRetorna404() throws Exception {
        doThrow(new FichaTreinoNaoEncontradaException()).when(excluirFicha).executar(USUARIO_ID, FICHA_ID);

        mockMvc.perform(delete("/treinos/{id}", FICHA_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound());
    }
}
