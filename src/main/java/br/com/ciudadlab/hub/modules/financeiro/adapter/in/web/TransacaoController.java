package br.com.ciudadlab.hub.modules.financeiro.adapter.in.web;

import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ConsultarSaldoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.EditarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ExcluirTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ListarTransacoesUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoComando;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.RegistrarTransacaoUseCase;
import br.com.ciudadlab.hub.modules.financeiro.application.port.in.ResumoMensalUseCase;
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

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/financeiro")
public class TransacaoController {

    private final RegistrarTransacaoUseCase registrarTransacao;
    private final EditarTransacaoUseCase editarTransacao;
    private final ExcluirTransacaoUseCase excluirTransacao;
    private final ListarTransacoesUseCase listarTransacoes;
    private final ConsultarSaldoUseCase consultarSaldo;
    private final ResumoMensalUseCase resumoMensal;

    public TransacaoController(RegistrarTransacaoUseCase registrarTransacao,
                               EditarTransacaoUseCase editarTransacao,
                               ExcluirTransacaoUseCase excluirTransacao,
                               ListarTransacoesUseCase listarTransacoes,
                               ConsultarSaldoUseCase consultarSaldo,
                               ResumoMensalUseCase resumoMensal) {
        this.registrarTransacao = registrarTransacao;
        this.editarTransacao = editarTransacao;
        this.excluirTransacao = excluirTransacao;
        this.listarTransacoes = listarTransacoes;
        this.consultarSaldo = consultarSaldo;
        this.resumoMensal = resumoMensal;
    }

    @PostMapping("/transacoes")
    ResponseEntity<TransacaoResponse> registrar(@UsuarioLogado UUID usuarioId, @Valid @RequestBody TransacaoRequest request) {
        var comando = new RegistrarTransacaoComando(usuarioId, request.tipo(), request.valor(), request.descricao(),
                request.data());
        return ResponseEntity.status(HttpStatus.CREATED).body(TransacaoResponse.de(registrarTransacao.executar(comando)));
    }

    @GetMapping("/transacoes")
    ResponseEntity<List<TransacaoResponse>> listar(@UsuarioLogado UUID usuarioId,
                                                   @RequestParam(required = false) YearMonth mes) {
        return ResponseEntity.ok(listarTransacoes.executar(usuarioId, mes).stream().map(TransacaoResponse::de).toList());
    }

    @PutMapping("/transacoes/{id}")
    ResponseEntity<TransacaoResponse> editar(@UsuarioLogado UUID usuarioId, @PathVariable UUID id,
                                             @Valid @RequestBody TransacaoRequest request) {
        var comando = new EditarTransacaoComando(usuarioId, id, request.tipo(), request.valor(), request.descricao(),
                request.data());
        return ResponseEntity.ok(TransacaoResponse.de(editarTransacao.executar(comando)));
    }

    @DeleteMapping("/transacoes/{id}")
    ResponseEntity<Void> excluir(@UsuarioLogado UUID usuarioId, @PathVariable UUID id) {
        excluirTransacao.executar(usuarioId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/saldo")
    ResponseEntity<SaldoResponse> saldo(@UsuarioLogado UUID usuarioId) {
        return ResponseEntity.ok(new SaldoResponse(consultarSaldo.executar(usuarioId).saldo()));
    }

    @GetMapping("/resumo")
    ResponseEntity<ResumoMensalResponse> resumo(@UsuarioLogado UUID usuarioId,
                                                @RequestParam(required = false) YearMonth mes) {
        return ResponseEntity.ok(ResumoMensalResponse.de(resumoMensal.executar(usuarioId, mes)));
    }
}
