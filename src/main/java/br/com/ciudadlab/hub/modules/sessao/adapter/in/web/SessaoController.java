package br.com.ciudadlab.hub.modules.sessao.adapter.in.web;

import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.EditarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ExcluirSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ListarSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoComando;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.RegistrarSessaoUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.ResumoSessoesUseCase;
import br.com.ciudadlab.hub.modules.sessao.application.port.in.SessaoRegistrada;
import br.com.ciudadlab.hub.modules.sessao.domain.model.Modulo;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sessoes")
public class SessaoController {

    private final RegistrarSessaoUseCase registrarSessao;
    private final EditarSessaoUseCase editarSessao;
    private final ExcluirSessaoUseCase excluirSessao;
    private final ListarSessoesUseCase listarSessoes;
    private final ResumoSessoesUseCase resumoSessoes;

    public SessaoController(RegistrarSessaoUseCase registrarSessao,
                            EditarSessaoUseCase editarSessao,
                            ExcluirSessaoUseCase excluirSessao,
                            ListarSessoesUseCase listarSessoes,
                            ResumoSessoesUseCase resumoSessoes) {
        this.registrarSessao = registrarSessao;
        this.editarSessao = editarSessao;
        this.excluirSessao = excluirSessao;
        this.listarSessoes = listarSessoes;
        this.resumoSessoes = resumoSessoes;
    }

    @PostMapping
    ResponseEntity<SessaoResponse> registrar(@UsuarioLogado UUID usuarioId,
                                             @Valid @RequestBody RegistrarSessaoRequest request) {
        var comando = new RegistrarSessaoComando(request.id(), usuarioId, request.compromissoId(), request.tipo(),
                request.titulo(), request.inicio(), request.fim(), request.duracaoSegundos(), request.distanciaKm(),
                request.observacao());

        SessaoRegistrada registrada = registrarSessao.executar(comando);
        HttpStatus status = registrada.criada() ? HttpStatus.CREATED : HttpStatus.OK;

        return ResponseEntity.status(status).body(SessaoResponse.de(registrada.sessao()));
    }

    @GetMapping
    ResponseEntity<List<SessaoResponse>> listar(@UsuarioLogado UUID usuarioId,
                                                @RequestParam(required = false) YearMonth mes,
                                                @RequestParam(required = false) Modulo modulo) {
        return ResponseEntity.ok(listarSessoes.executar(usuarioId, mes, modulo).stream().map(SessaoResponse::de).toList());
    }

    @GetMapping("/resumo")
    ResponseEntity<ResumoSessoesResponse> resumo(@UsuarioLogado UUID usuarioId,
                                                 @RequestParam(required = false) YearMonth mes,
                                                 @RequestParam(required = false) Modulo modulo) {
        return ResponseEntity.ok(ResumoSessoesResponse.de(resumoSessoes.executar(usuarioId, mes, modulo)));
    }

    @PatchMapping("/{id}")
    ResponseEntity<SessaoResponse> editar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                          @RequestBody EditarSessaoRequest request) {
        var comando = new EditarSessaoComando(usuarioId, id, request.titulo(), request.observacao(), request.distanciaKm());
        return ResponseEntity.ok(SessaoResponse.de(editarSessao.executar(comando)));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> excluir(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        excluirSessao.executar(usuarioId, id);
        return ResponseEntity.noContent().build();
    }
}
