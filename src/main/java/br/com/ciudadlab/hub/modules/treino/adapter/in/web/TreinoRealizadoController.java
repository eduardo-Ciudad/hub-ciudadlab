package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.BuscarTreinoRealizadoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoComando;
import br.com.ciudadlab.hub.modules.treino.application.port.in.RegistrarTreinoUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.TreinoRegistrado;
import br.com.ciudadlab.hub.modules.treino.application.port.in.UltimoTreinoDaFichaUseCase;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/treinos")
public class TreinoRealizadoController {

    private final RegistrarTreinoUseCase registrarTreino;
    private final BuscarTreinoRealizadoUseCase buscarTreino;
    private final UltimoTreinoDaFichaUseCase ultimoTreino;
    private final UrlsDeImagem urlsDeImagem;

    public TreinoRealizadoController(RegistrarTreinoUseCase registrarTreino,
                                     BuscarTreinoRealizadoUseCase buscarTreino,
                                     UltimoTreinoDaFichaUseCase ultimoTreino,
                                     UrlsDeImagem urlsDeImagem) {
        this.registrarTreino = registrarTreino;
        this.buscarTreino = buscarTreino;
        this.ultimoTreino = ultimoTreino;
        this.urlsDeImagem = urlsDeImagem;
    }

    @PostMapping("/sessoes")
    ResponseEntity<TreinoRealizadoResponse> registrar(@UsuarioLogado UUID usuarioId,
                                                      @Valid @RequestBody RegistrarTreinoRequest request) {
        var comando = new RegistrarTreinoComando(request.id(), usuarioId, request.fichaId(), request.compromissoId(),
                request.inicio(), request.fim(), request.duracaoSegundos(), request.observacao(),
                request.exerciciosExecutados());
        TreinoRegistrado registrado = registrarTreino.executar(comando);
        HttpStatus status = registrado.criado() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(TreinoRealizadoResponse.de(registrado.treino(), urlsDeImagem));
    }

    @GetMapping("/sessoes/{sessaoId}")
    ResponseEntity<TreinoRealizadoResponse> buscar(@UsuarioLogado UUID usuarioId, @PathVariable UUID sessaoId) {
        return ResponseEntity.ok(TreinoRealizadoResponse.de(buscarTreino.executar(usuarioId, sessaoId), urlsDeImagem));
    }

    @GetMapping("/{fichaId}/ultimo")
    ResponseEntity<UltimoTreinoResponse> ultimo(@UsuarioLogado UUID usuarioId, @PathVariable UUID fichaId) {
        return ResponseEntity.ok(UltimoTreinoResponse.de(ultimoTreino.executar(usuarioId, fichaId), urlsDeImagem));
    }
}
