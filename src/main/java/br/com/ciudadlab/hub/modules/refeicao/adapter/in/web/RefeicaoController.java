package br.com.ciudadlab.hub.modules.refeicao.adapter.in.web;

import br.com.ciudadlab.hub.modules.refeicao.application.port.in.AlterarStatusRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoComando;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.CriarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.DesmarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.EditarRefeicaoComando;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.EditarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ExcluirRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.ListarRefeicoesUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.MarcarRefeicaoUseCase;
import br.com.ciudadlab.hub.modules.refeicao.application.port.in.RefeicoesDoDiaUseCase;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/refeicoes")
public class RefeicaoController {

    private final CriarRefeicaoUseCase criarRefeicao;
    private final EditarRefeicaoUseCase editarRefeicao;
    private final AlterarStatusRefeicaoUseCase alterarStatus;
    private final ExcluirRefeicaoUseCase excluirRefeicao;
    private final ListarRefeicoesUseCase listarRefeicoes;
    private final RefeicoesDoDiaUseCase refeicoesDoDia;
    private final MarcarRefeicaoUseCase marcarRefeicao;
    private final DesmarcarRefeicaoUseCase desmarcarRefeicao;

    public RefeicaoController(CriarRefeicaoUseCase criarRefeicao,
                              EditarRefeicaoUseCase editarRefeicao,
                              AlterarStatusRefeicaoUseCase alterarStatus,
                              ExcluirRefeicaoUseCase excluirRefeicao,
                              ListarRefeicoesUseCase listarRefeicoes,
                              RefeicoesDoDiaUseCase refeicoesDoDia,
                              MarcarRefeicaoUseCase marcarRefeicao,
                              DesmarcarRefeicaoUseCase desmarcarRefeicao) {
        this.criarRefeicao = criarRefeicao;
        this.editarRefeicao = editarRefeicao;
        this.alterarStatus = alterarStatus;
        this.excluirRefeicao = excluirRefeicao;
        this.listarRefeicoes = listarRefeicoes;
        this.refeicoesDoDia = refeicoesDoDia;
        this.marcarRefeicao = marcarRefeicao;
        this.desmarcarRefeicao = desmarcarRefeicao;
    }

    @PostMapping
    ResponseEntity<RefeicaoResponse> criar(@UsuarioLogado UUID usuarioId, @Valid @RequestBody RefeicaoRequest request) {
        var comando = new CriarRefeicaoComando(usuarioId, request.nome(), request.horario());
        return ResponseEntity.status(HttpStatus.CREATED).body(RefeicaoResponse.de(criarRefeicao.executar(comando)));
    }

    @GetMapping
    ResponseEntity<List<RefeicaoResponse>> listar(@UsuarioLogado UUID usuarioId) {
        return ResponseEntity.ok(listarRefeicoes.executar(usuarioId).stream().map(RefeicaoResponse::de).toList());
    }

    @GetMapping("/hoje")
    ResponseEntity<List<RefeicaoDoDiaResponse>> doDia(@UsuarioLogado UUID usuarioId,
                                                      @RequestParam(required = false)
                                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(refeicoesDoDia.executar(usuarioId, data).stream().map(RefeicaoDoDiaResponse::de).toList());
    }

    @PutMapping("/{id}")
    ResponseEntity<RefeicaoResponse> editar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                            @Valid @RequestBody RefeicaoRequest request) {
        var comando = new EditarRefeicaoComando(usuarioId, id, request.nome(), request.horario());
        return ResponseEntity.ok(RefeicaoResponse.de(editarRefeicao.executar(comando)));
    }

    @PatchMapping("/{id}/ativa")
    ResponseEntity<RefeicaoResponse> alterarStatus(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                                   @Valid @RequestBody StatusRefeicaoRequest request) {
        return ResponseEntity.ok(RefeicaoResponse.de(alterarStatus.executar(usuarioId, id, request.ativa())));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> excluir(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        excluirRefeicao.executar(usuarioId, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/registros/{data}")
    ResponseEntity<Void> marcar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        marcarRefeicao.executar(usuarioId, id, data);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/registros/{data}")
    ResponseEntity<Void> desmarcar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                   @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        desmarcarRefeicao.executar(usuarioId, id, data);
        return ResponseEntity.noContent().build();
    }
}
