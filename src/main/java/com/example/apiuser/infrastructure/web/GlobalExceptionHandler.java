package com.example.apiuser.infrastructure.web;

import com.example.apiuser.domain.exception.RecursoDuplicadoException;
import com.example.apiuser.domain.exception.UsuarioNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/**
 * Tratador global de excecoes da API.
 *
 * <p>Padroniza as respostas de erro retornando o record {@link ErrorResponse}
 * com o status HTTP apropriado para cada tipo de excecao.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Trata usuario nao encontrado -> 404 Not Found.
     */
    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> tratarNaoEncontrado(UsuarioNaoEncontradoException ex,
                                                            HttpServletRequest request) {
        log.warn("Recurso nao encontrado: {}", ex.getMessage());
        ErrorResponse body = ErrorResponse.de(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Trata recurso duplicado (login/email) -> 409 Conflict.
     */
    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> tratarDuplicado(RecursoDuplicadoException ex,
                                                        HttpServletRequest request) {
        log.warn("Conflito de recurso: {}", ex.getMessage());
        ErrorResponse body = ErrorResponse.de(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    /**
     * Trata erros de validacao do Bean Validation -> 400 Bad Request.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> tratarValidacao(MethodArgumentNotValidException ex,
                                                        HttpServletRequest request) {
        List<String> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .toList();
        log.warn("Erro de validacao: {}", detalhes);
        ErrorResponse body = ErrorResponse.de(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Um ou mais campos sao invalidos",
                request.getRequestURI(),
                detalhes
        );
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Trata corpo de requisicao malformado (JSON invalido) -> 400 Bad Request.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> tratarCorpoIlegivel(HttpMessageNotReadableException ex,
                                                            HttpServletRequest request) {
        log.warn("Corpo da requisicao ilegivel: {}", ex.getMessage());
        ErrorResponse body = ErrorResponse.de(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "O corpo da requisicao esta malformado ou ilegivel",
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Trata parametro com tipo incorreto (ex.: UUID invalido) -> 400 Bad Request.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> tratarTipoInvalido(MethodArgumentTypeMismatchException ex,
                                                           HttpServletRequest request) {
        log.warn("Parametro com tipo invalido: {}", ex.getMessage());
        ErrorResponse body = ErrorResponse.de(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "O parametro '" + ex.getName() + "' possui um valor invalido",
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Trata qualquer outra excecao nao prevista -> 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> tratarErroGenerico(Exception ex,
                                                          HttpServletRequest request) {
        log.error("Erro interno inesperado", ex);
        ErrorResponse body = ErrorResponse.de(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "Ocorreu um erro interno inesperado",
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
