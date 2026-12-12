package br.com.ciudadlab.hub.modules.financeiro.adapter.in.web;

import br.com.ciudadlab.hub.modules.financeiro.domain.exception.TransacaoNaoEncontradaException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FinanceiroExceptionHandler {

    @ExceptionHandler(TransacaoNaoEncontradaException.class)
    ResponseEntity<ProblemDetail> tratarNaoEncontrada(TransacaoNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage()));
    }
}
