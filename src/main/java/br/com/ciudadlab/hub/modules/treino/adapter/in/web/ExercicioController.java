package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosConsulta;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarExerciciosUseCase;
import br.com.ciudadlab.hub.modules.treino.domain.model.Equipamento;
import br.com.ciudadlab.hub.modules.treino.domain.model.GrupoMuscular;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/exercicios")
public class ExercicioController {

    private final ListarExerciciosUseCase listarExercicios;
    private final BuscarExercicioUseCase buscarExercicio;
    private final CriarExercicioUseCase criarExercicio;
    private final EditarExercicioUseCase editarExercicio;
    private final ExcluirExercicioUseCase excluirExercicio;
    private final UrlsDeImagem urlsDeImagem;

    public ExercicioController(ListarExerciciosUseCase listarExercicios,
                               BuscarExercicioUseCase buscarExercicio,
                               CriarExercicioUseCase criarExercicio,
                               EditarExercicioUseCase editarExercicio,
                               ExcluirExercicioUseCase excluirExercicio,
                               UrlsDeImagem urlsDeImagem) {
        this.listarExercicios = listarExercicios;
        this.buscarExercicio = buscarExercicio;
        this.criarExercicio = criarExercicio;
        this.editarExercicio = editarExercicio;
        this.excluirExercicio = excluirExercicio;
        this.urlsDeImagem = urlsDeImagem;
    }

    @GetMapping
    ResponseEntity<PaginaExerciciosResponse> listar(@UsuarioLogado UUID usuarioId,
                                                    @RequestParam(required = false) String busca,
                                                    @RequestParam(required = false) GrupoMuscular grupo,
                                                    @RequestParam(required = false) Equipamento equipamento,
                                                    @RequestParam(defaultValue = "0") int pagina,
                                                    @RequestParam(defaultValue = "30") int tamanho) {
        var consulta = new ListarExerciciosConsulta(usuarioId, busca, grupo, equipamento, pagina, tamanho);
        return ResponseEntity.ok(PaginaExerciciosResponse.de(listarExercicios.executar(consulta), urlsDeImagem));
    }

    @GetMapping("/{id}")
    ResponseEntity<ExercicioResponse> buscar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        return ResponseEntity.ok(ExercicioResponse.de(buscarExercicio.executar(usuarioId, id), urlsDeImagem));
    }

    @PostMapping
    ResponseEntity<ExercicioResponse> criar(@UsuarioLogado UUID usuarioId,
                                            @Valid @RequestBody ExercicioRequest request) {
        var comando = new CriarExercicioComando(usuarioId, request.nome(), request.grupoMuscular(),
                request.equipamento());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ExercicioResponse.de(criarExercicio.executar(comando), urlsDeImagem));
    }

    @PutMapping("/{id}")
    ResponseEntity<ExercicioResponse> editar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                             @Valid @RequestBody ExercicioRequest request) {
        var comando = new EditarExercicioComando(usuarioId, id, request.nome(), request.grupoMuscular(),
                request.equipamento());
        return ResponseEntity.ok(ExercicioResponse.de(editarExercicio.executar(comando), urlsDeImagem));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> excluir(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        excluirExercicio.executar(usuarioId, id);
        return ResponseEntity.noContent().build();
    }
}
