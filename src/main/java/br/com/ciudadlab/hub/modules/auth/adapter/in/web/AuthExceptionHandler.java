package br.com.ciudadlab.hub.modules.auth.adapter.in.web;

import br.com.ciudadlab.hub.modules.auth.application.exception.CredenciaisInvalidasException;
import br.com.ciudadlab.hub.modules.auth.application.exception.EmailJaCadastradoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.RefreshTokenInvalidoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.RegistroDesabilitadoException;
import br.com.ciudadlab.hub.modules.auth.application.exception.UsuarioNaoEncontradoException;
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
public class AuthExceptionHandler {

    @ExceptionHandler(EmailJaCadastradoException.class)
    ResponseEntity<ProblemDetail> tratarEmailJaCadastrado(EmailJaCadastradoException ex) {
        return resposta(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler({CredenciaisInvalidasException.class, RefreshTokenInvalidoException.class})
    ResponseEntity<ProblemDetail> tratarNaoAutorizado(DomainException ex) {
        return resposta(HttpStatus.UNAUTHORIZED, ex);
    }

    @ExceptionHandler(RegistroDesabilitadoException.class)
    ResponseEntity<ProblemDetail> tratarRegistroDesabilitado(RegistroDesabilitadoException ex) {
        return resposta(HttpStatus.FORBIDDEN, ex);
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    ResponseEntity<ProblemDetail> tratarUsuarioNaoEncontrado(UsuarioNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex);
    }

    private ResponseEntity<ProblemDetail> resposta(HttpStatus status, DomainException ex) {
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status, ex.getMessage()));
    }
}
