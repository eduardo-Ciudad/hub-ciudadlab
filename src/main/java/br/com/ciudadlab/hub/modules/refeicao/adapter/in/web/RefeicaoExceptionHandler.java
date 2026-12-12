package br.com.ciudadlab.hub.modules.refeicao.adapter.in.web;

import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoDuplicadaException;
import br.com.ciudadlab.hub.modules.refeicao.domain.exception.RefeicaoNaoEncontradaException;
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
public class RefeicaoExceptionHandler {

    @ExceptionHandler(RefeicaoNaoEncontradaException.class)
    ResponseEntity<ProblemDetail> tratarNaoEncontrada(RefeicaoNaoEncontradaException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(RefeicaoDuplicadaException.class)
    ResponseEntity<ProblemDetail> tratarDuplicada(RefeicaoDuplicadaException ex) {
        return resposta(HttpStatus.CONFLICT, ex);
    }

    private ResponseEntity<ProblemDetail> resposta(HttpStatus status, DomainException ex) {
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, ex.getMessage()));
    }
}
