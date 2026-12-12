package br.com.ciudadlab.hub.modules.compromisso.adapter.in.web;

import br.com.ciudadlab.hub.modules.compromisso.application.port.in.AlterarStatusCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CompromissosDoDiaUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoComando;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.CriarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.DesmarcarConclusaoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.EditarCompromissoComando;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.EditarCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ExcluirCompromissoUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.ListarCompromissosUseCase;
import br.com.ciudadlab.hub.modules.compromisso.application.port.in.MarcarConclusaoUseCase;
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
@RequestMapping("/compromissos")
public class CompromissoController {

    private final CriarCompromissoUseCase criarCompromisso;
    private final EditarCompromissoUseCase editarCompromisso;
    private final AlterarStatusCompromissoUseCase alterarStatus;
    private final ExcluirCompromissoUseCase excluirCompromisso;
    private final ListarCompromissosUseCase listarCompromissos;
    private final CompromissosDoDiaUseCase compromissosDoDia;
    private final MarcarConclusaoUseCase marcarConclusao;
    private final DesmarcarConclusaoUseCase desmarcarConclusao;

    public CompromissoController(CriarCompromissoUseCase criarCompromisso,
                                 EditarCompromissoUseCase editarCompromisso,
                                 AlterarStatusCompromissoUseCase alterarStatus,
                                 ExcluirCompromissoUseCase excluirCompromisso,
                                 ListarCompromissosUseCase listarCompromissos,
                                 CompromissosDoDiaUseCase compromissosDoDia,
                                 MarcarConclusaoUseCase marcarConclusao,
                                 DesmarcarConclusaoUseCase desmarcarConclusao) {
        this.criarCompromisso = criarCompromisso;
        this.editarCompromisso = editarCompromisso;
        this.alterarStatus = alterarStatus;
        this.excluirCompromisso = excluirCompromisso;
        this.listarCompromissos = listarCompromissos;
        this.compromissosDoDia = compromissosDoDia;
        this.marcarConclusao = marcarConclusao;
        this.desmarcarConclusao = desmarcarConclusao;
    }

    @PostMapping
    ResponseEntity<CompromissoResponse> criar(@UsuarioLogado UUID usuarioId, @Valid @RequestBody CompromissoRequest request) {
        var comando = new CriarCompromissoComando(usuarioId, request.titulo(), request.categoria(), request.dias(),
                request.horario(), request.deveNotificar());
        return ResponseEntity.status(HttpStatus.CREATED).body(CompromissoResponse.de(criarCompromisso.executar(comando)));
    }

    @GetMapping
    ResponseEntity<List<CompromissoResponse>> listar(@UsuarioLogado UUID usuarioId) {
        return ResponseEntity.ok(listarCompromissos.executar(usuarioId).stream().map(CompromissoResponse::de).toList());
    }

    @GetMapping("/hoje")
    ResponseEntity<List<CompromissoDoDiaResponse>> doDia(@UsuarioLogado UUID usuarioId,
                                                         @RequestParam(required = false)
                                                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(compromissosDoDia.executar(usuarioId, data).stream()
                .map(CompromissoDoDiaResponse::de).toList());
    }

    @PutMapping("/{id}")
    ResponseEntity<CompromissoResponse> editar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                               @Valid @RequestBody CompromissoRequest request) {
        var comando = new EditarCompromissoComando(usuarioId, id, request.titulo(), request.categoria(), request.dias(),
                request.horario(), request.deveNotificar());
        return ResponseEntity.ok(CompromissoResponse.de(editarCompromisso.executar(comando)));
    }

    @PatchMapping("/{id}/ativo")
    ResponseEntity<CompromissoResponse> alterarStatus(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                                      @Valid @RequestBody StatusCompromissoRequest request) {
        return ResponseEntity.ok(CompromissoResponse.de(alterarStatus.executar(usuarioId, id, request.ativo())));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> excluir(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        excluirCompromisso.executar(usuarioId, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/conclusoes/{data}")
    ResponseEntity<Void> marcarConclusao(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                         @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        marcarConclusao.executar(usuarioId, id, data);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/conclusoes/{data}")
    ResponseEntity<Void> desmarcarConclusao(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        desmarcarConclusao.executar(usuarioId, id, data);
        return ResponseEntity.noContent().build();
    }
}
