package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.domain.exception.SessaoJaRegistradaSemTreinoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.TreinoNaoEncontradoException;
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
public class TreinoRealizadoExceptionHandler {

    @ExceptionHandler(TreinoNaoEncontradoException.class)
    ResponseEntity<ProblemDetail> tratarNaoEncontrado(TreinoNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(SessaoJaRegistradaSemTreinoException.class)
    ResponseEntity<ProblemDetail> tratarSessaoSemTreino(SessaoJaRegistradaSemTreinoException ex) {
        return resposta(HttpStatus.CONFLICT, ex);
    }

    private ResponseEntity<ProblemDetail> resposta(HttpStatus status, DomainException ex) {
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, ex.getMessage()));
    }
}
