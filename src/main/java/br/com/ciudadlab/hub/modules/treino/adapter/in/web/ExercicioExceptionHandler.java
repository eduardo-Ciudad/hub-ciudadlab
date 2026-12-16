package br.com.ciudadlab.hub.modules.treino.adapter.in.web;

import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioDuplicadoException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEditavelException;
import br.com.ciudadlab.hub.modules.treino.domain.exception.ExercicioNaoEncontradoException;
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
public class ExercicioExceptionHandler {

    @ExceptionHandler(ExercicioNaoEncontradoException.class)
    ResponseEntity<ProblemDetail> tratarNaoEncontrado(ExercicioNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(ExercicioNaoEditavelException.class)
    ResponseEntity<ProblemDetail> tratarNaoEditavel(ExercicioNaoEditavelException ex) {
        return resposta(HttpStatus.FORBIDDEN, ex);
    }

    @ExceptionHandler(ExercicioDuplicadoException.class)
    ResponseEntity<ProblemDetail> tratarDuplicado(ExercicioDuplicadoException ex) {
        return resposta(HttpStatus.CONFLICT, ex);
    }

    private ResponseEntity<ProblemDetail> resposta(HttpStatus status, DomainException ex) {
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, ex.getMessage()));
    }
}
