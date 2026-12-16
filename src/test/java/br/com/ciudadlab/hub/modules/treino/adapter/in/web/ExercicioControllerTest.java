package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExercicioDetalhe;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosConsulta;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.PaginaExercicios;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioDuplicadoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioInvalidoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEditavelException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEncontradoException;
import br.com.ciudadlab.hub.modules.treino.domain.model.CategoriaExercicio;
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

@WebMvcTest(ExercicioController.class)
@Import({SecurityConfig.class, ExercicioControllerTest.Urls.class})
class ExercicioControllerTest {

    private static final UUID USUARIO_ID = UUID.randomUUID();
    private static final UUID EXERCICIO_ID = UUID.randomUUID();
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
    private ListarExerciciosUseCase listarExercicios;

    @MockitoBean
    private BuscarExercicioUseCase buscarExercicio;

    @MockitoBean
    private CriarExercicioUseCase criarExercicio;

    @MockitoBean
    private EditarExercicioUseCase editarExercicio;

    @MockitoBean
    private ExcluirExercicioUseCase excluirExercicio;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static RequestPostProcessor usuarioLogado() {
        return jwt().jwt(token -> token.subject(USUARIO_ID.toString()));
    }

    private static ExercicioDetalhe supino() {
        return new ExercicioDetalhe(EXERCICIO_ID, "Supino reto com barra", "Barbell Bench Press - Medium Grip",
                GrupoMuscular.PEITO, Equipamento.BARRA, CategoriaExercicio.FORCA,
                List.of("Barbell_Bench_Press_-_Medium_Grip/0.jpg", "Barbell_Bench_Press_-_Medium_Grip/1.jpg"),
                List.of("Deite no banco", "Desça a barra"), false);
    }

    private static ExercicioDetalhe meuExercicio() {
        return new ExercicioDetalhe(EXERCICIO_ID, "Supino na Smith", "Supino na Smith", GrupoMuscular.PEITO,
                Equipamento.MAQUINA, CategoriaExercicio.FORCA, List.of(), List.of(), true);
    }

    @Test
    void semTokenRetorna401() throws Exception {
        mockMvc.perform(get("/exercicios")).andExpect(status().isUnauthorized());
        verifyNoInteractions(listarExercicios);
    }

    @Test
    void listarUsaPadroesERetornaUrlsCompletas() throws Exception {
        when(listarExercicios.executar(new ListarExerciciosConsulta(USUARIO_ID, null, null, null, 0, 30)))
                .thenReturn(new PaginaExercicios(List.of(supino()), 0, 30, 1));

        mockMvc.perform(get("/exercicios").with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(30))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.itens[0].id").value(EXERCICIO_ID.toString()))
                .andExpect(jsonPath("$.itens[0].nome").value("Supino reto com barra"))
                .andExpect(jsonPath("$.itens[0].nomeOriginal").value("Barbell Bench Press - Medium Grip"))
                .andExpect(jsonPath("$.itens[0].grupoMuscular").value("PEITO"))
                .andExpect(jsonPath("$.itens[0].equipamento").value("BARRA"))
                .andExpect(jsonPath("$.itens[0].categoria").value("FORCA"))
                .andExpect(jsonPath("$.itens[0].imagens[0]").value(BASE + "Barbell_Bench_Press_-_Medium_Grip/0.jpg"))
                .andExpect(jsonPath("$.itens[0].imagens[1]").value(BASE + "Barbell_Bench_Press_-_Medium_Grip/1.jpg"))
                .andExpect(jsonPath("$.itens[0].instrucoes[1]").value("Desça a barra"))
                .andExpect(jsonPath("$.itens[0].proprio").value(false));
    }

