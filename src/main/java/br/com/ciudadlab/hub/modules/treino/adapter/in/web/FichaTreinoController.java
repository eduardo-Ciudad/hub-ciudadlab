package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.CriarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.EditarFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ExcluirFichaUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ListarFichasUseCase;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/treinos")
public class FichaTreinoController {

    private final ListarFichasUseCase listarFichas;
    private final BuscarFichaUseCase buscarFicha;
    private final CriarFichaUseCase criarFicha;
    private final EditarFichaUseCase editarFicha;
    private final ExcluirFichaUseCase excluirFicha;
    private final UrlsDeImagem urlsDeImagem;

    public FichaTreinoController(ListarFichasUseCase listarFichas,
                                 BuscarFichaUseCase buscarFicha,
                                 CriarFichaUseCase criarFicha,
                                 EditarFichaUseCase editarFicha,
                                 ExcluirFichaUseCase excluirFicha,
                                 UrlsDeImagem urlsDeImagem) {
        this.listarFichas = listarFichas;
        this.buscarFicha = buscarFicha;
        this.criarFicha = criarFicha;
        this.editarFicha = editarFicha;
        this.excluirFicha = excluirFicha;
        this.urlsDeImagem = urlsDeImagem;
    }

    @GetMapping
    ResponseEntity<List<FichaResumoResponse>> listar(@UsuarioLogado UUID usuarioId) {
        return ResponseEntity.ok(listarFichas.executar(usuarioId).stream().map(FichaResumoResponse::de).toList());
    }

    @GetMapping("/{id}")
    ResponseEntity<FichaDetalheResponse> buscar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        return ResponseEntity.ok(FichaDetalheResponse.de(buscarFicha.executar(usuarioId, id), urlsDeImagem));
    }

    @PostMapping
    ResponseEntity<FichaDetalheResponse> criar(@UsuarioLogado UUID usuarioId,
                                               @Valid @RequestBody FichaTreinoRequest request) {
        var comando = new CriarFichaComando(usuarioId, request.letra(), request.titulo(), request.descricao(),
                request.exercicioIds());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(FichaDetalheResponse.de(criarFicha.executar(comando), urlsDeImagem));
    }

    @PutMapping("/{id}")
    ResponseEntity<FichaDetalheResponse> editar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                                @Valid @RequestBody FichaTreinoRequest request) {
        var comando = new EditarFichaComando(usuarioId, id, request.letra(), request.titulo(), request.descricao(),
                request.exercicioIds());
        return ResponseEntity.ok(FichaDetalheResponse.de(editarFicha.executar(comando), urlsDeImagem));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> excluir(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        excluirFicha.executar(usuarioId, id);
        return ResponseEntity.noContent().build();
    }
}
