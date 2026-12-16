package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.domain.exception.FichaTreinoNaoEncontradaException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.LetraDeFichaEmUsoException;
import br.com.ciudadlab.hub.shared.domain.DomainException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FichaTreinoExceptionHandler {

    @ExceptionHandler(FichaTreinoNaoEncontradaException.class)
    ResponseEntity<ProblemDetail> tratarNaoEncontrada(FichaTreinoNaoEncontradaException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(LetraDeFichaEmUsoException.class)
    ResponseEntity<ProblemDetail> tratarLetraEmUso(LetraDeFichaEmUsoException ex) {
        return resposta(HttpStatus.CONFLICT, ex);
    }

    private ResponseEntity<ProblemDetail> resposta(HttpStatus status, DomainException ex) {
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, ex.getMessage()));
    }
}