    @Test
    void listarRepassaFiltros() throws Exception {
        var consulta = new ListarExerciciosConsulta(USUARIO_ID, "supino", GrupoMuscular.PEITO, Equipamento.HALTER,
                2, 10);
        when(listarExercicios.executar(consulta)).thenReturn(new PaginaExercicios(List.of(), 2, 10, 0));

        mockMvc.perform(get("/exercicios").with(usuarioLogado())
                        .param("busca", "supino")
                        .param("grupo", "PEITO")
                        .param("equipamento", "HALTER")
                        .param("pagina", "2")
                        .param("tamanho", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens").isEmpty());

        verify(listarExercicios).executar(consulta);
    }

    @Test
    void listarComGrupoInvalidoRetorna400() throws Exception {
        mockMvc.perform(get("/exercicios").with(usuarioLogado()).param("grupo", "PERNA"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(listarExercicios);
    }

    @Test
    void listarComTamanhoAcimaDoLimiteRetorna400() throws Exception {
        when(listarExercicios.executar(any()))
                .thenThrow(new ExercicioInvalidoException("Tamanho deve ser entre 1 e 100"));

        mockMvc.perform(get("/exercicios").with(usuarioLogado()).param("tamanho", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Tamanho deve ser entre 1 e 100"));
    }

    @Test
    void buscarRetornaDetalhe() throws Exception {
        when(buscarExercicio.executar(USUARIO_ID, EXERCICIO_ID)).thenReturn(supino());

        mockMvc.perform(get("/exercicios/{id}", EXERCICIO_ID).with(usuarioLogado()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Supino reto com barra"))
                .andExpect(jsonPath("$.imagens.length()").value(2));
    }

    @Test
    void buscarInexistenteRetorna404() throws Exception {
        when(buscarExercicio.executar(USUARIO_ID, EXERCICIO_ID)).thenThrow(new ExercicioNaoEncontradoException());

        mockMvc.perform(get("/exercicios/{id}", EXERCICIO_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Exercício não encontrado"));
    }

    @Test
    void criarRetorna201() throws Exception {
        var comando = new CriarExercicioComando(USUARIO_ID, "Supino na Smith", GrupoMuscular.PEITO,
                Equipamento.MAQUINA);
        when(criarExercicio.executar(comando)).thenReturn(meuExercicio());

        mockMvc.perform(post("/exercicios").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Supino na Smith", "grupoMuscular": "PEITO", "equipamento": "MAQUINA"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.proprio").value(true))
                .andExpect(jsonPath("$.imagens").isEmpty());

        verify(criarExercicio).executar(comando);
    }

    @Test
    void criarSemNomeOuGrupoRetorna400ComCampos() throws Exception {
        mockMvc.perform(post("/exercicios").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("Nome é obrigatório"))
                .andExpect(jsonPath("$.campos.grupoMuscular").value("Grupo muscular é obrigatório"));
        verifyNoInteractions(criarExercicio);
    }

    @Test
    void criarDuplicadoRetorna409() throws Exception {
        when(criarExercicio.executar(any())).thenThrow(new ExercicioDuplicadoException());

        mockMvc.perform(post("/exercicios").with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Supino\", \"grupoMuscular\": \"PEITO\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um exercício seu com esse nome"));
    }

    @Test
    void editarRetorna200() throws Exception {
        var comando = new EditarExercicioComando(USUARIO_ID, EXERCICIO_ID, "Supino na Smith", GrupoMuscular.PEITO,
                null);
        when(editarExercicio.executar(comando)).thenReturn(meuExercicio());

        mockMvc.perform(put("/exercicios/{id}", EXERCICIO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Supino na Smith\", \"grupoMuscular\": \"PEITO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Supino na Smith"));

        verify(editarExercicio).executar(comando);
    }

    @Test
    void editarDoCatalogoRetorna403() throws Exception {
        when(editarExercicio.executar(any())).thenThrow(new ExercicioNaoEditavelException());

        mockMvc.perform(put("/exercicios/{id}", EXERCICIO_ID).with(usuarioLogado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Meu supino\", \"grupoMuscular\": \"PEITO\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Exercícios do catálogo não podem ser alterados"));
    }

    @Test
    void excluirRetorna204() throws Exception {
        mockMvc.perform(delete("/exercicios/{id}", EXERCICIO_ID).with(usuarioLogado()))
                .andExpect(status().isNoContent());

        verify(excluirExercicio).executar(USUARIO_ID, EXERCICIO_ID);
    }

    @Test
    void excluirDoCatalogoRetorna403() throws Exception {
        doThrow(new ExercicioNaoEditavelException()).when(excluirExercicio).executar(USUARIO_ID, EXERCICIO_ID);

        mockMvc.perform(delete("/exercicios/{id}", EXERCICIO_ID).with(usuarioLogado()))
                .andExpect(status().isForbidden());
    }

    @Test
    void excluirInexistenteRetorna404() throws Exception {
        doThrow(new ExercicioNaoEncontradoException()).when(excluirExercicio).executar(USUARIO_ID, EXERCICIO_ID);

        mockMvc.perform(delete("/exercicios/{id}", EXERCICIO_ID).with(usuarioLogado()))
                .andExpect(status().isNotFound());
    }
}
