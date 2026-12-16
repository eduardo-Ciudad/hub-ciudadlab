package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.application.port.in.EvolucaoDeExercicioUseCase;
import br.com.ciudadlab.hub.modules.treino.application.port.in.ResumoMensalDeTreinoUseCase;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.UUID;

@RestController
@RequestMapping("/treinos")
public class TreinoResumoController {

    private final ResumoMensalDeTreinoUseCase resumoMensal;
    private final EvolucaoDeExercicioUseCase evolucao;
    private final UrlsDeImagem urlsDeImagem;

    public TreinoResumoController(ResumoMensalDeTreinoUseCase resumoMensal, EvolucaoDeExercicioUseCase evolucao,
                                  UrlsDeImagem urlsDeImagem) {
        this.resumoMensal = resumoMensal;
        this.evolucao = evolucao;
        this.urlsDeImagem = urlsDeImagem;
    }

    @GetMapping("/resumo")
    ResponseEntity<ResumoMensalResponse> resumo(@UsuarioLogado UUID usuarioId,
                                                @RequestParam(required = false) YearMonth mes) {
        return ResponseEntity.ok(ResumoMensalResponse.de(resumoMensal.executar(usuarioId, mes), urlsDeImagem));
    }

    @GetMapping("/exercicios/{exercicioId}/evolucao")
    ResponseEntity<EvolucaoResponse> evolucao(@UsuarioLogado UUID usuarioId, @PathVariable UUID exercicioId,
                                              @RequestParam(defaultValue = "6") int meses) {
        return ResponseEntity.ok(EvolucaoResponse.de(evolucao.executar(usuarioId, exercicioId, meses)));
    }
}
