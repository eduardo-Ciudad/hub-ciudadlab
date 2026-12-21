package br.com.ciudadlab.hub.modules.anotacao.adapter.in.web;

import br.com.ciudadlab.hub.modules.anotacao.application.port.in.AlterarConclusaoAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.CriarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoComando;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.EditarAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ExcluirAnotacaoUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.ListarAnotacoesUseCase;
import br.com.ciudadlab.hub.modules.anotacao.application.port.in.StatusAnotacao;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/anotacoes")
public class AnotacaoController {

    private final CriarAnotacaoUseCase criarAnotacao;
    private final EditarAnotacaoUseCase editarAnotacao;
    private final AlterarConclusaoAnotacaoUseCase alterarConclusao;
    private final ExcluirAnotacaoUseCase excluirAnotacao;
    private final ListarAnotacoesUseCase listarAnotacoes;

    public AnotacaoController(CriarAnotacaoUseCase criarAnotacao,
                              EditarAnotacaoUseCase editarAnotacao,
                              AlterarConclusaoAnotacaoUseCase alterarConclusao,
                              ExcluirAnotacaoUseCase excluirAnotacao,
                              ListarAnotacoesUseCase listarAnotacoes) {
        this.criarAnotacao = criarAnotacao;
        this.editarAnotacao = editarAnotacao;
        this.alterarConclusao = alterarConclusao;
        this.excluirAnotacao = excluirAnotacao;
        this.listarAnotacoes = listarAnotacoes;
    }

    @PostMapping
    ResponseEntity<AnotacaoResponse> criar(@UsuarioLogado UUID usuarioId, @Valid @RequestBody AnotacaoRequest request) {
        var comando = new CriarAnotacaoComando(usuarioId, request.texto(), request.lembrarEm());
        return ResponseEntity.status(HttpStatus.CREATED).body(AnotacaoResponse.de(criarAnotacao.executar(comando)));
    }

    @GetMapping
    ResponseEntity<List<AnotacaoResponse>> listar(@UsuarioLogado UUID usuarioId,
                                                  @RequestParam(defaultValue = "ABERTAS") StatusAnotacao status) {
        return ResponseEntity.ok(listarAnotacoes.executar(usuarioId, status).stream().map(AnotacaoResponse::de).toList());
    }

    @PutMapping("/{id}")
    ResponseEntity<AnotacaoResponse> editar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                            @Valid @RequestBody AnotacaoRequest request) {
        var comando = new EditarAnotacaoComando(usuarioId, id, request.texto(), request.lembrarEm());
        return ResponseEntity.ok(AnotacaoResponse.de(editarAnotacao.executar(comando)));
    }

    @PatchMapping("/{id}/concluida")
    ResponseEntity<AnotacaoResponse> alterarConclusao(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                                      @Valid @RequestBody ConclusaoAnotacaoRequest request) {
        return ResponseEntity.ok(AnotacaoResponse.de(alterarConclusao.executar(usuarioId, id, request.concluida())));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> excluir(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        excluirAnotacao.executar(usuarioId, id);
        return ResponseEntity.noContent().build();
    }
}
