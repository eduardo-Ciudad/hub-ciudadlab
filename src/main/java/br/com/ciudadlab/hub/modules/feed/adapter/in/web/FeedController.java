package br.com.ciudadlab.hub.modules.feed.adapter.in.web;

import br.com.ciudadlab.hub.modules.feed.application.port.in.MontarFeedUseCase;
import br.com.ciudadlab.hub.shared.security.UsuarioLogado;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/feed")
public class FeedController {

    private final MontarFeedUseCase montarFeed;

    public FeedController(MontarFeedUseCase montarFeed) {
        this.montarFeed = montarFeed;
    }

    @GetMapping
    ResponseEntity<FeedResponse> feed(@UsuarioLogado UUID usuarioId,
                                      @RequestParam(required = false)
                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(FeedResponse.de(montarFeed.executar(usuarioId, data)));
    }
}
